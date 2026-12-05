package io.github.iooe9094.loan.statistics.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class RateUtilsTest {

    @Test
    @DisplayName("비율: 18,456,190 / 36,912,380 = 50.00%")
    void percent() {
        assertThat(RateUtils.percent(new BigDecimal("18456190"), new BigDecimal("36912380")))
                .isEqualTo(new BigDecimal("50.00"));
    }

    @Test
    @DisplayName("소수 셋째 자리에서 반올림: 1/3 = 33.33%, 2/3 = 66.67%")
    void percent_rounding() {
        assertThat(RateUtils.percent(BigDecimal.ONE, new BigDecimal("3")))
                .isEqualTo(new BigDecimal("33.33"));
        assertThat(RateUtils.percent(new BigDecimal("2"), new BigDecimal("3")))
                .isEqualTo(new BigDecimal("66.67"));
    }

    @Test
    @DisplayName("분모가 0이면(대출이 하나도 없으면) 오류 없이 0.00")
    void percent_zeroDenominator() {
        assertThat(RateUtils.percent(BigDecimal.ZERO, BigDecimal.ZERO))
                .isEqualTo(new BigDecimal("0.00"));
    }

    @Test
    @DisplayName("값이 null이면 0.00")
    void percent_null() {
        assertThat(RateUtils.percent(null, new BigDecimal("100")))
                .isEqualTo(new BigDecimal("0.00"));
        assertThat(RateUtils.percent(BigDecimal.ONE, null))
                .isEqualTo(new BigDecimal("0.00"));
    }
}