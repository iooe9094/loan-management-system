package io.github.iooe9094.loan.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReasonRequest(

        @NotBlank(message = "사유는 필수입니다.")
        @Size(max = 500, message = "사유는 500자 이하입니다.")
        String reason
) {
}