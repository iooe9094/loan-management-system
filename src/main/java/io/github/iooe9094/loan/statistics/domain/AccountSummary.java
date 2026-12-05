package io.github.iooe9094.loan.statistics.domain;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/** 계좌 집계 결과 (집계 쿼리 1행) */
@Getter
@Setter
public class AccountSummary {

    private long totalAccountCount;         // 전체 계좌
    private long openAccountCount;          // 미완제 계좌
    private long paidOffAccountCount;       // 완제 계좌
    private long overdueAccountCount;       // 연체 계좌 (1일 이상)
    private long overdue30AccountCount;     // 30일 이상 연체 계좌

    private BigDecimal totalExecutedAmount;     // 실행 총액
    private BigDecimal totalOutstandingBalance; // 총 대출잔액
    private BigDecimal overdueBalance;          // 연체 잔액 (1일 이상)
    private BigDecimal overdue30Balance;        // 30일 이상 연체 잔액
}