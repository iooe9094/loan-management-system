package io.github.iooe9094.loan.account.domain;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class RepaymentSchedule {
    private Long scheduleId;
    private Long accountId;
    private Integer installmentNo;            // 회차
    private LocalDate dueDate;                // 상환예정일
    private BigDecimal principalAmount;       // 상환원금
    private BigDecimal interestAmount;        // 이자
    private BigDecimal totalAmount;           // 납입합계
    private BigDecimal remainingBalance;      // 상환후잔액(예정)
    private BigDecimal paidAmount;            // 실제납입액 (Step 14)
    private LocalDate paidDate;               // 실제납입일 (Step 14)
    private ScheduleStatus status;
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;

    /** 계산기 결과(ScheduleItem)를 저장용 객체로 변환 */
    public static RepaymentSchedule of(Long accountId, ScheduleItem item, String createdBy) {
        RepaymentSchedule schedule = new RepaymentSchedule();
        schedule.setAccountId(accountId);
        schedule.setInstallmentNo(item.installmentNo());
        schedule.setDueDate(item.dueDate());
        schedule.setPrincipalAmount(item.principal());
        schedule.setInterestAmount(item.interest());
        schedule.setTotalAmount(item.totalPayment());
        schedule.setRemainingBalance(item.remainingBalance());
        schedule.setCreatedBy(createdBy);
        return schedule;
    }
}