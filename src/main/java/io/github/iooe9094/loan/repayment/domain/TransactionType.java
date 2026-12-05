package io.github.iooe9094.loan.repayment.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TransactionType {

    REPAYMENT("정상상환");

    private final String description;
}