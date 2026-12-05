package io.github.iooe9094.loan.application.domain;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class LoanApplicationHistory {
    private Long historyId;
    private Long applicationId;
    private ApplicationStatus fromStatus;   // 최초 접수는 null
    private ApplicationStatus toStatus;
    private String reason;
    private LocalDateTime changedAt;
    private String changedBy;

    /** 이력 객체 생성 (저장용) */
    public static LoanApplicationHistory of(Long applicationId,
                                            ApplicationStatus fromStatus,
                                            ApplicationStatus toStatus,
                                            String reason,
                                            String changedBy) {
        LoanApplicationHistory history = new LoanApplicationHistory();
        history.setApplicationId(applicationId);
        history.setFromStatus(fromStatus);
        history.setToStatus(toStatus);
        history.setReason(reason);
        history.setChangedBy(changedBy);
        return history;
    }
}