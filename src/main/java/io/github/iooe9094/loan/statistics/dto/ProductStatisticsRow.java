package io.github.iooe9094.loan.statistics.dto;

import io.github.iooe9094.loan.statistics.domain.ProductStatistics;

import java.math.BigDecimal;

public record ProductStatisticsRow(
        Long productId,
        String productCode,
        String productName,
        String productStatus,
        String productStatusName,
        long accountCount,
        long openAccountCount,
        long overdueAccountCount,
        BigDecimal totalExecutedAmount,
        BigDecimal totalOutstandingBalance,
        BigDecimal overdueBalance,
        BigDecimal overdueRate,
        BigDecimal weightedAverageRate
) {
    public static ProductStatisticsRow from(ProductStatistics s) {
        return new ProductStatisticsRow(
                s.getProductId(),
                s.getProductCode(),
                s.getProductName(),
                s.getProductStatus() != null ? s.getProductStatus().name() : null,
                s.getProductStatus() != null ? s.getProductStatus().getDescription() : null,
                s.getAccountCount(),
                s.getOpenAccountCount(),
                s.getOverdueAccountCount(),
                s.getTotalExecutedAmount(),
                s.getTotalOutstandingBalance(),
                s.getOverdueBalance(),
                RateUtils.percent(s.getOverdueBalance(), s.getTotalOutstandingBalance()),
                s.getWeightedAverageRate()
        );
    }
}