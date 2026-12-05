package io.github.iooe9094.loan.privacy.mapper;

import io.github.iooe9094.loan.privacy.domain.PrivacyAccessLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PrivacyAccessLogMapper {

    int insertLog(PrivacyAccessLog log);

    /** 최근 기록 (조건이 null이면 전체) */
    List<PrivacyAccessLog> selectLogs(@Param("targetId") Long targetId,
                                      @Param("accessedBy") String accessedBy,
                                      @Param("limit") int limit);
}