package io.github.iooe9094.loan.privacy.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 원문 조회 요청: 사유 필수 */
public record UnmaskRequest(
        @NotBlank(message = "조회 사유를 입력해 주세요.")
        @Size(min = 5, max = 200, message = "조회 사유는 5자 이상 200자 이하로 입력해 주세요.")
        String reason
) {
}