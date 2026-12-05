package io.github.iooe9094.loan.statistics.domain;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/** 월별 실행·상환 추이 1행 */
@Getter
@Setter
public class MonthlyTrend {

    private String yearMonth;                   // "2027-03"

    // 실행
    private long executionCount;
    private BigDecimal executedAmount;

    // 상환 (repayment_transaction 기준)
    private long repaymentCount;
    private BigDecimal repaidAmount;            // 받은 돈 전체 = 원금 + 이자 + 연체이자
    private BigDecimal repaidPrincipal;
    private BigDecimal repaidInterest;
    private BigDecimal repaidOverdueInterest;

    // 대출 자산 증감
    private BigDecimal netChange;               // 순증감 = 실행액 - 상환 원금
    private BigDecimal cumulativeNetChange;     // 조회 기간 내 누적 순증감
}