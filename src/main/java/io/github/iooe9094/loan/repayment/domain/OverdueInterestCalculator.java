package io.github.iooe9094.loan.repayment.domain;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * 연체이자 계산기
 *
 * <ul>
 *   <li>연체이자율 = 약정금리 + 3%p (상한: 법정 최고금리 연 20%)</li>
 *   <li>연체일수 = 상환예정일 다음 날부터 납입일까지</li>
 *   <li>연체이자 = 연체 회차 납입액 × 연체이자율 × 연체일수 ÷ 365, 원 미만 절사</li>
 * </ul>
 */
public final class OverdueInterestCalculator {

    public static final BigDecimal ADDITIONAL_RATE = new BigDecimal("3");    // 연체가산금리 (%p)
    public static final BigDecimal MAX_RATE = new BigDecimal("20");          // 상한 (%)

    private static final MathContext MC = new MathContext(20, RoundingMode.HALF_EVEN);
    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final BigDecimal DAYS_IN_YEAR = new BigDecimal("365");

    private OverdueInterestCalculator() {
    }

    /** 연체이자율(%) = 약정금리 + 3%p, 최대 20% */
    public static BigDecimal overdueRate(BigDecimal contractRate) {
        return contractRate.add(ADDITIONAL_RATE).min(MAX_RATE);
    }

    /** 연체일수: 기한 내 납입이면 0 */
    public static long overdueDays(LocalDate dueDate, LocalDate paymentDate) {
        return Math.max(ChronoUnit.DAYS.between(dueDate, paymentDate), 0);
    }

    /**
     * @param overdueAmount 연체된 회차 납입액(원)
     * @param contractRate  약정금리(%)
     * @param dueDate       상환예정일
     * @param paymentDate   실제 납입일(영업일)
     */
    public static BigDecimal calculate(BigDecimal overdueAmount,
                                       BigDecimal contractRate,
                                       LocalDate dueDate,
                                       LocalDate paymentDate) {
        long days = overdueDays(dueDate, paymentDate);
        if (days == 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal yearlyRate = overdueRate(contractRate).divide(HUNDRED, MC);   // 8.5 → 0.085

        return overdueAmount
                .multiply(yearlyRate, MC)
                .multiply(BigDecimal.valueOf(days), MC)
                .divide(DAYS_IN_YEAR, MC)
                .setScale(0, RoundingMode.DOWN);
    }
}