package io.github.iooe9094.loan.auth.service;

import io.github.iooe9094.loan.auth.domain.Staff;
import io.github.iooe9094.loan.auth.dto.LoginResponse;
import io.github.iooe9094.loan.auth.dto.StaffResponse;
import io.github.iooe9094.loan.auth.mapper.StaffMapper;
import io.github.iooe9094.loan.common.exception.BusinessException;
import io.github.iooe9094.loan.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final StaffMapper staffMapper;

    /**
     * 아이디·비밀번호 검증.
     * 실패 이유(아이디 없음 / 비밀번호 틀림 / 사용중지)와 상관없이 같은 오류를 돌려준다 → 계정 존재 여부 노출 방지
     */
    public Authentication authenticate(String loginId, String password) {
        try {
            return authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(loginId, password));
        } catch (AuthenticationException e) {
            // 실패 이유는 서버 로그에만 남김 (비밀번호는 절대 기록하지 않음)
            log.warn("로그인 실패: loginId={}, reason={}", loginId, e.getClass().getSimpleName());
            throw new BusinessException(ErrorCode.LOGIN_FAILED);
        }
    }

    /** 로그인 성공 기록: 직전 로그인 일시를 돌려주고 마지막 로그인 일시를 갱신 */
    @Transactional
    public LoginResponse recordLogin(String loginId) {
        Staff staff = findStaff(loginId);
        LocalDateTime previousLoginAt = staff.getLastLoginAt();

        staffMapper.updateLastLoginAt(staff.getStaffId());
        log.info("로그인 성공: loginId={}", loginId);

        return new LoginResponse(staff.getLoginId(), staff.getStaffName(), staff.getRole(), previousLoginAt);
    }

    @Transactional(readOnly = true)
    public StaffResponse getMe(String loginId) {
        return StaffResponse.from(findStaff(loginId));
    }

    private Staff findStaff(String loginId) {
        return staffMapper.selectByLoginId(loginId)
                .orElseThrow(() -> new IllegalStateException("인증된 직원 정보가 없습니다: " + loginId));
    }
}