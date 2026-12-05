package io.github.iooe9094.loan.statistics.service;

import io.github.iooe9094.loan.application.domain.ApplicationStatus;
import io.github.iooe9094.loan.batch.service.BusinessDateService;
import io.github.iooe9094.loan.common.exception.BusinessException;
import io.github.iooe9094.loan.common.exception.ErrorCode;
import io.github.iooe9094.loan.statistics.domain.AccountSummary;
import io.github.iooe9094.loan.statistics.domain.ApplicationStatusCount;
import io.github.iooe9094.loan.statistics.domain.MonthlyTrend;
import io.github.iooe9094.loan.statistics.domain.OverdueAccount;
import io.github.iooe9094.loan.statistics.domain.OverdueBucket;
import io.github.iooe9094.loan.statistics.domain.OverdueBucketStatistics;
import io.github.iooe9094.loan.statistics.domain.ProductStatistics;
import io.github.iooe9094.loan.statistics.dto.CustomerLoanRow;
import io.github.iooe9094.loan.statistics.dto.CustomerLoanStatisticsResponse;
import io.github.iooe9094.loan.statistics.dto.DashboardSummaryResponse;
import io.github.iooe9094.loan.statistics.dto.MonthlyTrendResponse;
import io.github.iooe9094.loan.statistics.dto.OverdueAccountRow;
import io.github.iooe9094.loan.statistics.dto.OverdueBucketRow;
import io.github.iooe9094.loan.statistics.dto.OverdueStatisticsResponse;
import io.github.iooe9094.loan.statistics.dto.ProductStatisticsResponse;
import io.github.iooe9094.loan.statistics.dto.ProductStatisticsRow;
import io.github.iooe9094.loan.statistics.dto.RateUtils;
import io.github.iooe9094.loan.statistics.dto.StatusCountResponse;
import io.github.iooe9094.loan.statistics.mapper.StatisticsMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatisticsService {

    private static final int MAX_LIMIT = 100;
    private static final int DEFAULT_MONTHS = 12;
    private static final int MAX_MONTHS = 36;

    private final StatisticsMapper statisticsMapper;
    private final BusinessDateService businessDateService;

    // =========================================================
    // 16-1. 대시보드 요약
    // =========================================================

    @Transactional(readOnly = true)
    public DashboardSummaryResponse getSummary() {
        LocalDate baseDate = businessDateService.today();

        AccountSummary accountSummary = statisticsMapper.selectAccountSummary(baseDate);

        return DashboardSummaryResponse.of(baseDate, accountSummary, applicationStatusCounts());
    }

    /** 신청 상태별 건수. 건수가 0인 상태도 0으로 포함하고, 업무 흐름 순서대로 정렬 */
    private List<StatusCountResponse> applicationStatusCounts() {
        Map<ApplicationStatus, Long> counts = statisticsMapper.selectApplicationStatusCounts().stream()
                .collect(Collectors.toMap(
                        ApplicationStatusCount::getStatus,
                        ApplicationStatusCount::getApplicationCount));

        return Arrays.stream(ApplicationStatus.values())
                .map(status -> new StatusCountResponse(
                        status.name(),
                        status.getDescription(),
                        counts.getOrDefault(status, 0L)))
                .toList();
    }

    // =========================================================
    // 16-2. 상품별 현황
    // =========================================================

    @Transactional(readOnly = true)
    public ProductStatisticsResponse getProductStatistics() {
        LocalDate baseDate = businessDateService.today();

        Map<Boolean, List<ProductStatisticsRow>> split =
                statisticsMapper.selectProductStatistics(baseDate).stream()
                        .collect(Collectors.partitioningBy(
                                ProductStatistics::isTotalRowFlag,
                                Collectors.mapping(ProductStatisticsRow::from, Collectors.toList())));

        List<ProductStatisticsRow> products = split.get(false);
        ProductStatisticsRow total = split.get(true).isEmpty() ? null : split.get(true).getFirst();

        return new ProductStatisticsResponse(baseDate, products, total);
    }

    // =========================================================
    // 16-3. 고객별 대출 현황 (잔액 상위)
    // =========================================================

    @Transactional(readOnly = true)
    public CustomerLoanStatisticsResponse getCustomerLoanStatistics(boolean overdueOnly, int limit) {
        LocalDate baseDate = businessDateService.today();

        List<CustomerLoanRow> customers =
                statisticsMapper.selectCustomerLoanStatistics(baseDate, overdueOnly, safeLimit(limit)).stream()
                        .map(CustomerLoanRow::from)
                        .toList();

        return new CustomerLoanStatisticsResponse(baseDate, overdueOnly, customers);
    }

    // =========================================================
    // 16-4. 월별 실행·상환 추이
    // =========================================================

    /**
     * @param from 시작 월 (null이면 종료 월 기준 최근 12개월)
     * @param to   종료 월 (null이면 영업일이 속한 달)
     */
    @Transactional(readOnly = true)
    public MonthlyTrendResponse getMonthlyTrend(YearMonth from, YearMonth to) {
        LocalDate baseDate = businessDateService.today();

        YearMonth end = (to != null) ? to : YearMonth.from(baseDate);
        YearMonth start = (from != null) ? from : end.minusMonths(DEFAULT_MONTHS - 1);

        if (start.isAfter(end)) {
            throw new BusinessException(ErrorCode.INVALID_PERIOD,
                    String.format("시작 월(%s)이 종료 월(%s)보다 늦습니다.", start, end));
        }

        long monthCount = ChronoUnit.MONTHS.between(start, end) + 1;
        if (monthCount > MAX_MONTHS) {
            throw new BusinessException(ErrorCode.INVALID_PERIOD,
                    String.format("조회 기간은 최대 %d개월입니다. (요청: %d개월)", MAX_MONTHS, monthCount));
        }

        List<MonthlyTrend> months = statisticsMapper.selectMonthlyTrend(start.atDay(1), (int) monthCount);

        return new MonthlyTrendResponse(baseDate, start.toString(), end.toString(), months);
    }

    // =========================================================
    // 16-5. 연체 현황
    // =========================================================

    /**
     * @param bucket 목록에 적용할 연체 구간 (null이면 전체). 구간별 집계에는 적용하지 않음
     * @param limit  목록 최대 건수
     */
    @Transactional(readOnly = true)
    public OverdueStatisticsResponse getOverdueStatistics(OverdueBucket bucket, int limit) {
        LocalDate baseDate = businessDateService.today();
        BigDecimal totalOutstanding =
                statisticsMapper.selectAccountSummary(baseDate).getTotalOutstandingBalance();

        // 1) 구간별 집계: 연체가 없는 구간도 0으로 채워서 항상 4구간
        Map<OverdueBucket, OverdueBucketStatistics> stats = statisticsMapper.selectOverdueBuckets(baseDate).stream()
                .collect(Collectors.toMap(OverdueBucketStatistics::getBucket, Function.identity()));

        List<OverdueBucketRow> buckets = Arrays.stream(OverdueBucket.values())
                .map(b -> OverdueBucketRow.of(b, stats.get(b), totalOutstanding))
                .toList();

        long overdueAccountCount = buckets.stream().mapToLong(OverdueBucketRow::accountCount).sum();
        BigDecimal overdueBalance = buckets.stream()
                .map(OverdueBucketRow::outstandingBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 2) 연체 계좌 목록
        List<OverdueAccount> accounts = statisticsMapper.selectOverdueAccounts(baseDate, bucket, safeLimit(limit));
        long accountTotalCount = accounts.isEmpty() ? 0 : accounts.getFirst().getTotalCount();

        return new OverdueStatisticsResponse(
                baseDate,
                overdueAccountCount,
                overdueBalance,
                RateUtils.percent(overdueBalance, totalOutstanding),
                buckets,
                bucket,
                accountTotalCount,
                accounts.stream().map(OverdueAccountRow::from).toList());
    }

    // =========================================================
    // 공통
    // =========================================================

    private int safeLimit(int limit) {
        return Math.min(Math.max(limit, 1), MAX_LIMIT);
    }
}