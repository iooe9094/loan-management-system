package io.github.iooe9094.loan.application.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ApplicationStatus {

    RECEIVED("접수"),
    REVIEWING("심사중"),
    APPROVED("승인"),
    REJECTED("거절"),
    CANCELLED("취소"),
    EXECUTED("실행완료");

    private final String description;

    /**
     * 현재 상태에서 다음 상태로 변경할 수 있는지 판단한다.
     * 상태 전이 규칙은 이 메서드 한 곳에서만 관리한다.
     */
    public boolean canTransitionTo(ApplicationStatus next) {
        return switch (this) {
            case RECEIVED  -> next == REVIEWING || next == CANCELLED;
            case REVIEWING -> next == APPROVED || next == REJECTED || next == CANCELLED;
            case APPROVED  -> next == EXECUTED;                   // 승인 → 실행 (Step 13)
            case REJECTED, CANCELLED, EXECUTED -> false;          // 종결 상태
        };
    }

    /** 더 이상 상태를 바꿀 수 없는 종결 상태인지 */
    public boolean isFinal() {
        return switch (this) {
            case REJECTED, CANCELLED, EXECUTED -> true;
            case RECEIVED, REVIEWING, APPROVED -> false;
        };
    }
}