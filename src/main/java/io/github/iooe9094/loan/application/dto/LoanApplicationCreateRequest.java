package io.github.iooe9094.loan.application.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class LoanApplicationCreateRequest {

    @NotNull(message = "고객번호는 필수입니다.")
    private Long customerId;

    @NotNull(message = "상품ID는 필수입니다.")
    private Long productId;

    @NotNull(message = "신청금액은 필수입니다.")
    @Positive(message = "신청금액은 0보다 커야 합니다.")
    @Digits(integer = 15, fraction = 0, message = "금액은 원 단위 정수로 입력해 주세요.")
    private BigDecimal requestedAmount;

    @NotNull(message = "대출기간은 필수입니다.")
    @Min(value = 1, message = "대출기간은 1개월 이상입니다.")
    @Max(value = 480, message = "대출기간은 480개월 이하입니다.")
    private Integer termMonths;

    @NotNull(message = "연소득은 필수입니다.")
    @PositiveOrZero(message = "연소득은 0 이상이어야 합니다.")
    @Digits(integer = 15, fraction = 0, message = "금액은 원 단위 정수로 입력해 주세요.")
    private BigDecimal annualIncome;

    @NotBlank(message = "자금용도는 필수입니다.")
    @Size(max = 200, message = "자금용도는 200자 이하입니다.")
    private String loanPurpose;
}