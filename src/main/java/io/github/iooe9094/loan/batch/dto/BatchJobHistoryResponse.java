package io.github.iooe9094.loan.batch.dto;

import io.github.iooe9094.loan.batch.domain.BatchJobHistory;
import io.github.iooe9094.loan.batch.domain.BatchJobStatus;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record BatchJobHistoryResponse(
        Long historyId,
        String jobName,
        LocalDate baseDate,
        BatchJobStatus status,
        String statusName,
        Integer processedCount,
        String message,
        LocalDateTime startedAt,
        LocalDateTime endedAt,
        Long elapsedMillis,        // 소요 시간(ms), 실행 중이면 null
        String executedBy
) {
    public static BatchJobHistoryResponse from(BatchJobHistory h) {
        Long elapsed = (h.getStartedAt() != null && h.getEndedAt() != null)
                ? Duration.between(h.getStartedAt(), h.getEndedAt()).toMillis()
                : null;

        return new BatchJobHistoryResponse(
                h.getHistoryId(), h.getJobName(), h.getBaseDate(),
                h.getStatus(), h.getStatus().getDisplayName(),
                h.getProcessedCount(), h.getMessage(),
                h.getStartedAt(), h.getEndedAt(), elapsed,
                h.getExecutedBy());
    }
}