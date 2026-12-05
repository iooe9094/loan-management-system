package io.github.iooe9094.loan.batch.scheduler;

import io.github.iooe9094.loan.batch.dto.BatchRunResponse;
import io.github.iooe9094.loan.batch.service.OverdueBatchService;
import io.github.iooe9094.loan.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 연체 판정 배치 자동 실행
 * batch.overdue.enabled=true 일 때만 빈으로 등록된다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "batch.overdue.enabled", havingValue = "true")
public class OverdueBatchScheduler {

    private static final String EXECUTED_BY = "SCHEDULER";

    private final OverdueBatchService overdueBatchService;

    @Scheduled(cron = "${batch.overdue.cron}", zone = "Asia/Seoul")
    public void runOverdueBatch() {
        try {
            BatchRunResponse result = overdueBatchService.run(EXECUTED_BY);
            log.info("[스케줄러] 연체 판정 완료 (기준일: {}) {}", result.baseDate(), result.message());

        } catch (BusinessException e) {
            log.warn("[스케줄러] 연체 판정 건너뜀: {}", e.getMessage());   // 이미 실행 중 등

        } catch (Exception e) {
            log.error("[스케줄러] 연체 판정 실패", e);                     // 실패 이력은 이미 기록됨
        }
    }
}