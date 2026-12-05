package io.github.iooe9094.loan.batch.mapper;

import io.github.iooe9094.loan.batch.domain.BusinessDate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;

@Mapper
public interface BusinessDateMapper {

    BusinessDate selectBusinessDate();

    /** 낙관적 락: 현재 영업일이 expectedDate일 때만 변경 */
    int updateBusinessDate(@Param("expectedDate") LocalDate expectedDate,
                           @Param("newDate") LocalDate newDate,
                           @Param("updatedBy") String updatedBy);
}