package io.github.iooe9094.loan.auth.controller;

import io.github.iooe9094.loan.auth.dto.LoginRequest;
import io.github.iooe9094.loan.auth.dto.LoginResponse;
import io.github.iooe9094.loan.auth.dto.StaffResponse;
import io.github.iooe9094.loan.auth.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.tags.Tag;

/** 로그인·내 정보 (로그아웃은 SecurityConfig의 logout 설정이 처리) */
@Tag(name = "00. 인증", description = "로그인·로그아웃·내 정보")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final SecurityContextRepository securityContextRepository;

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request,
                               HttpServletRequest httpRequest,
                               HttpServletResponse httpResponse) {
        // 1. 아이디·비밀번호 검증 (실패 시 401)
        Authentication authentication = authService.authenticate(request.loginId(), request.password());

        // 2. 세션 고정 공격 방지: 로그인 전에 쓰던 세션은 버리고 새 세션 발급
        HttpSession oldSession = httpRequest.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        httpRequest.getSession(true);

        // 3. 인증 정보를 세션에 저장 → 이후 요청은 쿠키(JSESSIONID)로 인증
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, httpRequest, httpResponse);

        // 4. 로그인 기록
        return authService.recordLogin(authentication.getName());
    }

    @GetMapping("/me")
    public StaffResponse me(Authentication authentication) {
        return authService.getMe(authentication.getName());
    }
}