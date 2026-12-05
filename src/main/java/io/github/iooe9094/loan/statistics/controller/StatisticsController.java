package io.github.iooe9094.loan.statistics.controller;

import io.github.iooe9094.loan.statistics.domain.OverdueBucket;
import io.github.iooe9094.loan.statistics.dto.CustomerLoanStatisticsResponse;
import io.github.iooe9094.loan.statistics.dto.DashboardSummaryResponse;
import io.github.iooe9094.loan.statistics.dto.MonthlyTrendResponse;
import io.github.iooe9094.loan.statistics.dto.OverdueStatisticsResponse;
import io.github.iooe9094.loan.statistics.dto.ProductStatisticsResponse;
import io.github.iooe9094.loan.statistics.service.StatisticsService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;

@Tag(name = "08. 통계", description = "대시보드·상품별·고객별·월별·연체 현황")
@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/summary")
    public DashboardSummaryResponse getSummary() {
        return statisticsService.getSummary();
    }

    @GetMapping("/products")
    public ProductStatisticsResponse getProductStatistics() {
        return statisticsService.getProductStatistics();
    }

    @GetMapping("/customers")
    public CustomerLoanStatisticsResponse getCustomerLoanStatistics(
            @RequestParam(defaultValue = "false") boolean overdueOnly,
            @RequestParam(defaultValue = "20") int limit) {
        return statisticsService.getCustomerLoanStatistics(overdueOnly, limit);
    }

    /** 예: /api/statistics/monthly?from=2027-01&to=2027-05 */
    @GetMapping("/monthly")
    public MonthlyTrendResponse getMonthlyTrend(
            @RequestParam(required = false) YearMonth from,
            @RequestParam(required = false) YearMonth to) {
        return statisticsService.getMonthlyTrend(from, to);
    }

    /** 예: /api/statistics/overdue?bucket=D30_59&limit=50 */
    @GetMapping("/overdue")
    public OverdueStatisticsResponse getOverdueStatistics(
            @RequestParam(required = false) OverdueBucket bucket,
            @RequestParam(defaultValue = "50") int limit) {
        return statisticsService.getOverdueStatistics(bucket, limit);
    }
}