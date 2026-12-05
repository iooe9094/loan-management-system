package io.github.iooe9094.loan.account.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * 계좌 상세: 계좌 정보 + 상환 스케줄표 + 합계
 */
public record LoanAccountDetailResponse(
        LoanAccountResponse account,
        List<RepaymentScheduleResponse> schedules,
        BigDecimal totalPrincipal,    // 원금 합계 (= 대출원금이어야 함)
        BigDecimal totalInterest,     // 총 이자
        BigDecimal totalPayment       // 총 납입액
) {
    public static LoanAccountDetailResponse of(LoanAccountResponse account,
                                               List<RepaymentScheduleResponse> schedules) {
        BigDecimal totalPrincipal = sum(schedules, RepaymentScheduleResponse::principalAmount);
        BigDecimal totalInterest  = sum(schedules, RepaymentScheduleResponse::interestAmount);
        BigDecimal totalPayment   = sum(schedules, RepaymentScheduleResponse::totalAmount);
        return new LoanAccountDetailResponse(account, schedules, totalPrincipal, totalInterest, totalPayment);
    }

    private static BigDecimal sum(List<RepaymentScheduleResponse> schedules,
                                  java.util.function.Function<RepaymentScheduleResponse, BigDecimal> field) {
        return schedules.stream()
                .map(field)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}