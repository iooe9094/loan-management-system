package io.github.iooe9094.loan.statistics.dto;

import io.github.iooe9094.loan.statistics.domain.CustomerLoanStatistics;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CustomerLoanRow(
        long balanceRank,
        Long customerId,
        String customerName,
        long accountCount,
        long openAccountCount,
        BigDecimal totalExecutedAmount,
        BigDecimal totalOutstandingBalance,
        BigDecimal balanceShare,
        boolean overdue,
        LocalDate oldestDueDate,
        Integer maxOverdueDays
) {
    public static CustomerLoanRow from(CustomerLoanStatistics s) {
        return new CustomerLoanRow(
                s.getBalanceRank(),
                s.getCustomerId(),
                s.getCustomerName(),
                s.getAccountCount(),
                s.getOpenAccountCount(),
                s.getTotalExecutedAmount(),
                s.getTotalOutstandingBalance(),
                s.getBalanceShare(),
                s.getMaxOverdueDays() != null,
                s.getOldestDueDate(),
                s.getMaxOverdueDays()
        );
    }
}