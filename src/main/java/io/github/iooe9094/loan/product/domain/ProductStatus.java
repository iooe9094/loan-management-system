package io.github.iooe9094.loan.product.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ProductStatus {

    ACTIVE("판매중"),
    INACTIVE("판매중지");

    private final String description;
}