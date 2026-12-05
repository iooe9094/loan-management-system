package io.github.iooe9094.loan.product.domain;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class LoanProduct {
    private Long productId;
    private String productCode;
    private String productName;
    private BigDecimal interestRate;      // 연 금리(%)  예: 5.500
    private BigDecimal minAmount;         // 최소 대출금액(원)
    private BigDecimal maxAmount;         // 최대 대출금액(원)
    private Integer minTermMonths;
    private Integer maxTermMonths;
    private RepaymentMethod repaymentMethod;
    private ProductStatus status;
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
}