package io.github.iooe9094.loan.statistics.mapper;

import io.github.iooe9094.loan.statistics.domain.AccountSummary;
import io.github.iooe9094.loan.statistics.domain.ApplicationStatusCount;
import io.github.iooe9094.loan.statistics.domain.CustomerLoanStatistics;
import io.github.iooe9094.loan.statistics.domain.MonthlyTrend;
import io.github.iooe9094.loan.statistics.domain.OverdueAccount;
import io.github.iooe9094.loan.statistics.domain.OverdueBucket;
import io.github.iooe9094.loan.statistics.domain.OverdueBucketStatistics;
import io.github.iooe9094.loan.statistics.domain.ProductStatistics;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface StatisticsMapper {

    AccountSummary selectAccountSummary(@Param("baseDate") LocalDate baseDate);

    List<ApplicationStatusCount> selectApplicationStatusCounts();

    /** 상품별 집계 + ROLLUP 합계 행(마지막 행) */
    List<ProductStatistics> selectProductStatistics(@Param("baseDate") LocalDate baseDate);

    /** 고객별 대출 집계 (잔액 순위는 전체 고객 기준, 필터는 순위 계산 후 적용) */
    List<CustomerLoanStatistics> selectCustomerLoanStatistics(@Param("baseDate") LocalDate baseDate,
                                                              @Param("overdueOnly") boolean overdueOnly,
                                                              @Param("limit") int limit);

    /** 월별 추이: fromDate(월 첫날)부터 monthCount개월, 실적 없는 달도 0으로 포함 */
    List<MonthlyTrend> selectMonthlyTrend(@Param("fromDate") LocalDate fromDate,
                                          @Param("monthCount") int monthCount);

    /** 연체 구간별 집계 (연체가 있는 구간만 반환) */
    List<OverdueBucketStatistics> selectOverdueBuckets(@Param("baseDate") LocalDate baseDate);

    /** 연체 계좌 목록 (연체일수 긴 순), bucket이 null이면 전체 구간 */
    List<OverdueAccount> selectOverdueAccounts(@Param("baseDate") LocalDate baseDate,
                                               @Param("bucket") OverdueBucket bucket,
                                               @Param("limit") int limit);
}