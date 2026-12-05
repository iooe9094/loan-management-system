package io.github.iooe9094.loan.batch.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record BusinessDateChangeRequest(
        @NotNull(message = "변경할 영업일을 입력해 주세요.")
        LocalDate businessDate
) {
}