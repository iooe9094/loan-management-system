package io.github.iooe9094.loan.statistics.dto;

public record StatusCountResponse(
        String status,
        String statusName,
        long count
) {
}