package io.github.iooe9094.loan.auth.security;

import io.github.iooe9094.loan.auth.domain.Staff;
import io.github.iooe9094.loan.auth.mapper.StaffMapper;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 서버 시작 시 관리자 계정이 없으면 환경 변수(ADMIN_PASSWORD)로 생성.
 * 비밀번호(해시 포함)를 SQL 파일·저장소에 두지 않기 위한 방식.
 * 이미 있으면 아무것도 바꾸지 않는다.
 * 단, app.admin.reset-password=true이면 비밀번호를 설정 값으로 재설정한다 (비밀번호 교체·분실 시 1회용).
 */
@Slf4j
@Component
public class AdminAccountInitializer implements ApplicationRunner {

    private static final int MIN_PASSWORD_LENGTH = 8;

    private final StaffMapper staffMapper;
    private final PasswordEncoder passwordEncoder;
    private final String loginId;
    private final String staffName;
    private final String password;
    private final boolean resetPassword;

    public AdminAccountInitializer(StaffMapper staffMapper,
                                   PasswordEncoder passwordEncoder,
                                   @Value("${app.admin.login-id}") String loginId,
                                   @Value("${app.admin.name}") String staffName,
                                   @Value("${app.admin.password}") String password,
                                   @Value("${app.admin.reset-password:false}") boolean resetPassword) {
        this.staffMapper = staffMapper;
        this.passwordEncoder = passwordEncoder;
        this.loginId = loginId;
        this.staffName = staffName;
        this.password = password;
        this.resetPassword = resetPassword;
    }

    @Override
    public void run(@NonNull ApplicationArguments args) {
        if (staffMapper.countByLoginId(loginId) > 0) {
            if (resetPassword) {
                resetAdminPassword();
            } else {
                log.info("관리자 계정 확인: {}", loginId);
            }
            return;
        }

        if (password == null || password.isBlank()) {
            log.warn("ADMIN_PASSWORD 환경 변수가 없어 관리자 계정을 만들지 않았습니다.");
            return;
        }
        validatePasswordLength();

        staffMapper.insertStaff(Staff.newAdmin(loginId, passwordEncoder.encode(password), staffName));
        log.info("관리자 계정을 생성했습니다: {}", loginId);
    }

    /** 비밀번호 재설정: 로그에는 비밀번호를 남기지 않는다 */
    private void resetAdminPassword() {
        if (password == null || password.isBlank()) {
            throw new IllegalStateException("비밀번호 재설정이 요청되었지만 ADMIN_PASSWORD가 비어 있습니다.");
        }
        validatePasswordLength();

        staffMapper.updatePasswordHash(loginId, passwordEncoder.encode(password));
        log.warn("관리자 비밀번호를 설정 값으로 재설정했습니다: {} (app.admin.reset-password 설정을 지우세요)", loginId);
    }

    /** 약한 비밀번호로 계정이 만들어지느니 서버를 띄우지 않는다 (fail fast) */
    private void validatePasswordLength() {
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalStateException("ADMIN_PASSWORD는 " + MIN_PASSWORD_LENGTH + "자 이상이어야 합니다.");
        }
    }
}