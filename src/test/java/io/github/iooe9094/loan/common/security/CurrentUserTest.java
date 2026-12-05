package io.github.iooe9094.loan.common.security;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.assertj.core.api.Assertions.assertThat;

class CurrentUserTest {

    @AfterEach
    void clear() {
        // 스레드에 남은 인증 정보가 다음 테스트에 영향을 주지 않도록 비움
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("로그인 정보가 없으면 SYSTEM (서버 시작 초기화 등)")
    void noAuthentication() {
        assertThat(CurrentUser.loginId()).isEqualTo("SYSTEM");
    }

    @Test
    @DisplayName("익명 사용자는 anonymousUser가 아니라 SYSTEM")
    void anonymous() {
        SecurityContextHolder.getContext().setAuthentication(
                new AnonymousAuthenticationToken("key", "anonymousUser",
                        AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS")));

        assertThat(CurrentUser.loginId()).isEqualTo("SYSTEM");
    }

    @Test
    @DisplayName("로그인한 직원은 로그인 아이디")
    void authenticated() {
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated("admin", null,
                        AuthorityUtils.createAuthorityList("ROLE_ADMIN")));

        assertThat(CurrentUser.loginId()).isEqualTo("admin");
    }
}