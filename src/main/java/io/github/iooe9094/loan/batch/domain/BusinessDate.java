package io.github.iooe9094.loan.batch.domain;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** 영업일 (business_date 테이블, 항상 1행) */
@Getter
@Setter
public class BusinessDate {

    private LocalDate businessDate;
    private LocalDateTime updatedAt;
    private String updatedBy;
}