package io.github.iooe9094.loan.auth.dto;

import jakarta.validation.constraints.NotBlank;
import org.jspecify.annotations.NonNull;

public record LoginRequest(
        @NotBlank(message = "아이디를 입력해 주세요.")
        String loginId,

        @NotBlank(message = "비밀번호를 입력해 주세요.")
        String password
) {
    /** 레코드 기본 toString()은 모든 필드를 출력 → 로그에 비밀번호가 남지 않도록 가림 */
    @Override
    public @NonNull String toString() {
        return "LoginRequest[loginId=" + loginId + ", password=****]";
    }
}