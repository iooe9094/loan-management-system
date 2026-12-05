package io.github.iooe9094.loan.repayment.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record RepaymentRequest(

        @NotNull(message = "상환 금액은 필수입니다.")
        @Positive(message = "상환 금액은 0보다 커야 합니다.")
        @Digits(integer = 15, fraction = 0, message = "금액은 원 단위 정수로 입력해 주세요.")
        BigDecimal amount
) {
}