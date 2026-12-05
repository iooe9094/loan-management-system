package io.github.iooe9094.loan.auth.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum StaffStatus {

    ACTIVE("사용"),
    INACTIVE("사용중지");

    private final String description;
}