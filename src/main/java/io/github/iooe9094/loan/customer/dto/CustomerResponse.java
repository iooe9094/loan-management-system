package io.github.iooe9094.loan.customer.dto;

import io.github.iooe9094.loan.common.privacy.MaskingUtils;
import io.github.iooe9094.loan.customer.domain.Customer;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record CustomerResponse(
        Long customerId,
        String customerName,
        String residentNo,              // 마스킹: 900515-1****** / 원문: 900515-1234567 / 미등록: null
        LocalDate birthDate,
        String phone,
        String email,
        String status,
        boolean masked,                 // true: 개인정보가 마스킹된 응답
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    /** 기본 응답: 이름·실명번호·연락처·이메일 마스킹 */
    public static CustomerResponse masked(Customer customer) {
        return new CustomerResponse(
                customer.getCustomerId(),
                MaskingUtils.maskName(customer.getCustomerName()),
                customer.getResidentNoMasked(),
                customer.getBirthDate(),
                MaskingUtils.maskPhone(customer.getPhone()),
                MaskingUtils.maskEmail(customer.getEmail()),
                customer.getStatus(),
                true,
                customer.getCreatedAt(),
                customer.getUpdatedAt()
        );
    }

    /**
     * 원문 응답. 원문 조회 API(조회 이력 기록)에서만 사용할 것.
     * @param residentNo 서비스에서 복호화한 실명번호 (미등록이면 null)
     */
    public static CustomerResponse unmasked(Customer customer, String residentNo) {
        return new CustomerResponse(
                customer.getCustomerId(),
                customer.getCustomerName(),
                residentNo,
                customer.getBirthDate(),
                customer.getPhone(),
                customer.getEmail(),
                customer.getStatus(),
                false,
                customer.getCreatedAt(),
                customer.getUpdatedAt()
        );
    }
}