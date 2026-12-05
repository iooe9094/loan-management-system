package io.github.iooe9094.loan.application.domain;

import io.github.iooe9094.loan.product.domain.RepaymentMethod;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class LoanApplication {

    // ===== loan_application 테이블 컬럼 =====
    private Long applicationId;
    private Long customerId;
    private Long productId;
    private BigDecimal requestedAmount;       // 신청금액(원)
    private BigDecimal approvedAmount;        // 승인금액(원) - 승인 전에는 null
    private Integer termMonths;               // 대출기간(개월)
    private BigDecimal appliedRate;           // 적용금리(%) - 신청 시점 스냅샷
    private RepaymentMethod repaymentMethod;  // 상환방식 - 신청 시점 스냅샷
    private BigDecimal annualIncome;          // 연소득(원)
    private String loanPurpose;               // 자금용도
    private ApplicationStatus status;
    private LocalDateTime createdAt;          // 접수일시
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;

    // ===== 조회 전용 (JOIN으로 가져오는 값, 저장하지 않음) =====
    private String customerName;
    private String productName;
}