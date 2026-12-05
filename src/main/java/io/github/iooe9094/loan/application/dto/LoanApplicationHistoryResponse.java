package io.github.iooe9094.loan.application.dto;

import io.github.iooe9094.loan.application.domain.ApplicationStatus;
import io.github.iooe9094.loan.application.domain.LoanApplicationHistory;

import java.time.LocalDateTime;

public record LoanApplicationHistoryResponse(
        Long historyId,
        ApplicationStatus fromStatus,
        String fromStatusName,
        ApplicationStatus toStatus,
        String toStatusName,
        String reason,
        LocalDateTime changedAt,
        String changedBy
) {
    public static LoanApplicationHistoryResponse from(LoanApplicationHistory history) {
        ApplicationStatus from = history.getFromStatus();
        return new LoanApplicationHistoryResponse(
                history.getHistoryId(),
                from,
                from == null ? null : from.getDescription(),   // 최초 접수는 이전 상태 없음
                history.getToStatus(),
                history.getToStatus().getDescription(),
                history.getReason(),
                history.getChangedAt(),
                history.getChangedBy()
        );
    }
}