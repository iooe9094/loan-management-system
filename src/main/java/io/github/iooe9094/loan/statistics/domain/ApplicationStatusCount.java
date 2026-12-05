package io.github.iooe9094.loan.statistics.domain;

import io.github.iooe9094.loan.application.domain.ApplicationStatus;
import lombok.Getter;
import lombok.Setter;

/** 신청 상태별 건수 (GROUP BY 결과 1행) */
@Getter
@Setter
public class ApplicationStatusCount {

    private ApplicationStatus status;
    private long applicationCount;
}