package io.github.iooe9094.loan.account.domain;

import io.github.iooe9094.loan.product.domain.RepaymentMethod;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RepaymentCalculatorTest {

    private static final LocalDate START = LocalDate.of(2026, 1, 15);

    // =========================================================
    // 원리금균등
    // =========================================================

    @Test
    @DisplayName("원리금균등: 1,200만원 / 연6% / 12개월 → 월 1,032,797원, 첫 달 이자 60,000원")
    void equalPayment() {
        List<ScheduleItem> items = RepaymentCalculator.calculate(
                won(12_000_000), new BigDecimal("6"), 12, RepaymentMethod.EQUAL_PAYMENT, START);

        assertThat(items).hasSize(12);

        ScheduleItem first = items.getFirst();
        assertThat(first.interest()).isEqualByComparingTo("60000");        // 1,200만 × 0.5%
        assertThat(first.totalPayment()).isEqualByComparingTo("1032797");  // 월 상환액
        assertThat(first.principal()).isEqualByComparingTo("972797");      // 상환액 − 이자

        // 1 ~ 11회차는 매달 같은 금액
        for (int i = 0; i < 11; i++) {
            assertThat(items.get(i).totalPayment()).isEqualByComparingTo("1032797");
        }
    }

    // =========================================================
    // 원금균등 + 끝전 처리
    // =========================================================

    @Test
    @DisplayName("원금균등 끝전 처리: 1,000만원 / 3개월 → 3,333,333 / 3,333,333 / 3,333,334")
    void equalPrincipal_remainder() {
        List<ScheduleItem> items = RepaymentCalculator.calculate(
                won(10_000_000), new BigDecimal("12"), 3, RepaymentMethod.EQUAL_PRINCIPAL, START);

        assertThat(items.get(0).principal()).isEqualByComparingTo("3333333");
        assertThat(items.get(1).principal()).isEqualByComparingTo("3333333");
        assertThat(items.get(2).principal()).isEqualByComparingTo("3333334");   // 남은 1원까지 마지막에
    }

    @Test
    @DisplayName("원금균등 이자: 잔액 기준으로 줄어들고, 원 미만은 절사")
    void equalPrincipal_interest() {
        // 연 12% → 월 1%
        List<ScheduleItem> items = RepaymentCalculator.calculate(
                won(10_000_000), new BigDecimal("12"), 3, RepaymentMethod.EQUAL_PRINCIPAL, START);

        assertThat(items.get(0).interest()).isEqualByComparingTo("100000");   // 10,000,000 × 1%
        assertThat(items.get(1).interest()).isEqualByComparingTo("66666");    // 6,666,667 × 1% = 66,666.67 → 절사
        assertThat(items.get(2).interest()).isEqualByComparingTo("33333");    // 3,333,334 × 1% = 33,333.34 → 절사
    }

    // =========================================================
    // 만기일시
    // =========================================================

    @Test
    @DisplayName("만기일시: 매월 이자만, 마지막 회차에 원금 전액")
    void bullet() {
        List<ScheduleItem> items = RepaymentCalculator.calculate(
                won(12_000_000), new BigDecimal("6"), 12, RepaymentMethod.BULLET, START);

        for (int i = 0; i < 11; i++) {
            assertThat(items.get(i).principal()).isEqualByComparingTo("0");
            assertThat(items.get(i).interest()).isEqualByComparingTo("60000");
        }

        ScheduleItem last = items.get(11);
        assertThat(last.principal()).isEqualByComparingTo("12000000");
        assertThat(last.totalPayment()).isEqualByComparingTo("12060000");
    }

    // =========================================================
    // 모든 상환방식 공통 규칙
    // =========================================================

    @ParameterizedTest(name = "[{0}] 원금 합계 = 대출금, 마지막 잔액 = 0, 회차 수 = 기간")
    @EnumSource(RepaymentMethod.class)
    void commonRules(RepaymentMethod method) {
        BigDecimal principal = won(33_333_333);   // 일부러 나누어떨어지지 않는 금액

        List<ScheduleItem> items = RepaymentCalculator.calculate(
                principal, new BigDecimal("7.25"), 37, method, START);

        BigDecimal principalSum = items.stream()
                .map(ScheduleItem::principal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertThat(items).hasSize(37);
        assertThat(principalSum).isEqualByComparingTo(principal);              // 1원도 차이 없음
        assertThat(items.get(36).remainingBalance()).isEqualByComparingTo("0"); // 완제
    }

    // =========================================================
    // 날짜 · 입력 검증
    // =========================================================

    @Test
    @DisplayName("월말 실행: 1/31 실행 → 2/28, 3/31, 4/30 상환")
    void endOfMonth() {
        List<ScheduleItem> items = RepaymentCalculator.calculate(
                won(3_000_000), new BigDecimal("5"), 3, RepaymentMethod.EQUAL_PRINCIPAL,
                LocalDate.of(2026, 1, 31));

        assertThat(items.get(0).dueDate()).isEqualTo(LocalDate.of(2026, 2, 28));
        assertThat(items.get(1).dueDate()).isEqualTo(LocalDate.of(2026, 3, 31));
        assertThat(items.get(2).dueDate()).isEqualTo(LocalDate.of(2026, 4, 30));
    }

    @Test
    @DisplayName("잘못된 입력: 원금 0원이면 예외")
    void invalidPrincipal() {
        assertThatThrownBy(() -> RepaymentCalculator.calculate(
                BigDecimal.ZERO, new BigDecimal("5"), 12, RepaymentMethod.EQUAL_PAYMENT, START))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("원금");
    }

    // ===== 헬퍼 =====
    private static BigDecimal won(long amount) {
        return BigDecimal.valueOf(amount);
    }
}