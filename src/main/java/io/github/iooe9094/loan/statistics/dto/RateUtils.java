package io.github.iooe9094.loan.statistics.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** 통계 비율 계산 공통 */
public final class RateUtils {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private RateUtils() {
    }

    /** part / whole × 100 (%), 소수 둘째 자리 반올림. 분모가 0 또는 null이면 0 */
    public static BigDecimal percent(BigDecimal part, BigDecimal whole) {
        if (part == null || whole == null || whole.signum() == 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        return part.multiply(HUNDRED).divide(whole, 2, RoundingMode.HALF_UP);
    }
}