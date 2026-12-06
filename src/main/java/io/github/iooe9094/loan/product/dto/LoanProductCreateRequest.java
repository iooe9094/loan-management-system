package io.github.iooe9094.loan.product.dto;

import io.github.iooe9094.loan.product.domain.RepaymentMethod;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class LoanProductCreateRequest {

    @NotBlank(message = "상품코드는 필수입니다.")
    @Pattern(regexp = "^[A-Z]+-\\d{3}$", message = "상품코드 형식이 올바르지 않습니다. (예: CREDIT-001)")
    private String productCode;

    @NotBlank(message = "상품명은 필수입니다.")
    @Size(max = 100, message = "상품명은 100자 이하입니다.")
    private String productName;

    @NotNull(message = "금리는 필수입니다.")
    @DecimalMin(value = "0.001", message = "금리는 0보다 커야 합니다.")
    @DecimalMax(value = "20.000", message = "금리는 법정 최고금리(연 20%)를 초과할 수 없습니다.")
    @Digits(integer = 2, fraction = 3, message = "금리는 소수점 셋째 자리까지 입력할 수 있습니다.")
    private BigDecimal interestRate;

    @NotNull(message = "최소 대출금액은 필수입니다.")
    @Positive(message = "최소 대출금액은 0보다 커야 합니다.")
    @Digits(integer = 15, fraction = 0, message = "금액은 원 단위 정수로 입력해 주세요.")
    private BigDecimal minAmount;

    @NotNull(message = "최대 대출금액은 필수입니다.")
    @Positive(message = "최대 대출금액은 0보다 커야 합니다.")
    @Digits(integer = 15, fraction = 0, message = "금액은 원 단위 정수로 입력해 주세요.")
    private BigDecimal maxAmount;

    @NotNull(message = "최소 대출기간은 필수입니다.")
    @Min(value = 1, message = "최소 대출기간은 1개월 이상입니다.")
    @Max(value = 480, message = "대출기간은 480개월 이하입니다.")
    private Integer minTermMonths;

    @NotNull(message = "최대 대출기간은 필수입니다.")
    @Min(value = 1, message = "최대 대출기간은 1개월 이상입니다.")
    @Max(value = 480, message = "대출기간은 480개월 이하입니다.")
    private Integer maxTermMonths;

    @NotNull(message = "상환방식은 필수입니다.")
    private RepaymentMethod repaymentMethod;

    // ===== 필드 간 검증 =====
    // @Schema(hidden = true): 검증용 메서드라 입력 필드처럼 API 문서에 나오지 않게 숨김 (검증은 그대로 동작)

    @Schema(hidden = true)
    @AssertTrue(message = "최소 대출금액은 최대 대출금액보다 클 수 없습니다.")
    public boolean isAmountRangeValid() {
        if (minAmount == null || maxAmount == null) return true;
        return minAmount.compareTo(maxAmount) <= 0;
    }

    @Schema(hidden = true)
    @AssertTrue(message = "최소 대출기간은 최대 대출기간보다 클 수 없습니다.")
    public boolean isTermRangeValid() {
        if (minTermMonths == null || maxTermMonths == null) return true;
        return minTermMonths <= maxTermMonths;
    }
}