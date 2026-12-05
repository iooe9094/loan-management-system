package io.github.iooe9094.loan.auth.domain;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/** 직원 (로그인 사용자) */
@Getter
@Setter
public class Staff {

    public static final String ROLE_ADMIN = "ADMIN";

    private Long staffId;
    private String loginId;
    private String passwordHash;        // 응답에 절대 포함하지 않음
    private String staffName;
    private String role;
    private StaffStatus status;
    private LocalDateTime lastLoginAt;
    private LocalDateTime createdAt;
    private String createdBy;

    public boolean isActive() {
        return status == StaffStatus.ACTIVE;
    }

    /** 신규 관리자 (비밀번호는 이미 해시된 값을 받음) */
    public static Staff newAdmin(String loginId, String passwordHash, String staffName) {
        Staff staff = new Staff();
        staff.loginId = loginId;
        staff.passwordHash = passwordHash;
        staff.staffName = staffName;
        staff.role = ROLE_ADMIN;
        staff.status = StaffStatus.ACTIVE;
        staff.createdBy = "SYSTEM";
        return staff;
    }
}