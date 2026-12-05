package io.github.iooe9094.loan.account.domain;

import io.github.iooe9094.loan.product.domain.RepaymentMethod;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class LoanAccount {

    // ===== loan_account 테이블 컬럼 =====
    private Long accountId;
    private String accountNo;                 // 대출계좌번호 (예: LN20261205000001)
    private Long applicationId;
    private Long customerId;
    private Long productId;
    private BigDecimal principalAmount;       // 대출원금(원)
    private BigDecimal outstandingBalance;    // 대출잔액(원)
    private BigDecimal interestRate;          // 적용금리(%)
    private RepaymentMethod repaymentMethod;
    private Integer termMonths;
    private LocalDate executionDate;          // 실행일
    private LocalDate maturityDate;           // 만기일
    private AccountStatus status;
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;

    // ===== 조회 전용 (JOIN) =====
    private String customerName;
    private String productName;
}