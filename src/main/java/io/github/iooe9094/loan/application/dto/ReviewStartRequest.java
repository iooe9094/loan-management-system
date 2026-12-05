package io.github.iooe9094.loan.application.dto;

import jakarta.validation.constraints.Size;

public record ReviewStartRequest(

        @Size(max = 500, message = "의견은 500자 이하입니다.")
        String comment
) {
}