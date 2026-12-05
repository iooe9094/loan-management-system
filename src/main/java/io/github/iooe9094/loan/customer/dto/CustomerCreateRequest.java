package io.github.iooe9094.loan.customer.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CustomerCreateRequest {

    @NotBlank(message = "고객명은 필수입니다.")
    @Size(max = 50, message = "고객명은 50자 이하입니다.")
    private String customerName;

    /** 생년월일은 실명번호에서 추출하므로 따로 받지 않음 */
    @NotBlank(message = "주민등록번호는 필수입니다.")
    @Pattern(regexp = "^\\d{6}-?\\d{7}$", message = "주민등록번호 형식이 올바르지 않습니다.")
    private String residentNo;

    @NotBlank(message = "휴대폰번호는 필수입니다.")
    @Pattern(regexp = "^01[0-9]-?\\d{3,4}-?\\d{4}$", message = "휴대폰번호 형식이 올바르지 않습니다.")
    private String phone;

    @Email(message = "이메일 형식이 올바르지 않습니다.")
    @Size(max = 100)
    private String email;
}