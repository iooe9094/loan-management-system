package io.github.iooe9094.loan.statistics.dto;

import io.github.iooe9094.loan.statistics.domain.MonthlyTrend;

import java.time.LocalDate;
import java.util.List;

public record MonthlyTrendResponse(
        LocalDate baseDate,
        String from,
        String to,
        List<MonthlyTrend> months
) {
}