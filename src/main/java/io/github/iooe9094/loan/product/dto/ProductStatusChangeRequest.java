package io.github.iooe9094.loan.product.dto;

import io.github.iooe9094.loan.product.domain.ProductStatus;
import jakarta.validation.constraints.NotNull;

public record ProductStatusChangeRequest(

        @NotNull(message = "변경할 판매 상태는 필수입니다.")
        ProductStatus status
) {
}