package io.github.iooe9094.loan.account.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 상환 스케줄 1회차 계산 결과
 */
public record ScheduleItem(
        int installmentNo,              // 회차
        LocalDate dueDate,              // 상환 예정일
        BigDecimal principal,           // 상환 원금
        BigDecimal interest,            // 이자
        BigDecimal totalPayment,        // 납입 합계 (원금 + 이자)
        BigDecimal remainingBalance     // 상환 후 남은 원금
) {
}