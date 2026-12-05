package io.github.iooe9094.loan.auth.dto;

import java.time.LocalDateTime;

/** 로그인 결과. previousLoginAt: 직전 로그인 일시 (처음이면 null) */
public record LoginResponse(
        String loginId,
        String staffName,
        String role,
        LocalDateTime previousLoginAt
) {
}