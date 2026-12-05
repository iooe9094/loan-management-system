package io.github.iooe9094.loan.batch.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;

/** 연체 판정 배치 전용 대량 처리 SQL */
@Mapper
public interface OverdueBatchMapper {

    /** 상환예정일이 기준일보다 앞선 미납 회차 → OVERDUE */
    int markOverdueSchedules(@Param("baseDate") LocalDate baseDate,
                             @Param("updatedBy") String updatedBy);

    /** 연체 회차가 있는 정상 계좌 → OVERDUE */
    int markOverdueAccounts(@Param("updatedBy") String updatedBy);
}