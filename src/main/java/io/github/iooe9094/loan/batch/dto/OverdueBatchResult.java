package io.github.iooe9094.loan.batch.dto;

/** 연체 판정 처리 결과 */
public record OverdueBatchResult(
        int overdueSchedules,
        int overdueAccounts
) {
    public String message() {
        return String.format("연체 전환 회차 %d건, 연체 전환 계좌 %d건", overdueSchedules, overdueAccounts);
    }
}