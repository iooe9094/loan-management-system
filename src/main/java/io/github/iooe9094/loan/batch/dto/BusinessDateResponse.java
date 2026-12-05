package io.github.iooe9094.loan.batch.dto;

import io.github.iooe9094.loan.batch.domain.BusinessDate;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.Locale;

public record BusinessDateResponse(
        LocalDate businessDate,
        String dayOfWeek,
        boolean weekend,
        LocalDateTime updatedAt,
        String updatedBy
) {
    public static BusinessDateResponse from(BusinessDate date) {
        DayOfWeek dow = date.getBusinessDate().getDayOfWeek();

        return new BusinessDateResponse(
                date.getBusinessDate(),
                dow.getDisplayName(TextStyle.SHORT, Locale.KOREAN),      // "월", "화", ...
                dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY,
                date.getUpdatedAt(),
                date.getUpdatedBy()
        );
    }
}