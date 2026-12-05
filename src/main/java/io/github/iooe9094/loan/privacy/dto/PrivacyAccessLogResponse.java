package io.github.iooe9094.loan.privacy.dto;

import io.github.iooe9094.loan.privacy.domain.PrivacyAccessLog;
import io.github.iooe9094.loan.privacy.domain.PrivacyAccessType;
import io.github.iooe9094.loan.privacy.domain.PrivacyTargetType;

import java.time.LocalDateTime;

public record PrivacyAccessLogResponse(
        Long logId,
        String accessedBy,
        LocalDateTime accessedAt,
        String clientIp,
        PrivacyAccessType accessType,
        String accessTypeName,
        PrivacyTargetType targetType,
        Long targetId,
        String reason
) {
    public static PrivacyAccessLogResponse from(PrivacyAccessLog log) {
        return new PrivacyAccessLogResponse(
                log.getLogId(),
                log.getAccessedBy(),
                log.getAccessedAt(),
                log.getClientIp(),
                log.getAccessType(),
                log.getAccessType().getDescription(),
                log.getTargetType(),
                log.getTargetId(),
                log.getReason());
    }
}