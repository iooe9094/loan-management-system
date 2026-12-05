package io.github.iooe9094.loan.statistics.dto;

import io.github.iooe9094.loan.statistics.domain.OverdueBucket;
import io.github.iooe9094.loan.statistics.domain.OverdueBucketStatistics;

import java.math.BigDecimal;

public record OverdueBucketRow(
        OverdueBucket bucket,
        String bucketName,
        String soundnessClass,
        long accountCount,
        BigDecimal outstandingBalance,
        BigDecimal overdueAmount,
        BigDecimal rateOfTotal          // 이 구간 잔액 / 전체 대출잔액 (%)
) {
    /** stats가 null이면(해당 구간 연체 없음) 0으로 채움 */
    public static OverdueBucketRow of(OverdueBucket bucket,
                                      OverdueBucketStatistics stats,
                                      BigDecimal totalOutstanding) {
        long count = (stats != null) ? stats.getAccountCount() : 0;
        BigDecimal balance = (stats != null) ? stats.getOutstandingBalance() : BigDecimal.ZERO;
        BigDecimal overdue = (stats != null) ? stats.getOverdueAmount() : BigDecimal.ZERO;

        return new OverdueBucketRow(
                bucket,
                bucket.getDisplayName(),
                bucket.getSoundnessClass(),
                count,
                balance,
                overdue,
                RateUtils.percent(balance, totalOutstanding));
    }
}