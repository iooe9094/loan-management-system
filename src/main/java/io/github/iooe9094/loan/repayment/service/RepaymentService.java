package io.github.iooe9094.loan.repayment.service;

import io.github.iooe9094.loan.account.domain.AccountStatus;
import io.github.iooe9094.loan.account.domain.LoanAccount;
import io.github.iooe9094.loan.account.domain.RepaymentSchedule;
import io.github.iooe9094.loan.account.mapper.LoanAccountMapper;
import io.github.iooe9094.loan.account.mapper.RepaymentScheduleMapper;
import io.github.iooe9094.loan.batch.service.BusinessDateService;
import io.github.iooe9094.loan.common.exception.BusinessException;
import io.github.iooe9094.loan.common.exception.ErrorCode;
import io.github.iooe9094.loan.repayment.domain.RepaymentTransaction;
import io.github.iooe9094.loan.repayment.domain.TransactionType;
import io.github.iooe9094.loan.repayment.dto.RepaymentDueResponse;
import io.github.iooe9094.loan.repayment.dto.RepaymentResultResponse;
import io.github.iooe9094.loan.repayment.dto.RepaymentTransactionResponse;
import io.github.iooe9094.loan.repayment.mapper.RepaymentTransactionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RepaymentService {

    // 로그인 기능(Step 17) 전까지 처리자를 임시로 고정
    private static final String CURRENT_USER = "SYSTEM";

    private final LoanAccountMapper loanAccountMapper;
    private final RepaymentScheduleMapper scheduleMapper;
    private final RepaymentTransactionMapper transactionMapper;
    private final BusinessDateService businessDateService;

    // =========================================================
    // 상환 처리
    // =========================================================

    @Transactional
    public RepaymentResultResponse repay(Long accountId, BigDecimal amount) {
        // 1. 계좌 잠금 - 같은 계좌의 다른 상환은 이 트랜잭션이 끝날 때까지 대기
        LoanAccount account = loanAccountMapper.selectAccountForUpdate(accountId)
                .orElseThrow(() -> accountNotFound(accountId));

        // 2. 완제 계좌는 상환 불가
        validateNotPaidOff(account);

        // 3. 다음 미납 회차 (가장 오래된 회차부터 = 연체 회차가 먼저)
        RepaymentSchedule schedule = findNextUnpaid(account);

        // 4. 납입할 금액 = 회차 원리금 + 연체이자 (영업일 기준)
        LocalDate today = businessDateService.today();
        RepaymentDueResponse due = RepaymentDueResponse.of(account, schedule, today);

        if (amount.compareTo(due.totalDueAmount()) != 0) {
            throw new BusinessException(ErrorCode.REPAYMENT_AMOUNT_MISMATCH,
                    String.format("%d회차 납입액은 %,d원입니다. (원리금 %,d원 + 연체이자 %,d원 / 연체 %d일) 입금액: %,d원",
                            due.installmentNo(),
                            due.totalDueAmount().longValue(),
                            due.scheduledAmount().longValue(),
                            due.overdueInterestAmount().longValue(),
                            due.overdueDays(),
                            amount.longValue()));
        }

        // 5. 회차 납입 처리 (회차에는 원리금만 기록, 연체이자는 거래에 기록)
        int updated = scheduleMapper.markPaid(
                schedule.getScheduleId(), schedule.getTotalAmount(), today, CURRENT_USER);
        if (updated != 1) {
            // 계좌를 잠갔기 때문에 정상이라면 발생하지 않음 → 데이터 이상으로 보고 롤백
            throw new IllegalStateException("회차 납입 처리 실패: scheduleId=" + schedule.getScheduleId());
        }

        // 6. 잔액 차감 (원금만 차감) + 계좌 상태 재판정
        BigDecimal newBalance = account.getOutstandingBalance().subtract(schedule.getPrincipalAmount());
        int remaining = scheduleMapper.countUnpaid(accountId);
        int pastDue = scheduleMapper.countPastDue(accountId, today);
        AccountStatus newStatus = decideStatus(remaining, pastDue);

        // 정합성 검증: 마지막 회차까지 냈는데 잔액이 남으면 데이터 이상
        if (remaining == 0 && newBalance.signum() != 0) {
            throw new IllegalStateException(
                    "완제 시점 잔액 불일치: accountId=" + accountId + ", balance=" + newBalance);
        }

        loanAccountMapper.updateBalanceAndStatus(accountId, newBalance, newStatus, CURRENT_USER);

        // 7. 거래 기록 (거래금액 = 원금 + 이자 + 연체이자)
        RepaymentTransaction tx = new RepaymentTransaction();
        tx.setAccountId(accountId);
        tx.setScheduleId(schedule.getScheduleId());
        tx.setTransactionType(TransactionType.REPAYMENT);
        tx.setAmount(amount);
        tx.setPrincipalAmount(schedule.getPrincipalAmount());
        tx.setInterestAmount(schedule.getInterestAmount());
        tx.setOverdueInterestAmount(due.overdueInterestAmount());
        tx.setBalanceAfter(newBalance);
        tx.setTransactionDate(today);
        tx.setCreatedBy(CURRENT_USER);
        tx.setInstallmentNo(schedule.getInstallmentNo());   // 응답용
        transactionMapper.insertTransaction(tx);

        // 8. 결과 + 다음 납입 안내 (다음 회차도 연체 중이면 연체이자 포함 금액)
        Optional<RepaymentDueResponse> nextDue = scheduleMapper.selectNextUnpaid(accountId)
                .map(next -> RepaymentDueResponse.of(account, next, today));

        return new RepaymentResultResponse(
                RepaymentTransactionResponse.from(tx),
                account.getAccountNo(),
                newBalance,
                newStatus,
                newStatus.getDescription(),
                remaining,
                nextDue.map(RepaymentDueResponse::dueDate).orElse(null),
                nextDue.map(RepaymentDueResponse::totalDueAmount).orElse(null)
        );
    }

    /**
     * 납입 후 계좌 상태
     * - 남은 회차 없음        → 완제
     * - 날짜 지난 미납 없음   → 정상 (연체 해소)
     * - 날짜 지난 미납 있음   → 연체
     */
    private AccountStatus decideStatus(int remaining, int pastDue) {
        if (remaining == 0) {
            return AccountStatus.PAID_OFF;
        }
        return (pastDue == 0) ? AccountStatus.ACTIVE : AccountStatus.OVERDUE;
    }

    // =========================================================
    // 조회
    // =========================================================

    /** 납입 예정액 조회 (영업일 기준 연체이자 포함) */
    @Transactional(readOnly = true)
    public RepaymentDueResponse getDue(Long accountId) {
        LoanAccount account = loanAccountMapper.selectAccountById(accountId)
                .orElseThrow(() -> accountNotFound(accountId));

        validateNotPaidOff(account);
        RepaymentSchedule schedule = findNextUnpaid(account);

        return RepaymentDueResponse.of(account, schedule, businessDateService.today());
    }

    @Transactional(readOnly = true)
    public List<RepaymentTransactionResponse> getTransactions(Long accountId) {
        loanAccountMapper.selectAccountById(accountId)
                .orElseThrow(() -> accountNotFound(accountId));

        return transactionMapper.selectTransactionsByAccountId(accountId).stream()
                .map(RepaymentTransactionResponse::from)
                .toList();
    }

    // =========================================================
    // 내부 공통
    // =========================================================

    private void validateNotPaidOff(LoanAccount account) {
        if (account.getStatus() == AccountStatus.PAID_OFF) {
            throw new BusinessException(ErrorCode.ACCOUNT_ALREADY_PAID_OFF,
                    "이미 완제된 계좌입니다. (" + account.getAccountNo() + ")");
        }
    }

    private RepaymentSchedule findNextUnpaid(LoanAccount account) {
        return scheduleMapper.selectNextUnpaid(account.getAccountId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ACCOUNT_ALREADY_PAID_OFF,
                        "납입할 회차가 없습니다. (" + account.getAccountNo() + ")"));
    }

    private BusinessException accountNotFound(Long accountId) {
        return new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND,
                "대출 계좌를 찾을 수 없습니다. (계좌ID: " + accountId + ")");
    }
}