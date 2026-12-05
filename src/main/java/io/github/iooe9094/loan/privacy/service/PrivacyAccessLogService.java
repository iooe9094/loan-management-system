package io.github.iooe9094.loan.privacy.service;

import io.github.iooe9094.loan.common.security.CurrentUser;
import io.github.iooe9094.loan.privacy.domain.PrivacyAccessLog;
import io.github.iooe9094.loan.privacy.domain.PrivacyAccessType;
import io.github.iooe9094.loan.privacy.domain.PrivacyTargetType;
import io.github.iooe9094.loan.privacy.dto.PrivacyAccessLogResponse;
import io.github.iooe9094.loan.privacy.mapper.PrivacyAccessLogMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PrivacyAccessLogService {

    private static final int MAX_LIMIT = 100;

    private final PrivacyAccessLogMapper privacyAccessLogMapper;

    /**
     * 접속기록 저장. 호출한 쪽의 트랜잭션에 합류한다.
     * → 기록이 실패하면 원문 조회도 함께 실패 (기록 없는 열람 불가)
     */
    @Transactional
    public void record(PrivacyAccessType accessType, PrivacyTargetType targetType, Long targetId,
                       String reason, String clientIp) {
        PrivacyAccessLog accessLog = PrivacyAccessLog.of(
                CurrentUser.loginId(), clientIp, accessType, targetType, targetId, reason.strip());

        privacyAccessLogMapper.insertLog(accessLog);

        log.info("[개인정보 접속] {} {} {}#{} (기록ID: {})",
                accessLog.getAccessedBy(), accessType, targetType, targetId, accessLog.getLogId());
    }

    @Transactional(readOnly = true)
    public List<PrivacyAccessLogResponse> getLogs(Long customerId, String accessedBy, int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), MAX_LIMIT);

        return privacyAccessLogMapper.selectLogs(customerId, accessedBy, safeLimit).stream()
                .map(PrivacyAccessLogResponse::from)
                .toList();
    }
}