package io.github.iooe9094.loan.batch.service;

import io.github.iooe9094.loan.batch.dto.BatchRunResponse;
import io.github.iooe9094.loan.batch.dto.OverdueBatchResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

/**
 * 연체 판정 배치 실행 흐름 (이력 시작 → 본 작업 → 이력 종료)
 * 일부러 @Transactional을 붙이지 않는다: 이력과 본 작업이 각자 커밋·롤백되어야 하기 때문
 */
@Service
@RequiredArgsConstructor
public class OverdueBatchService {

    public static final String JOB_NAME = "OVERDUE_CHECK";

    private final BusinessDateService businessDateService;
    private final BatchJobHistoryService batchJobHistoryService;
    private final OverdueBatchProcessor overdueBatchProcessor;

    public BatchRunResponse run(String executedBy) {
        LocalDate baseDate = businessDateService.today();
        Long historyId = batchJobHistoryService.start(JOB_NAME, baseDate, executedBy);

        try {
            OverdueBatchResult result = overdueBatchProcessor.process(baseDate, executedBy);
            batchJobHistoryService.success(historyId, result.overdueSchedules(), result.message());
            return BatchRunResponse.success(historyId, JOB_NAME, baseDate, result);

        } catch (RuntimeException e) {
            batchJobHistoryService.fail(historyId, e.getClass().getSimpleName() + ": " + e.getMessage());
            throw e;   // 응답은 GlobalExceptionHandler가 처리
        }
    }
}