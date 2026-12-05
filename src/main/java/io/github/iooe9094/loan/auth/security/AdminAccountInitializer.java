package io.github.iooe9094.loan.auth.security;

import io.github.iooe9094.loan.auth.domain.Staff;
import io.github.iooe9094.loan.auth.mapper.StaffMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.jspecify.annotations.NonNull;

/**
 * 서버 시작 시 관리자 계정이 없으면 환경 변수(ADMIN_PASSWORD)로 생성.
 * 비밀번호(해시 포함)를 SQL 파일·저장소에 두지 않기 위한 방식.
 * 이미 있으면 아무것도 바꾸지 않는다.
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

    public AdminAccountInitializer(StaffMapper staffMapper,
                                   PasswordEncoder passwordEncoder,
                                   @Value("${app.admin.login-id}") String loginId,
                                   @Value("${app.admin.name}") String staffName,
                                   @Value("${app.admin.password}") String password) {
        this.staffMapper = staffMapper;
        this.passwordEncoder = passwordEncoder;
        this.loginId = loginId;
        this.staffName = staffName;
        this.password = password;
    }

    @Override
    public void run(@NonNull ApplicationArguments args) {
        if (staffMapper.countByLoginId(loginId) > 0) {
            log.info("관리자 계정 확인: {}", loginId);
            return;
        }

        if (password == null || password.isBlank()) {
            log.warn("ADMIN_PASSWORD 환경 변수가 없어 관리자 계정을 만들지 않았습니다.");
            return;
        }

        if (password.length() < MIN_PASSWORD_LENGTH) {
            // 약한 비밀번호로 계정이 만들어지느니 서버를 띄우지 않는다 (fail fast)
            throw new IllegalStateException("ADMIN_PASSWORD는 " + MIN_PASSWORD_LENGTH + "자 이상이어야 합니다.");
        }

        staffMapper.insertStaff(Staff.newAdmin(loginId, passwordEncoder.encode(password), staffName));
        log.info("관리자 계정을 생성했습니다: {}", loginId);
    }
}