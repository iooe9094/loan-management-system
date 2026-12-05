package io.github.iooe9094.loan.account.mapper;

import io.github.iooe9094.loan.account.domain.RepaymentSchedule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Mapper
public interface RepaymentScheduleMapper {

    int insertSchedules(@Param("schedules") List<RepaymentSchedule> schedules);

    List<RepaymentSchedule> selectSchedulesByAccountId(Long accountId);

    // ===== Step 14 추가 =====

    // 가장 오래된 미납 회차 (예정·연체)
    Optional<RepaymentSchedule> selectNextUnpaid(Long accountId);

    // 미납 회차 수
    int countUnpaid(Long accountId);

    // 회차 납입 처리
    int markPaid(@Param("scheduleId") Long scheduleId,
                 @Param("paidAmount") BigDecimal paidAmount,
                 @Param("paidDate") LocalDate paidDate,
                 @Param("updatedBy") String updatedBy);
}