package io.github.iooe9094.loan.privacy.domain;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/** 개인정보 접속기록 (추가만 허용) */
@Getter
@Setter
public class PrivacyAccessLog {

    private Long logId;
    private String accessedBy;
    private LocalDateTime accessedAt;
    private String clientIp;
    private PrivacyAccessType accessType;
    private PrivacyTargetType targetType;
    private Long targetId;
    private String reason;

    public static PrivacyAccessLog of(String accessedBy, String clientIp,
                                      PrivacyAccessType accessType,
                                      PrivacyTargetType targetType, Long targetId,
                                      String reason) {
        PrivacyAccessLog log = new PrivacyAccessLog();
        log.accessedBy = accessedBy;
        log.clientIp = clientIp;
        log.accessType = accessType;
        log.targetType = targetType;
        log.targetId = targetId;
        log.reason = reason;
        return log;
    }
}