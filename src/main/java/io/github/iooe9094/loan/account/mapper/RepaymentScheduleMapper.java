package io.github.iooe9094.loan.account.mapper;

import io.github.iooe9094.loan.account.domain.RepaymentSchedule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RepaymentScheduleMapper {

    // 스케줄 여러 건 한 번에 저장
    int insertSchedules(@Param("schedules") List<RepaymentSchedule> schedules);

    // 계좌별 스케줄 조회 (회차순)
    List<RepaymentSchedule> selectSchedulesByAccountId(Long accountId);
}