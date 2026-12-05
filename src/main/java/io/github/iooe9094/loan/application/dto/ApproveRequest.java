package io.github.iooe9094.loan.application.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ApproveRequest(

        @NotNull(message = "승인금액은 필수입니다.")
        @Positive(message = "승인금액은 0보다 커야 합니다.")
        @Digits(integer = 15, fraction = 0, message = "금액은 원 단위 정수로 입력해 주세요.")
        BigDecimal approvedAmount,

        @Size(max = 500, message = "의견은 500자 이하입니다.")
        String comment
) {
}