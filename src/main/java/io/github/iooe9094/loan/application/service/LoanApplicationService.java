package io.github.iooe9094.loan.application.service;

import io.github.iooe9094.loan.application.domain.LoanApplication;
import io.github.iooe9094.loan.application.dto.LoanApplicationCreateRequest;
import io.github.iooe9094.loan.application.dto.LoanApplicationResponse;
import io.github.iooe9094.loan.application.dto.LoanApplicationSearchCondition;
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

    private final LoanApplicationMapper loanApplicationMapper;
    private final CustomerService customerService;
    private final LoanProductService loanProductService;

    // 대출 신청 접수
    @Transactional
    public Long apply(LoanApplicationCreateRequest request) {
        // 1. 활성 고객인지 (해지 고객은 조회되지 않아 CUSTOMER_NOT_FOUND)
        customerService.getCustomer(request.getCustomerId());

        // 2. 판매중인 상품인지
        LoanProduct product = loanProductService.getProductForApplication(request.getProductId());

        // 3. 신청 금액이 상품 한도 안인지
        validateAmount(request.getRequestedAmount(), product);

        // 4. 대출 기간이 상품 허용 범위 안인지
        validateTerm(request.getTermMonths(), product);

        // 5. 같은 상품으로 진행 중인 신청이 없는지
        if (loanApplicationMapper.countInProgress(request.getCustomerId(), request.getProductId()) > 0) {
            throw new BusinessException(ErrorCode.DUPLICATE_APPLICATION,
                    "같은 상품으로 진행 중인 신청이 있습니다. (" + product.getProductName() + ")");
        }

        // 6. 저장 - 금리·상환방식은 요청이 아니라 상품에서 복사 (스냅샷)
        LoanApplication application = new LoanApplication();
        application.setCustomerId(request.getCustomerId());
        application.setProductId(request.getProductId());
        application.setRequestedAmount(request.getRequestedAmount());
        application.setTermMonths(request.getTermMonths());
        application.setAppliedRate(product.getInterestRate());
        application.setRepaymentMethod(product.getRepaymentMethod());
        application.setAnnualIncome(request.getAnnualIncome());
        application.setLoanPurpose(request.getLoanPurpose());
        application.setCreatedBy("SYSTEM");   // 로그인 기능 이후 접수자 ID로 변경

        loanApplicationMapper.insertApplication(application);
        return application.getApplicationId();
    }

    // 신청 단건 조회
    @Transactional(readOnly = true)
    public LoanApplicationResponse getApplication(Long applicationId) {
        return loanApplicationMapper.selectApplicationById(applicationId)
                .map(LoanApplicationResponse::from)
                .orElseThrow(() -> new BusinessException(ErrorCode.APPLICATION_NOT_FOUND,
                        "대출 신청을 찾을 수 없습니다. (신청ID: " + applicationId + ")"));
    }

    // 신청 목록 조회 (검색 + 페이징)
    @Transactional(readOnly = true)
    public PageResponse<LoanApplicationResponse> getApplications(LoanApplicationSearchCondition condition) {
        long totalCount = loanApplicationMapper.countApplications(condition);
        List<LoanApplicationResponse> content = loanApplicationMapper.selectApplications(condition).stream()
                .map(LoanApplicationResponse::from)
                .toList();
        return PageResponse.of(content, condition.getPage(), condition.getSize(), totalCount);
    }

    // ===== 업무 규칙 검증 =====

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