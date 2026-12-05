package io.github.iooe9094.loan.application.dto;

import io.github.iooe9094.loan.application.domain.ApplicationStatus;
import io.github.iooe9094.loan.application.domain.LoanApplication;
import io.github.iooe9094.loan.product.domain.RepaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LoanApplicationResponse(
        Long applicationId,
        Long customerId,
        String customerName,
        Long productId,
        String productName,
        BigDecimal requestedAmount,
        BigDecimal approvedAmount,
        Integer termMonths,
        BigDecimal appliedRate,
        RepaymentMethod repaymentMethod,
        String repaymentMethodName,
        BigDecimal annualIncome,
        String loanPurpose,
        ApplicationStatus status,
        String statusName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static LoanApplicationResponse from(LoanApplication application) {
        return new LoanApplicationResponse(
                application.getApplicationId(),
                application.getCustomerId(),
                application.getCustomerName(),
                application.getProductId(),
                application.getProductName(),
                application.getRequestedAmount(),
                application.getApprovedAmount(),
                application.getTermMonths(),
                application.getAppliedRate(),
                application.getRepaymentMethod(),
                application.getRepaymentMethod().getDescription(),
                application.getAnnualIncome(),
                application.getLoanPurpose(),
                application.getStatus(),
                application.getStatus().getDescription(),
                application.getCreatedAt(),
                application.getUpdatedAt()
        );
    }
}