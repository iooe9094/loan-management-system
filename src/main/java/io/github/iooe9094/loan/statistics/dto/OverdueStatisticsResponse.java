package io.github.iooe9094.loan.statistics.dto;

import io.github.iooe9094.loan.statistics.domain.OverdueBucket;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record OverdueStatisticsResponse(
        LocalDate baseDate,

        // 구간별 집계 (필터와 상관없이 항상 전체 4구간)
        long overdueAccountCount,
        BigDecimal overdueBalance,
        BigDecimal overdueRate,
        List<OverdueBucketRow> buckets,

        // 연체 계좌 목록 (구간 필터·건수 제한 적용)
        OverdueBucket bucketFilter,
        long accountTotalCount,         // 필터 결과 전체 건수
        List<OverdueAccountRow> accounts
) {
}