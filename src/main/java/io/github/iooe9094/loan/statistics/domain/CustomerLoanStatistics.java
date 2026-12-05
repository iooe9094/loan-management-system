package io.github.iooe9094.loan.statistics.domain;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/** 고객별 대출 집계 1행 */
@Getter
@Setter
public class CustomerLoanStatistics {

    private long balanceRank;                   // 잔액 순위 (RANK, 동점 같은 순위)
    private Long customerId;
    private String customerName;

    private long accountCount;
    private long openAccountCount;
    private BigDecimal totalExecutedAmount;
    private BigDecimal totalOutstandingBalance;
    private BigDecimal balanceShare;            // 전체 잔액 중 비중(%)

    private LocalDate oldestDueDate;            // 가장 오래된 미납 상환예정일 (연체 없으면 null)
    private Integer maxOverdueDays;             // 최장 연체일수 (연체 없으면 null)
}