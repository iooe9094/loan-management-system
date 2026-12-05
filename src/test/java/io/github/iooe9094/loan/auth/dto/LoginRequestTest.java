package io.github.iooe9094.loan.auth.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LoginRequestTest {

    @Test
    @DisplayName("toString()에 비밀번호가 노출되지 않음 (로그 유출 방지)")
    void toStringMasksPassword() {
        LoginRequest request = new LoginRequest("admin", "LoanAdmin2026");

        assertThat(request.toString())
                .contains("admin")
                .doesNotContain("LoanAdmin2026");
    }
}