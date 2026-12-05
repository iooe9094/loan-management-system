package io.github.iooe9094.loan.statistics.dto;

import java.time.LocalDate;
import java.util.List;

public record CustomerLoanStatisticsResponse(
        LocalDate baseDate,
        boolean overdueOnly,
        List<CustomerLoanRow> customers
) {
}