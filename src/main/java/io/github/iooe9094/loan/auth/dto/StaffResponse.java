package io.github.iooe9094.loan.auth.dto;

import io.github.iooe9094.loan.auth.domain.Staff;

import java.time.LocalDateTime;

/** 로그인한 직원 정보 (비밀번호 해시는 절대 포함하지 않음) */
public record StaffResponse(
        String loginId,
        String staffName,
        String role,
        LocalDateTime lastLoginAt
) {
    public static StaffResponse from(Staff staff) {
        return new StaffResponse(
                staff.getLoginId(),
                staff.getStaffName(),
                staff.getRole(),
                staff.getLastLoginAt());
    }
}