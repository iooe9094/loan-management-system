package io.github.iooe9094.loan.application.dto;

import io.github.iooe9094.loan.application.domain.ApplicationStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoanApplicationSearchCondition {

    private Long customerId;              // 특정 고객의 신청만
    private ApplicationStatus status;     // 특정 상태만 (예: 심사 대기 목록)

    @Min(value = 1, message = "페이지는 1 이상입니다.")
    private int page = 1;

    @Min(value = 1, message = "페이지 크기는 1 이상입니다.")
    @Max(value = 100, message = "페이지 크기는 100 이하입니다.")
    private int size = 10;

    public int getOffset() {
        return (page - 1) * size;
    }
}