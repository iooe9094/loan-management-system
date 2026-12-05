package io.github.iooe9094.loan.common.security;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 현재 처리자 아이디 (감사 컬럼 created_by·updated_by·changed_by·executed_by 기록용)
 * - 로그인한 요청: 로그인 아이디
 * - 로그인 정보가 없는 실행(서버 시작 초기화 등): SYSTEM
 */
public final class CurrentUser {

    public static final String SYSTEM = "SYSTEM";

    private CurrentUser() {
    }

    public static String loginId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return SYSTEM;
        }
        return authentication.getName();
    }
}