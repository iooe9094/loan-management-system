package io.github.iooe9094.loan.batch.mapper;

import io.github.iooe9094.loan.batch.domain.BatchJobHistory;
import io.github.iooe9094.loan.batch.domain.BatchJobStatus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface BatchJobHistoryMapper {

    int insertHistory(BatchJobHistory history);

    /** RUNNING 상태인 이력만 종료 처리 */
    int finishHistory(@Param("historyId") Long historyId,
                      @Param("status") BatchJobStatus status,
                      @Param("processedCount") int processedCount,
                      @Param("message") String message);

    int countRunning(@Param("jobName") String jobName);

    /** 최근 이력 (15-5에서 조회 API에 사용) */
    List<BatchJobHistory> selectRecentHistories(@Param("jobName") String jobName,
                                                @Param("limit") int limit);
}