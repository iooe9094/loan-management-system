package io.github.iooe9094.loan.batch.domain;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** 배치 실행 이력 (batch_job_history) */
@Getter
@Setter
public class BatchJobHistory {

    private Long historyId;
    private String jobName;
    private LocalDate baseDate;          // 처리 기준 영업일
    private BatchJobStatus status;
    private Integer processedCount;
    private String message;
    private LocalDateTime startedAt;
    private LocalDateTime endedAt;
    private String executedBy;           // SCHEDULER 또는 사용자

    public static BatchJobHistory start(String jobName, LocalDate baseDate, String executedBy) {
        BatchJobHistory history = new BatchJobHistory();
        history.jobName = jobName;
        history.baseDate = baseDate;
        history.status = BatchJobStatus.RUNNING;
        history.executedBy = executedBy;
        return history;
    }
}