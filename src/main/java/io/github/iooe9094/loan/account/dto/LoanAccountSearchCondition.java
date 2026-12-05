package io.github.iooe9094.loan.account.dto;

import io.github.iooe9094.loan.account.domain.AccountStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoanAccountSearchCondition {

    private Long customerId;
    private AccountStatus status;

    @Min(value = 1, message = "페이지는 1 이상입니다.")
    private int page = 1;

    @Min(value = 1, message = "페이지 크기는 1 이상입니다.")
    @Max(value = 100, message = "페이지 크기는 100 이하입니다.")
    private int size = 10;

    public int getOffset() {
        return (page - 1) * size;
    }
}