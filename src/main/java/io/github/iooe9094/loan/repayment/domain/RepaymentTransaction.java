package io.github.iooe9094.loan.repayment.domain;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class RepaymentTransaction {

    // ===== repayment_transaction 테이블 컬럼 =====
    private Long transactionId;
    private Long accountId;
    private Long scheduleId;
    private TransactionType transactionType;
    private BigDecimal amount;                  // 거래금액 = 원금 + 이자 + 연체이자
    private BigDecimal principalAmount;
    private BigDecimal interestAmount;
    private BigDecimal overdueInterestAmount;   // Step 15 대비
    private BigDecimal balanceAfter;            // 거래 후 대출잔액
    private LocalDate transactionDate;
    private LocalDateTime createdAt;
    private String createdBy;

    // ===== 조회 전용 (JOIN) =====
    private Integer installmentNo;              // 몇 회차 납입이었는지
}