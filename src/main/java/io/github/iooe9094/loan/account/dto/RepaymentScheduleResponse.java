package io.github.iooe9094.loan.account.dto;

import io.github.iooe9094.loan.account.domain.RepaymentSchedule;
import io.github.iooe9094.loan.account.domain.ScheduleStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RepaymentScheduleResponse(
        Long scheduleId,
        Integer installmentNo,
        LocalDate dueDate,
        BigDecimal principalAmount,
        BigDecimal interestAmount,
        BigDecimal totalAmount,
        BigDecimal remainingBalance,
        BigDecimal paidAmount,
        LocalDate paidDate,
        ScheduleStatus status,
        String statusName
) {
    public static RepaymentScheduleResponse from(RepaymentSchedule schedule) {
        return new RepaymentScheduleResponse(
                schedule.getScheduleId(),
                schedule.getInstallmentNo(),
                schedule.getDueDate(),
                schedule.getPrincipalAmount(),
                schedule.getInterestAmount(),
                schedule.getTotalAmount(),
                schedule.getRemainingBalance(),
                schedule.getPaidAmount(),
                schedule.getPaidDate(),
                schedule.getStatus(),
                schedule.getStatus().getDescription()
        );
    }
}