package io.github.iooe9094.loan.repayment.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class OverdueInterestCalculatorTest {

    @Test
    @DisplayName("연체이자율 = 약정금리 + 3%p")
    void overdueRate() {
        assertThat(OverdueInterestCalculator.overdueRate(new BigDecimal("5.5")))
                .isEqualByComparingTo("8.5");
    }

    @Test
    @DisplayName("연체이자율 상한: 약정 18% → 21%가 아니라 20%")
    void overdueRate_cap() {
        assertThat(OverdueInterestCalculator.overdueRate(new BigDecimal("18")))
                .isEqualByComparingTo("20");
    }

    @Test
    @DisplayName("15일 연체: 603,918 × 8.5% × 15 ÷ 365 = 2,109.57 → 2,109원")
    void calculate_15days() {
        BigDecimal interest = OverdueInterestCalculator.calculate(
                new BigDecimal("603918"), new BigDecimal("5.5"),
                LocalDate.of(2027, 3, 5), LocalDate.of(2027, 3, 20));

        assertThat(interest).isEqualByComparingTo("2109");
    }

    @Test
    @DisplayName("30일 연체: 10,000,000 × 11% × 30 ÷ 365 = 90,410.95 → 90,410원")
    void calculate_30days() {
        BigDecimal interest = OverdueInterestCalculator.calculate(
                new BigDecimal("10000000"), new BigDecimal("8"),
                LocalDate.of(2027, 1, 5), LocalDate.of(2027, 2, 4));

        assertThat(interest).isEqualByComparingTo("90410");
    }

    @Test
    @DisplayName("기한 내 납입(상환일 당일·이전)은 연체이자 0원")
    void notOverdue() {
        LocalDate due = LocalDate.of(2027, 3, 5);

        assertThat(OverdueInterestCalculator.calculate(
                new BigDecimal("603918"), new BigDecimal("5.5"), due, due))
                .isEqualByComparingTo("0");

        assertThat(OverdueInterestCalculator.calculate(
                new BigDecimal("603918"), new BigDecimal("5.5"), due, due.minusDays(3)))
                .isEqualByComparingTo("0");
    }

    @Test
    @DisplayName("연체일수: 3/5 상환일 → 3/20 납입 = 15일, 2월 말일을 넘어가는 경우도 정확히 계산")
    void overdueDays() {
        assertThat(OverdueInterestCalculator.overdueDays(
                LocalDate.of(2027, 3, 5), LocalDate.of(2027, 3, 20))).isEqualTo(15);

        // 2027년 2월은 28일까지 → 1/31 ~ 3/1 = 29일
        assertThat(OverdueInterestCalculator.overdueDays(
                LocalDate.of(2027, 1, 31), LocalDate.of(2027, 3, 1))).isEqualTo(29);
    }
}