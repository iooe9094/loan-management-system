package io.github.iooe9094.loan.auth.mapper;

import io.github.iooe9094.loan.auth.domain.Staff;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Optional;

@Mapper
public interface StaffMapper {

    Optional<Staff> selectByLoginId(@Param("loginId") String loginId);

    int countByLoginId(@Param("loginId") String loginId);

    int insertStaff(Staff staff);

    int updateLastLoginAt(@Param("staffId") Long staffId);

    int updatePasswordHash(@Param("loginId") String loginId, @Param("passwordHash") String passwordHash);
}