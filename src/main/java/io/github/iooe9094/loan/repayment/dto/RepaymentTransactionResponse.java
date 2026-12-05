package io.github.iooe9094.loan.repayment.dto;

import io.github.iooe9094.loan.repayment.domain.RepaymentTransaction;
import io.github.iooe9094.loan.repayment.domain.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record RepaymentTransactionResponse(
        Long transactionId,
        Long accountId,
        Integer installmentNo,
        TransactionType transactionType,
        String transactionTypeName,
        BigDecimal amount,
        BigDecimal principalAmount,
        BigDecimal interestAmount,
        BigDecimal overdueInterestAmount,
        BigDecimal balanceAfter,
        LocalDate transactionDate,
        LocalDateTime createdAt,
        String createdBy
) {
    public static RepaymentTransactionResponse from(RepaymentTransaction tx) {
        return new RepaymentTransactionResponse(
                tx.getTransactionId(),
                tx.getAccountId(),
                tx.getInstallmentNo(),
                tx.getTransactionType(),
                tx.getTransactionType().getDescription(),
                tx.getAmount(),
                tx.getPrincipalAmount(),
                tx.getInterestAmount(),
                tx.getOverdueInterestAmount(),
                tx.getBalanceAfter(),
                tx.getTransactionDate(),
                tx.getCreatedAt(),
                tx.getCreatedBy()
        );
    }
}