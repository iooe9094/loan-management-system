package io.github.iooe9094.loan.statistics.domain;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/** 연체 구간별 집계 1행 */
@Getter
@Setter
public class OverdueBucketStatistics {

    private OverdueBucket bucket;
    private long accountCount;
    private BigDecimal outstandingBalance;     // 해당 구간 계좌들의 대출잔액
    private BigDecimal overdueAmount;          // 연체된 회차 원리금 합계
}