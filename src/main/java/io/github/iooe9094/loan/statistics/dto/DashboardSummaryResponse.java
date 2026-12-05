package io.github.iooe9094.loan.statistics.dto;

import io.github.iooe9094.loan.statistics.domain.AccountSummary;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record DashboardSummaryResponse(
        LocalDate baseDate,                     // 기준 영업일

        long totalAccountCount,
        long openAccountCount,
        long normalAccountCount,                // 정상 = 미완제 - 연체
        long overdueAccountCount,
        long paidOffAccountCount,

        BigDecimal totalExecutedAmount,
        BigDecimal totalOutstandingBalance,

        BigDecimal overdueBalance,
        BigDecimal overdueRate,                 // 연체율(%) = 연체 잔액 / 총 잔액

        long overdue30AccountCount,
        BigDecimal overdue30Balance,
        BigDecimal overdue30Rate,               // 30일 이상 연체율(%)

        List<StatusCountResponse> applicationStatusCounts
) {
    public static DashboardSummaryResponse of(LocalDate baseDate,
                                              AccountSummary s,
                                              List<StatusCountResponse> applicationStatusCounts) {
        return new DashboardSummaryResponse(
                baseDate,
                s.getTotalAccountCount(),
                s.getOpenAccountCount(),
                s.getOpenAccountCount() - s.getOverdueAccountCount(),
                s.getOverdueAccountCount(),
                s.getPaidOffAccountCount(),
                s.getTotalExecutedAmount(),
                s.getTotalOutstandingBalance(),
                s.getOverdueBalance(),
                RateUtils.percent(s.getOverdueBalance(), s.getTotalOutstandingBalance()),
                s.getOverdue30AccountCount(),
                s.getOverdue30Balance(),
                RateUtils.percent(s.getOverdue30Balance(), s.getTotalOutstandingBalance()),
                applicationStatusCounts
        );
    }
}