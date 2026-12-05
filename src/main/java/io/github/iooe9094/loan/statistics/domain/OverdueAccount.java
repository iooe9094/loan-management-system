package io.github.iooe9094.loan.statistics.domain;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/** 연체 계좌 1행 */
@Getter
@Setter
public class OverdueAccount {

    private OverdueBucket bucket;
    private Long accountId;
    private String accountNo;
    private Long customerId;
    private String customerName;
    private String productName;

    private LocalDate oldestDueDate;            // 가장 오래된 미납 상환예정일
    private int overdueDays;
    private int overdueInstallmentCount;        // 연체 회차 수
    private BigDecimal overdueAmount;           // 연체 회차 원리금 합계
    private BigDecimal outstandingBalance;

    private long totalCount;                    // COUNT(*) OVER (): 필터 결과 전체 건수
}