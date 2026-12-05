package io.github.iooe9094.loan.repayment.dto;

import io.github.iooe9094.loan.account.domain.AccountStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 상환 처리 결과: 이번 거래 + 처리 후 계좌 상태 + 다음 납입 안내
 */
public record RepaymentResultResponse(
        RepaymentTransactionResponse transaction,
        String accountNo,
        BigDecimal outstandingBalance,      // 처리 후 대출잔액
        AccountStatus accountStatus,
        String accountStatusName,
        int remainingInstallments,          // 남은 회차 수
        LocalDate nextDueDate,              // 다음 납입일 (완제면 null)
        BigDecimal nextPaymentAmount        // 다음 납입액 (완제면 null)
) {
}