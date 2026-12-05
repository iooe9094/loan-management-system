package io.github.iooe9094.loan.auth.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LoginRequestTest {

    /** 실제 비밀번호가 아닌 테스트 전용 값 */
    private static final String DUMMY_PASSWORD = "dummy-password-for-test";

    @Test
    @DisplayName("toString()에 비밀번호가 노출되지 않음 (로그 유출 방지)")
    void toStringMasksPassword() {
        LoginRequest request = new LoginRequest("admin", DUMMY_PASSWORD);

        assertThat(request.toString())
                .contains("admin")
                .doesNotContain(DUMMY_PASSWORD);
    }
}