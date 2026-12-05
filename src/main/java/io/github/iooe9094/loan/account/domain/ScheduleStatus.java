package io.github.iooe9094.loan.account.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ScheduleStatus {

    SCHEDULED("예정"),
    PAID("납입"),
    OVERDUE("연체");

    private final String description;
}