package io.github.iooe9094.loan.customer.dto;
import org.jspecify.annotations.NonNull;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** 실명번호로 고객 찾기. URL에 남지 않도록 본문(POST)으로 받음 */
public record ResidentNoSearchRequest(
        @NotBlank(message = "주민등록번호를 입력해 주세요.")
        @Pattern(regexp = "^\\d{6}-?\\d{7}$", message = "주민등록번호 형식이 올바르지 않습니다.")
        String residentNo
) {
    /** 레코드 기본 toString()은 원문을 출력 → 로그 유출 방지 */
    @Override
    public @NonNull String toString() {
        return "ResidentNoSearchRequest[residentNo=****]";
    }
}