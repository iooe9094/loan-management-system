package io.github.iooe9094.loan.account.dto;

import jakarta.validation.constraints.NotNull;

public record ExecuteRequest(

        @NotNull(message = "신청ID는 필수입니다.")
        Long applicationId
) {
}