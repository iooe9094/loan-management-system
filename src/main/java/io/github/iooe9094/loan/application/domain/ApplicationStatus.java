package io.github.iooe9094.loan.application.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ApplicationStatus {

    RECEIVED("접수"),
    REVIEWING("심사중"),
    APPROVED("승인"),
    REJECTED("거절"),
    CANCELLED("취소");

    private final String description;
}