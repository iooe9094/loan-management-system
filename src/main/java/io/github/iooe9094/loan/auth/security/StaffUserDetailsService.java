package io.github.iooe9094.loan.auth.security;

import io.github.iooe9094.loan.auth.domain.Staff;
import io.github.iooe9094.loan.auth.mapper.StaffMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.jspecify.annotations.NonNull;

/** 로그인 시 staff 테이블에서 직원 정보를 읽어 스프링 시큐리티에 전달 */
@Service
@RequiredArgsConstructor
public class StaffUserDetailsService implements UserDetailsService {

    private final StaffMapper staffMapper;

    @Override
    public @NonNull UserDetails loadUserByUsername(@NonNull String loginId) throws UsernameNotFoundException {
        Staff staff = staffMapper.selectByLoginId(loginId)
                .orElseThrow(() -> new UsernameNotFoundException("직원 없음: " + loginId));

        return User.withUsername(staff.getLoginId())
                .password(staff.getPasswordHash())
                .roles(staff.getRole())               // 권한명: ROLE_ADMIN
                .disabled(!staff.isActive())          // 사용중지 직원은 로그인 불가
                .build();
    }
}