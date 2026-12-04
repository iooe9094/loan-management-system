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
    private LocalDateTime createdAt;
    private String createdBy;
    private LocalDateTime updatedAt;
    private String updatedBy;
}