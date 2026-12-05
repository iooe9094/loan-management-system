package io.github.iooe9094.loan.batch.dto;

import io.github.iooe9094.loan.batch.domain.BatchJobStatus;

import java.time.LocalDate;

public record BatchRunResponse(
        Long historyId,
        String jobName,
        LocalDate baseDate,
        BatchJobStatus status,
        String statusName,
        int overdueSchedules,
        int overdueAccounts,
        String message
) {
    public static BatchRunResponse success(Long historyId, String jobName,
                                           LocalDate baseDate, OverdueBatchResult result) {
        return new BatchRunResponse(
                historyId, jobName, baseDate,
                BatchJobStatus.SUCCESS, BatchJobStatus.SUCCESS.getDisplayName(),
                result.overdueSchedules(), result.overdueAccounts(), result.message());
    }
}