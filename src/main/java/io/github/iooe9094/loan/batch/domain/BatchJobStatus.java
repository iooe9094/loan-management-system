package io.github.iooe9094.loan.batch.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum BatchJobStatus {

    RUNNING("실행중"),
    SUCCESS("성공"),
    FAILED("실패");

    private final String displayName;
}