package io.github.iooe9094.loan.account.dto;

import io.github.iooe9094.loan.account.domain.AccountStatus;
import io.github.iooe9094.loan.account.domain.LoanAccount;
import io.github.iooe9094.loan.product.domain.RepaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record LoanAccountResponse(
        Long accountId,
        String accountNo,
        Long applicationId,
        Long customerId,
        String customerName,
        Long productId,
        String productName,
        BigDecimal principalAmount,
        BigDecimal outstandingBalance,
        BigDecimal interestRate,
        RepaymentMethod repaymentMethod,
        String repaymentMethodName,
        Integer termMonths,
        LocalDate executionDate,
        LocalDate maturityDate,
        AccountStatus status,
        String statusName,
        LocalDateTime createdAt
) {
    public static LoanAccountResponse from(LoanAccount account) {
        return new LoanAccountResponse(
                account.getAccountId(),
                account.getAccountNo(),
                account.getApplicationId(),
                account.getCustomerId(),
                account.getCustomerName(),
                account.getProductId(),
                account.getProductName(),
                account.getPrincipalAmount(),
                account.getOutstandingBalance(),
                account.getInterestRate(),
                account.getRepaymentMethod(),
                account.getRepaymentMethod().getDescription(),
                account.getTermMonths(),
                account.getExecutionDate(),
                account.getMaturityDate(),
                account.getStatus(),
                account.getStatus().getDescription(),
                account.getCreatedAt()
        );
    }
}