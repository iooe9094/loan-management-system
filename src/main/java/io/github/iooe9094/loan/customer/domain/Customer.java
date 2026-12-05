package io.github.iooe9094.loan.customer.domain;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class Customer {
    private Long customerId;
    private String customerName;
    private LocalDate birthDate;
    private String phone;
    private String email;
    private String status;

    // ===== Step 18: 실명번호 (원문 필드 없음) =====
    private String residentNoEnc;       // 암호문
    private String residentNoHash;      // 검색 해시
    private String residentNoMasked;    // 900515-1******

    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
}