package io.github.iooe9094.loan.product.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum RepaymentMethod {

    EQUAL_PAYMENT("원리금균등"),
    EQUAL_PRINCIPAL("원금균등"),
    BULLET("만기일시");

    private final String description;
}