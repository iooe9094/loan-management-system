package io.github.iooe9094.loan.account.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AccountStatus {

    ACTIVE("정상"),
    OVERDUE("연체"),
    PAID_OFF("완제");

    private final String description;
}