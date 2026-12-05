package io.github.iooe9094.loan.repayment.dto;

import io.github.iooe9094.loan.account.domain.LoanAccount;
import io.github.iooe9094.loan.account.domain.RepaymentSchedule;
import io.github.iooe9094.loan.repayment.domain.OverdueInterestCalculator;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 납입 예정액: 회차 원리금 + 연체이자 (기준일 = 영업일)
 * 조회 API와 실제 상환 처리가 같은 계산을 사용한다.
 */
public record RepaymentDueResponse(
        Long accountId,
        String accountNo,
        Integer installmentNo,
        LocalDate dueDate,                  // 상환예정일
        LocalDate baseDate,                 // 계산 기준일 (영업일)
        BigDecimal principalAmount,
        BigDecimal interestAmount,
        BigDecimal scheduledAmount,         // 회차 원리금
        long overdueDays,
        BigDecimal overdueRate,             // 연체이자율(%), 연체가 아니면 null
        BigDecimal overdueInterestAmount,
        BigDecimal totalDueAmount           // 납입할 금액 = 원리금 + 연체이자
) {
    public static RepaymentDueResponse of(LoanAccount account, RepaymentSchedule schedule, LocalDate baseDate) {
        long days = OverdueInterestCalculator.overdueDays(schedule.getDueDate(), baseDate);

        BigDecimal overdueInterest = OverdueInterestCalculator.calculate(
                schedule.getTotalAmount(), account.getInterestRate(), schedule.getDueDate(), baseDate);

        BigDecimal overdueRate = (days > 0)
                ? OverdueInterestCalculator.overdueRate(account.getInterestRate())
                : null;

        return new RepaymentDueResponse(
                account.getAccountId(),
                account.getAccountNo(),
                schedule.getInstallmentNo(),
                schedule.getDueDate(),
                baseDate,
                schedule.getPrincipalAmount(),
                schedule.getInterestAmount(),
                schedule.getTotalAmount(),
                days,
                overdueRate,
                overdueInterest,
                schedule.getTotalAmount().add(overdueInterest)
        );
    }
}