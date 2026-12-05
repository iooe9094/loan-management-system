package io.github.iooe9094.loan.product.service;

import io.github.iooe9094.loan.common.exception.BusinessException;
import io.github.iooe9094.loan.common.exception.ErrorCode;
import io.github.iooe9094.loan.common.security.CurrentUser;
import io.github.iooe9094.loan.product.domain.LoanProduct;
import io.github.iooe9094.loan.product.domain.ProductStatus;
import io.github.iooe9094.loan.product.dto.LoanProductCreateRequest;
import io.github.iooe9094.loan.product.dto.LoanProductResponse;
import io.github.iooe9094.loan.product.mapper.LoanProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanProductService {

    private final LoanProductMapper loanProductMapper;

    // 상품 등록
    @Transactional
    public Long register(LoanProductCreateRequest request) {
        // 1. 업무 규칙: 상품코드 중복 불가
        if (loanProductMapper.countByProductCode(request.getProductCode()) > 0) {
            throw new BusinessException(ErrorCode.DUPLICATE_PRODUCT_CODE,
                    "이미 사용 중인 상품코드입니다. (" + request.getProductCode() + ")");
        }

        // 2. 저장
        LoanProduct product = new LoanProduct();
        product.setProductCode(request.getProductCode());
        product.setProductName(request.getProductName());
        product.setInterestRate(request.getInterestRate());
        product.setMinAmount(request.getMinAmount());
        product.setMaxAmount(request.getMaxAmount());
        product.setMinTermMonths(request.getMinTermMonths());
        product.setMaxTermMonths(request.getMaxTermMonths());
        product.setRepaymentMethod(request.getRepaymentMethod());
        product.setCreatedBy(CurrentUser.loginId());   // 로그인 기능 이후 사용자 ID로 변경
        // status는 DB 기본값 'ACTIVE'(판매중)로 저장

        loanProductMapper.insertProduct(product);
        return product.getProductId();
    }

    // 상품 단건 조회
    @Transactional(readOnly = true)
    public LoanProductResponse getProduct(Long productId) {
        return LoanProductResponse.from(findProduct(productId));
    }

    // 상품 목록 조회 (status가 null이면 전체)
    @Transactional(readOnly = true)
    public List<LoanProductResponse> getProducts(ProductStatus status) {
        return loanProductMapper.selectProducts(status).stream()
                .map(LoanProductResponse::from)
                .toList();
    }

    // 판매 상태 변경 (판매중지 / 판매재개)
    @Transactional
    public LoanProductResponse changeStatus(Long productId, ProductStatus newStatus) {
        LoanProduct product = findProduct(productId);

        // 업무 규칙: 같은 상태로는 변경 불가
        if (product.getStatus() == newStatus) {
            throw new BusinessException(ErrorCode.PRODUCT_STATUS_UNCHANGED,
                    "이미 " + newStatus.getDescription() + " 상태인 상품입니다.");
        }

        loanProductMapper.updateStatus(productId, newStatus, CurrentUser.loginId());
        return LoanProductResponse.from(findProduct(productId));
    }

    // 신청 가능한 상품 조회 (판매중인 상품만) - 대출 신청에서 사용
    @Transactional(readOnly = true)
    public LoanProduct getProductForApplication(Long productId) {
        LoanProduct product = findProduct(productId);
        if (product.getStatus() != ProductStatus.ACTIVE) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_ON_SALE,
                    "판매중인 상품이 아닙니다. (" + product.getProductName() + ")");
        }
        return product;
    }

    // ===== 내부 공통 =====

    private LoanProduct findProduct(Long productId) {
        return loanProductMapper.selectProductById(productId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PRODUCT_NOT_FOUND,
                        "대출 상품을 찾을 수 없습니다. (상품ID: " + productId + ")"));
    }
}