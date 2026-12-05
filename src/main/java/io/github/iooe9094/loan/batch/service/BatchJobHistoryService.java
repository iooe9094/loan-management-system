package io.github.iooe9094.loan.batch.service;

import io.github.iooe9094.loan.batch.domain.BatchJobHistory;
import io.github.iooe9094.loan.batch.domain.BatchJobStatus;
import io.github.iooe9094.loan.batch.dto.BatchJobHistoryResponse;
import io.github.iooe9094.loan.batch.mapper.BatchJobHistoryMapper;
import io.github.iooe9094.loan.common.exception.BusinessException;
import io.github.iooe9094.loan.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * 배치 실행 이력 기록
 * 기록 메서드는 모두 REQUIRES_NEW → 배치 본 작업이 롤백돼도 이력은 따로 커밋되어 남는다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BatchJobHistoryService {

    private static final int MAX_MESSAGE_LENGTH = 1000;   // message 컬럼 크기
    private static final int MAX_LIMIT = 100;

    private final BatchJobHistoryMapper batchJobHistoryMapper;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Long start(String jobName, LocalDate baseDate, String executedBy) {
        if (batchJobHistoryMapper.countRunning(jobName) > 0) {
            throw new BusinessException(ErrorCode.BATCH_ALREADY_RUNNING,
                    String.format("%s 배치가 이미 실행 중입니다.", jobName));
        }

        BatchJobHistory history = BatchJobHistory.start(jobName, baseDate, executedBy);
        batchJobHistoryMapper.insertHistory(history);

        log.info("[배치 시작] {} (기준일: {}, 이력ID: {}, 실행자: {})",
                jobName, baseDate, history.getHistoryId(), executedBy);
        return history.getHistoryId();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void success(Long historyId, int processedCount, String message) {
        finish(historyId, BatchJobStatus.SUCCESS, processedCount, message);
        log.info("[배치 성공] 이력ID: {}, 처리: {}건, {}", historyId, processedCount, message);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void fail(Long historyId, String message) {
        finish(historyId, BatchJobStatus.FAILED, 0, message);
        log.error("[배치 실패] 이력ID: {}, {}", historyId, message);
    }

    /** 최근 이력 조회 (jobName이 없으면 전체) */
    @Transactional(readOnly = true)
    public List<BatchJobHistoryResponse> getRecentHistories(String jobName, int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), MAX_LIMIT);

        return batchJobHistoryMapper.selectRecentHistories(jobName, safeLimit).stream()
                .map(BatchJobHistoryResponse::from)
                .toList();
    }

    private void finish(Long historyId, BatchJobStatus status, int processedCount, String message) {
        int updated = batchJobHistoryMapper.finishHistory(
                historyId, status, processedCount, truncate(message));

        if (updated != 1) {
            log.warn("배치 이력 종료 처리 실패 (이력ID: {}, 이미 종료되었거나 없음)", historyId);
        }
    }

    private String truncate(String message) {
        if (message == null || message.length() <= MAX_MESSAGE_LENGTH) {
            return message;
        }
        return message.substring(0, MAX_MESSAGE_LENGTH);
    }
}