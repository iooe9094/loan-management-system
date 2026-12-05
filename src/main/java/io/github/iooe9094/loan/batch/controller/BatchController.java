package io.github.iooe9094.loan.batch.controller;

import io.github.iooe9094.loan.batch.dto.BatchJobHistoryResponse;
import io.github.iooe9094.loan.batch.dto.BatchRunResponse;
import io.github.iooe9094.loan.batch.service.BatchJobHistoryService;
import io.github.iooe9094.loan.batch.service.OverdueBatchService;
import io.github.iooe9094.loan.common.security.CurrentUser;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** 배치 수동 실행·이력 조회 (Step 17에서 관리자 권한으로 제한 예정) */
@Tag(name = "07. 배치", description = "연체 판정 배치 수동 실행·이력")
@RestController
@RequestMapping("/api/batch")
@RequiredArgsConstructor
public class BatchController {   // Step 17에서 로그인 사용자로 교체

    private final OverdueBatchService overdueBatchService;
    private final BatchJobHistoryService batchJobHistoryService;

    @PostMapping("/overdue")
    public BatchRunResponse runOverdueBatch() {
        return overdueBatchService.run(CurrentUser.loginId());
    }

    @GetMapping("/histories")
    public List<BatchJobHistoryResponse> getHistories(
            @RequestParam(required = false) String jobName,
            @RequestParam(defaultValue = "20") int limit) {
        return batchJobHistoryService.getRecentHistories(jobName, limit);
    }
}