package io.github.iooe9094.loan.common.config;

import io.github.iooe9094.loan.auth.security.SecurityErrorWriter;
import io.github.iooe9094.loan.common.exception.ErrorCode;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.security.web.csrf.CsrfTokenRepository;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /** API 문서 경로 (운영에서는 springdoc 설정으로 문서 자체가 꺼짐) */
    private static final String[] API_DOCS_PATHS = {
            "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**"
    };

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   CsrfTokenRepository csrfTokenRepository) {
        http
                // CSRF: 화면이 XSRF-TOKEN 쿠키 값을 X-XSRF-TOKEN 헤더로 보내야 POST·PUT·DELETE 처리
                // (SameSite=Strict 세션 쿠키와 함께 다층 방어)
                .csrf(csrf -> csrf
                        .spa()
                        .csrfTokenRepository(csrfTokenRepository))
                // 기본 로그인 화면·Basic 인증 사용 안 함 → JSON 로그인 API 사용
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/api/auth/csrf").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        .requestMatchers(API_DOCS_PATHS).permitAll()
                        .requestMatchers("/error").permitAll()
                        .anyRequest().authenticated())

                // 401(로그인 안 함)·403(권한 없음 / CSRF 토큰 오류)을 JSON으로
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, e) ->
                                SecurityErrorWriter.write(response, ErrorCode.UNAUTHORIZED))
                        .accessDeniedHandler((request, response, e) ->
                                SecurityErrorWriter.write(response, e instanceof CsrfException
                                        ? ErrorCode.CSRF_TOKEN_INVALID
                                        : ErrorCode.ACCESS_DENIED)))

                // 로그아웃: 세션 폐기 + 쿠키 삭제 → 204 (CSRF 토큰도 함께 폐기됨)
                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .logoutSuccessHandler((request, response, authentication) ->
                                response.setStatus(HttpServletResponse.SC_NO_CONTENT)));

        return http.build();
    }

    /**
     * CSRF 토큰 저장소: XSRF-TOKEN 쿠키
     * - HttpOnly 해제: 화면(JS)이 값을 읽어 헤더에 넣어야 하므로
     * - SameSite=Strict: 다른 사이트에서 보낸 요청에는 쿠키가 붙지 않음
     */
    @Bean
    public CsrfTokenRepository csrfTokenRepository() {
        CookieCsrfTokenRepository repository = CookieCsrfTokenRepository.withHttpOnlyFalse();
        repository.setCookieCustomizer(cookie -> cookie.sameSite("Strict"));
        return repository;
    }

    /** 저장 형식: {bcrypt}$2a$10$... (알고리즘 이름 + 해시) */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    /** 로그인 API에서 아이디·비밀번호 검증에 사용 */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) {
        return configuration.getAuthenticationManager();
    }

    /** 로그인 성공 후 인증 정보를 세션에 저장 */
    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }
}