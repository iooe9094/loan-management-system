package io.github.iooe9094.loan.application.service;

import io.github.iooe9094.loan.application.domain.ApplicationStatus;
import io.github.iooe9094.loan.application.domain.LoanApplication;
import io.github.iooe9094.loan.application.domain.LoanApplicationHistory;
import io.github.iooe9094.loan.application.dto.LoanApplicationCreateRequest;
import io.github.iooe9094.loan.application.dto.LoanApplicationHistoryResponse;
import io.github.iooe9094.loan.application.dto.LoanApplicationResponse;
import io.github.iooe9094.loan.application.dto.LoanApplicationSearchCondition;
import io.github.iooe9094.loan.application.mapper.LoanApplicationHistoryMapper;
import io.github.iooe9094.loan.application.mapper.LoanApplicationMapper;
import io.github.iooe9094.loan.common.dto.PageResponse;
import io.github.iooe9094.loan.common.exception.BusinessException;
import io.github.iooe9094.loan.common.exception.ErrorCode;
import io.github.iooe9094.loan.customer.service.CustomerService;
import io.github.iooe9094.loan.product.domain.LoanProduct;
import io.github.iooe9094.loan.product.service.LoanProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanApplicationService {

    // 로그인 기능(Step 17) 전까지 처리자를 임시로 고정
    private static final String CURRENT_USER = "SYSTEM";

    private final LoanApplicationMapper loanApplicationMapper;
    private final LoanApplicationHistoryMapper historyMapper;
    private final CustomerService customerService;
    private final LoanProductService loanProductService;

    // =========================================================
    // 접수
    // =========================================================

    @Transactional
    public Long apply(LoanApplicationCreateRequest request) {
        // 1. 활성 고객인지
        customerService.getCustomer(request.getCustomerId());

        // 2. 판매중인 상품인지
        LoanProduct product = loanProductService.getProductForApplication(request.getProductId());

        // 3. 금액·기간이 상품 조건 안인지
        validateAmount(request.getRequestedAmount(), product);
        validateTerm(request.getTermMonths(), product);

        // 4. 같은 상품으로 진행 중인 신청이 없는지
        if (loanApplicationMapper.countInProgress(request.getCustomerId(), request.getProductId()) > 0) {
            throw new BusinessException(ErrorCode.DUPLICATE_APPLICATION,
                    "같은 상품으로 진행 중인 신청이 있습니다. (" + product.getProductName() + ")");
        }

        // 5. 신청서 저장 - 금리·상환방식은 상품에서 복사 (스냅샷)
        LoanApplication application = new LoanApplication();
        application.setCustomerId(request.getCustomerId());
        application.setProductId(request.getProductId());
        application.setRequestedAmount(request.getRequestedAmount());
        application.setTermMonths(request.getTermMonths());
        application.setAppliedRate(product.getInterestRate());
        application.setRepaymentMethod(product.getRepaymentMethod());
        application.setAnnualIncome(request.getAnnualIncome());
        application.setLoanPurpose(request.getLoanPurpose());
        application.setCreatedBy(CURRENT_USER);
        loanApplicationMapper.insertApplication(application);

        // 6. 접수 이력 저장 (Step 12 추가)
        historyMapper.insertHistory(LoanApplicationHistory.of(
                application.getApplicationId(), null, ApplicationStatus.RECEIVED, "신규 접수", CURRENT_USER));

        return application.getApplicationId();
    }

    // =========================================================
    // 심사 (Step 12)
    // =========================================================

    // 심사 시작: 접수 → 심사중
    @Transactional
    public LoanApplicationResponse startReview(Long applicationId, String comment) {
        return changeStatus(applicationId, ApplicationStatus.REVIEWING, null, comment);
    }

    // 승인: 심사중 → 승인 (승인금액 확정)
    @Transactional
    public LoanApplicationResponse approve(Long applicationId, BigDecimal approvedAmount, String comment) {
        LoanApplication application = findApplication(applicationId);

        // 업무 규칙: 승인금액은 신청금액 이하 (감액 승인은 가능, 증액 승인은 불가)
        if (approvedAmount.compareTo(application.getRequestedAmount()) > 0) {
            throw new BusinessException(ErrorCode.APPROVED_AMOUNT_EXCEEDED,
                    String.format("승인금액은 신청금액(%,d원)을 초과할 수 없습니다.",
                            application.getRequestedAmount().longValue()));
        }

        String reason = String.format("승인금액 %,d원%s", approvedAmount.longValue(),
                (comment == null || comment.isBlank()) ? "" : " / " + comment);
        return changeStatus(applicationId, ApplicationStatus.APPROVED, approvedAmount, reason);
    }

    // 거절: 심사중 → 거절
    @Transactional
    public LoanApplicationResponse reject(Long applicationId, String reason) {
        return changeStatus(applicationId, ApplicationStatus.REJECTED, null, reason);
    }

    // 취소: 접수·심사중 → 취소
    @Transactional
    public LoanApplicationResponse cancel(Long applicationId, String reason) {
        return changeStatus(applicationId, ApplicationStatus.CANCELLED, null, reason);
    }

    // =========================================================
    // 대출 실행 연계 (Step 13) - LoanAccountService에서 호출
    // =========================================================

    // 실행 가능한 신청서 조회: 승인 상태만
    @Transactional(readOnly = true)
    public LoanApplication getApprovedApplication(Long applicationId) {
        LoanApplication application = findApplication(applicationId);
        if (application.getStatus() != ApplicationStatus.APPROVED) {
            throw new BusinessException(ErrorCode.APPLICATION_NOT_APPROVED,
                    "승인된 신청만 실행할 수 있습니다. (현재 상태: "
                            + application.getStatus().getDescription() + ")");
        }
        return application;
    }

    // 실행 완료 처리: 승인 → 실행완료 + 이력
    @Transactional
    public void markExecuted(Long applicationId, String accountNo) {
        changeStatus(applicationId, ApplicationStatus.EXECUTED, null,
                "대출 실행 (계좌번호: " + accountNo + ")");
    }

    // =========================================================
    // 조회
    // =========================================================

    @Transactional(readOnly = true)
    public LoanApplicationResponse getApplication(Long applicationId) {
        return LoanApplicationResponse.from(findApplication(applicationId));
    }

    @Transactional(readOnly = true)
    public PageResponse<LoanApplicationResponse> getApplications(LoanApplicationSearchCondition condition) {
        long totalCount = loanApplicationMapper.countApplications(condition);
        List<LoanApplicationResponse> content = loanApplicationMapper.selectApplications(condition).stream()
                .map(LoanApplicationResponse::from)
                .toList();
        return PageResponse.of(content, condition.getPage(), condition.getSize(), totalCount);
    }

    @Transactional(readOnly = true)
    public List<LoanApplicationHistoryResponse> getHistories(Long applicationId) {
        findApplication(applicationId);   // 없는 신청이면 404
        return historyMapper.selectHistoriesByApplicationId(applicationId).stream()
                .map(LoanApplicationHistoryResponse::from)
                .toList();
    }

    // =========================================================
    // 내부 공통
    // =========================================================

    /**
     * 상태 변경 공통 처리
     * 1) 전이 규칙 확인 → 2) 상태 변경(동시 변경 방지) → 3) 이력 저장
     * 2)와 3)은 같은 트랜잭션이라 하나라도 실패하면 둘 다 취소된다.
     */
    private LoanApplicationResponse changeStatus(Long applicationId,
                                                 ApplicationStatus newStatus,
                                                 BigDecimal approvedAmount,
                                                 String reason) {
        LoanApplication application = findApplication(applicationId);
        ApplicationStatus current = application.getStatus();

        // 1. 상태 전이 규칙 확인 (규칙은 Enum이 관리)
        if (!current.canTransitionTo(newStatus)) {
            throw new BusinessException(ErrorCode.INVALID_STATUS_TRANSITION,
                    String.format("'%s' 상태에서는 '%s'(으)로 변경할 수 없습니다.",
                            current.getDescription(), newStatus.getDescription()));
        }

        // 2. 상태 변경 - 조회한 뒤 다른 사용자가 먼저 바꿨다면 0건
        int updated = loanApplicationMapper.updateStatus(
                applicationId, current, newStatus, approvedAmount, CURRENT_USER);
        if (updated == 0) {
            throw new BusinessException(ErrorCode.APPLICATION_STATUS_CHANGED);
        }

        // 3. 이력 저장
        historyMapper.insertHistory(LoanApplicationHistory.of(
                applicationId, current, newStatus, reason, CURRENT_USER));

        return LoanApplicationResponse.from(findApplication(applicationId));
    }

    private LoanApplication findApplication(Long applicationId) {
        return loanApplicationMapper.selectApplicationById(applicationId)
                .orElseThrow(() -> new BusinessException(ErrorCode.APPLICATION_NOT_FOUND,
                        "대출 신청을 찾을 수 없습니다. (신청ID: " + applicationId + ")"));
    }

    private void validateAmount(BigDecimal amount, LoanProduct product) {
        if (amount.compareTo(product.getMinAmount()) < 0 || amount.compareTo(product.getMaxAmount()) > 0) {
            throw new BusinessException(ErrorCode.AMOUNT_OUT_OF_RANGE,
                    String.format("신청 금액은 %,d원 ~ %,d원 사이여야 합니다.",
                            product.getMinAmount().longValue(), product.getMaxAmount().longValue()));
        }
    }

    private void validateTerm(Integer termMonths, LoanProduct product) {
        if (termMonths < product.getMinTermMonths() || termMonths > product.getMaxTermMonths()) {
            throw new BusinessException(ErrorCode.TERM_OUT_OF_RANGE,
                    String.format("대출 기간은 %d개월 ~ %d개월 사이여야 합니다.",
                            product.getMinTermMonths(), product.getMaxTermMonths()));
        }
    }
}