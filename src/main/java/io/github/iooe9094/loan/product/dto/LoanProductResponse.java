package io.github.iooe9094.loan.product.dto;

import io.github.iooe9094.loan.product.domain.LoanProduct;
import io.github.iooe9094.loan.product.domain.ProductStatus;
import io.github.iooe9094.loan.product.domain.RepaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LoanProductResponse(
        Long productId,
        String productCode,
        String productName,
        BigDecimal interestRate,
        BigDecimal minAmount,
        BigDecimal maxAmount,
        Integer minTermMonths,
        Integer maxTermMonths,
        RepaymentMethod repaymentMethod,
        String repaymentMethodName,
        ProductStatus status,
        String statusName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static LoanProductResponse from(LoanProduct product) {
        return new LoanProductResponse(
                product.getProductId(),
                product.getProductCode(),
                product.getProductName(),
                product.getInterestRate(),
                product.getMinAmount(),
                product.getMaxAmount(),
                product.getMinTermMonths(),
                product.getMaxTermMonths(),
                product.getRepaymentMethod(),
                product.getRepaymentMethod().getDescription(),
                product.getStatus(),
                product.getStatus().getDescription(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}