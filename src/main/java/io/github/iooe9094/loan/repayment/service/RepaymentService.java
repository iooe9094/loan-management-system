package io.github.iooe9094.loan.repayment.service;

import io.github.iooe9094.loan.account.domain.AccountStatus;
import io.github.iooe9094.loan.account.domain.LoanAccount;
import io.github.iooe9094.loan.account.domain.RepaymentSchedule;
import io.github.iooe9094.loan.account.mapper.LoanAccountMapper;
import io.github.iooe9094.loan.account.mapper.RepaymentScheduleMapper;
import io.github.iooe9094.loan.common.exception.BusinessException;
import io.github.iooe9094.loan.common.exception.ErrorCode;
import io.github.iooe9094.loan.repayment.domain.RepaymentTransaction;
import io.github.iooe9094.loan.repayment.domain.TransactionType;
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

    // =========================================================
    // 상환 처리
    // =========================================================

    @Transactional
    public RepaymentResultResponse repay(Long accountId, BigDecimal amount) {
        // 1. 계좌 잠금 - 같은 계좌의 다른 상환은 이 트랜잭션이 끝날 때까지 대기
        LoanAccount account = loanAccountMapper.selectAccountForUpdate(accountId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND,
                        "대출 계좌를 찾을 수 없습니다. (계좌ID: " + accountId + ")"));

        // 2. 완제 계좌는 상환 불가
        if (account.getStatus() == AccountStatus.PAID_OFF) {
            throw new BusinessException(ErrorCode.ACCOUNT_ALREADY_PAID_OFF,
                    "이미 완제된 계좌입니다. (" + account.getAccountNo() + ")");
        }

        // 3. 다음 미납 회차 (가장 오래된 회차부터)
        RepaymentSchedule schedule = scheduleMapper.selectNextUnpaid(accountId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ACCOUNT_ALREADY_PAID_OFF,
                        "납입할 회차가 없습니다. (" + account.getAccountNo() + ")"));

        // 4. 입금액 = 이번 회차 납입액
        if (amount.compareTo(schedule.getTotalAmount()) != 0) {
            throw new BusinessException(ErrorCode.REPAYMENT_AMOUNT_MISMATCH,
                    String.format("%d회차 납입액은 %,d원입니다. (입금액: %,d원)",
                            schedule.getInstallmentNo(),
                            schedule.getTotalAmount().longValue(),
                            amount.longValue()));
        }

        // 5. 회차 납입 처리
        LocalDate today = LocalDate.now();
        int updated = scheduleMapper.markPaid(schedule.getScheduleId(), amount, today, CURRENT_USER);
        if (updated != 1) {
            // 계좌를 잠갔기 때문에 정상이라면 발생하지 않음 → 데이터 이상으로 보고 롤백
            throw new IllegalStateException("회차 납입 처리 실패: scheduleId=" + schedule.getScheduleId());
        }

        // 6. 잔액 차감 (이자는 잔액과 무관, 원금만 차감) + 완제 판단
        BigDecimal newBalance = account.getOutstandingBalance().subtract(schedule.getPrincipalAmount());
        int remaining = scheduleMapper.countUnpaid(accountId);
        AccountStatus newStatus = (remaining == 0) ? AccountStatus.PAID_OFF : account.getStatus();
        // TODO Step 15: 연체 회차를 모두 납입하면 OVERDUE → ACTIVE 로 복귀

        // 정합성 검증: 마지막 회차까지 냈는데 잔액이 남으면 데이터 이상
        if (remaining == 0 && newBalance.signum() != 0) {
            throw new IllegalStateException(
                    "완제 시점 잔액 불일치: accountId=" + accountId + ", balance=" + newBalance);
        }

        loanAccountMapper.updateBalanceAndStatus(accountId, newBalance, newStatus, CURRENT_USER);

        // 7. 거래 기록
        RepaymentTransaction tx = new RepaymentTransaction();
        tx.setAccountId(accountId);
        tx.setScheduleId(schedule.getScheduleId());
        tx.setTransactionType(TransactionType.REPAYMENT);
        tx.setAmount(amount);
        tx.setPrincipalAmount(schedule.getPrincipalAmount());
        tx.setInterestAmount(schedule.getInterestAmount());
        tx.setOverdueInterestAmount(BigDecimal.ZERO);   // Step 15에서 연체이자 반영
        tx.setBalanceAfter(newBalance);
        tx.setTransactionDate(today);
        tx.setCreatedBy(CURRENT_USER);
        tx.setInstallmentNo(schedule.getInstallmentNo());   // 응답용
        transactionMapper.insertTransaction(tx);

        // 8. 결과 + 다음 납입 안내
        Optional<RepaymentSchedule> next = scheduleMapper.selectNextUnpaid(accountId);
        return new RepaymentResultResponse(
                RepaymentTransactionResponse.from(tx),
                account.getAccountNo(),
                newBalance,
                newStatus,
                newStatus.getDescription(),
                remaining,
                next.map(RepaymentSchedule::getDueDate).orElse(null),
                next.map(RepaymentSchedule::getTotalAmount).orElse(null)
        );
    }

    // =========================================================
    // 조회
    // =========================================================

    @Transactional(readOnly = true)
    public List<RepaymentTransactionResponse> getTransactions(Long accountId) {
        loanAccountMapper.selectAccountById(accountId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND,
                        "대출 계좌를 찾을 수 없습니다. (계좌ID: " + accountId + ")"));

        return transactionMapper.selectTransactionsByAccountId(accountId).stream()
                .map(RepaymentTransactionResponse::from)
                .toList();
    }
}