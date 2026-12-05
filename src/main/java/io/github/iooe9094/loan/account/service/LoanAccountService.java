package io.github.iooe9094.loan.account.service;

import io.github.iooe9094.loan.account.domain.LoanAccount;
import io.github.iooe9094.loan.account.domain.RepaymentCalculator;
import io.github.iooe9094.loan.account.domain.RepaymentSchedule;
import io.github.iooe9094.loan.account.domain.ScheduleItem;
import io.github.iooe9094.loan.account.dto.LoanAccountDetailResponse;
import io.github.iooe9094.loan.account.dto.LoanAccountResponse;
import io.github.iooe9094.loan.account.dto.LoanAccountSearchCondition;
import io.github.iooe9094.loan.account.dto.RepaymentScheduleResponse;
import io.github.iooe9094.loan.account.mapper.LoanAccountMapper;
import io.github.iooe9094.loan.account.mapper.RepaymentScheduleMapper;
import io.github.iooe9094.loan.application.domain.LoanApplication;
import io.github.iooe9094.loan.application.service.LoanApplicationService;
import io.github.iooe9094.loan.common.dto.PageResponse;
import io.github.iooe9094.loan.common.exception.BusinessException;
import io.github.iooe9094.loan.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import io.github.iooe9094.loan.batch.service.BusinessDateService;

@Service
@RequiredArgsConstructor
public class LoanAccountService {

    // 로그인 기능(Step 17) 전까지 처리자를 임시로 고정
    private static final String CURRENT_USER = "SYSTEM";

    private final LoanAccountMapper loanAccountMapper;
    private final RepaymentScheduleMapper scheduleMapper;
    private final LoanApplicationService loanApplicationService;
    private final BusinessDateService businessDateService;

    // =========================================================
    // 대출 실행
    // =========================================================

    @Transactional
    public LoanAccountDetailResponse execute(Long applicationId) {
        // 1. 승인된 신청서인지 확인
        LoanApplication application = loanApplicationService.getApprovedApplication(applicationId);

        // 2. 상환 스케줄 계산 - 실행 금액은 신청금액이 아니라 "승인금액"
        LocalDate executionDate = businessDateService.today();
        BigDecimal principal = application.getApprovedAmount();

        List<ScheduleItem> items = RepaymentCalculator.calculate(
                principal,
                application.getAppliedRate(),
                application.getTermMonths(),
                application.getRepaymentMethod(),
                executionDate);

        // 3. 대출 계좌 개설
        LoanAccount account = new LoanAccount();
        account.setApplicationId(applicationId);
        account.setCustomerId(application.getCustomerId());
        account.setProductId(application.getProductId());
        account.setPrincipalAmount(principal);
        account.setOutstandingBalance(principal);              // 실행 직후 잔액 = 원금
        account.setInterestRate(application.getAppliedRate());
        account.setRepaymentMethod(application.getRepaymentMethod());
        account.setTermMonths(application.getTermMonths());
        account.setExecutionDate(executionDate);
        account.setMaturityDate(items.getLast().dueDate());   // 만기일 = 마지막 회차 상환일
        account.setCreatedBy(CURRENT_USER);
        loanAccountMapper.insertAccount(account);

        // 4. 상환 스케줄 일괄 저장
        List<RepaymentSchedule> schedules = items.stream()
                .map(item -> RepaymentSchedule.of(account.getAccountId(), item, CURRENT_USER))
                .toList();
        scheduleMapper.insertSchedules(schedules);

        // 5. 신청서 상태 변경: 승인 → 실행완료 (+ 이력)
        LoanAccount saved = findAccount(account.getAccountId());
        loanApplicationService.markExecuted(applicationId, saved.getAccountNo());

        return buildDetail(saved);
    }

    // =========================================================
    // 조회
    // =========================================================

    @Transactional(readOnly = true)
    public LoanAccountDetailResponse getAccount(Long accountId) {
        return buildDetail(findAccount(accountId));
    }

    @Transactional(readOnly = true)
    public PageResponse<LoanAccountResponse> getAccounts(LoanAccountSearchCondition condition) {
        long totalCount = loanAccountMapper.countAccounts(condition);
        List<LoanAccountResponse> content = loanAccountMapper.selectAccounts(condition).stream()
                .map(LoanAccountResponse::from)
                .toList();
        return PageResponse.of(content, condition.getPage(), condition.getSize(), totalCount);
    }

    // =========================================================
    // 내부 공통
    // =========================================================

    private LoanAccount findAccount(Long accountId) {
        return loanAccountMapper.selectAccountById(accountId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ACCOUNT_NOT_FOUND,
                        "대출 계좌를 찾을 수 없습니다. (계좌ID: " + accountId + ")"));
    }

    private LoanAccountDetailResponse buildDetail(LoanAccount account) {
        List<RepaymentScheduleResponse> schedules =
                scheduleMapper.selectSchedulesByAccountId(account.getAccountId()).stream()
                        .map(RepaymentScheduleResponse::from)
                        .toList();
        return LoanAccountDetailResponse.of(LoanAccountResponse.from(account), schedules);
    }
}