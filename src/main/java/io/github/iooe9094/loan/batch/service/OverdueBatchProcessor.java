package io.github.iooe9094.loan.batch.service;

import io.github.iooe9094.loan.batch.dto.OverdueBatchResult;
import io.github.iooe9094.loan.batch.mapper.OverdueBatchMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * 연체 판정 본 작업. 회차·계좌 UPDATE를 하나의 트랜잭션으로 처리한다.
 * OverdueBatchService와 분리한 이유: 같은 클래스 안에서 호출하면 @Transactional이 적용되지 않음(self-invocation)
 */
@Service
@RequiredArgsConstructor
public class OverdueBatchProcessor {

    private final OverdueBatchMapper overdueBatchMapper;

    @Transactional
    public OverdueBatchResult process(LocalDate baseDate, String executedBy) {
        int schedules = overdueBatchMapper.markOverdueSchedules(baseDate, executedBy);
        int accounts = overdueBatchMapper.markOverdueAccounts(executedBy);
        return new OverdueBatchResult(schedules, accounts);
    }
}