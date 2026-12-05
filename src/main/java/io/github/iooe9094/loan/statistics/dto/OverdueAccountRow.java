package io.github.iooe9094.loan.statistics.dto;

import io.github.iooe9094.loan.statistics.domain.OverdueAccount;
import io.github.iooe9094.loan.statistics.domain.OverdueBucket;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OverdueAccountRow(
        OverdueBucket bucket,
        String bucketName,
        Long accountId,
        String accountNo,
        Long customerId,
        String customerName,
        String productName,
        LocalDate oldestDueDate,
        int overdueDays,
        int overdueInstallmentCount,
        BigDecimal overdueAmount,
        BigDecimal outstandingBalance
) {
    public static OverdueAccountRow from(OverdueAccount a) {
        return new OverdueAccountRow(
                a.getBucket(),
                a.getBucket().getDisplayName(),
                a.getAccountId(),
                a.getAccountNo(),
                a.getCustomerId(),
                a.getCustomerName(),
                a.getProductName(),
                a.getOldestDueDate(),
                a.getOverdueDays(),
                a.getOverdueInstallmentCount(),
                a.getOverdueAmount(),
                a.getOutstandingBalance());
    }
}