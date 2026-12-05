package io.github.iooe9094.loan.account.domain;

import io.github.iooe9094.loan.product.domain.RepaymentMethod;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 상환 스케줄 계산기
 *
 * <p>반올림 정책</p>
 * <ul>
 *   <li>계산 중간값: 유효숫자 20자리</li>
 *   <li>매월 이자: 원 미만 절사</li>
 *   <li>원리금균등 월 상환액: 원 미만 반올림</li>
 *   <li>원금균등 월 원금: 원 미만 절사</li>
 *   <li>마지막 회차 원금: 남은 원금 전액 (끝전 처리)</li>
 * </ul>
 * <p>이자는 월 금리(연 금리 ÷ 12) 기준으로 계산한다. (실제 일수 계산은 단순화)</p>
 */
public final class RepaymentCalculator {

    private static final MathContext MC = new MathContext(20, RoundingMode.HALF_EVEN);
    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final BigDecimal TWELVE = new BigDecimal("12");

    private RepaymentCalculator() {
        // 계산 전용 유틸리티 - 객체 생성 금지
    }

    /**
     * @param principal  대출 원금(원)
     * @param annualRate 연 금리(%)  예: 5.5
     * @param termMonths 대출 기간(개월)
     * @param method     상환방식
     * @param startDate  대출 실행일 (1회차 상환일 = 실행일 + 1개월)
     */
    public static List<ScheduleItem> calculate(BigDecimal principal,
                                               BigDecimal annualRate,
                                               int termMonths,
                                               RepaymentMethod method,
                                               LocalDate startDate) {
        if (principal == null || principal.signum() <= 0) {
            throw new IllegalArgumentException("대출 원금은 0보다 커야 합니다.");
        }
        if (annualRate == null || annualRate.signum() <= 0) {
            throw new IllegalArgumentException("금리는 0보다 커야 합니다.");
        }
        if (termMonths <= 0) {
            throw new IllegalArgumentException("대출 기간은 1개월 이상이어야 합니다.");
        }

        // 월 금리 = 연 금리 ÷ 100 ÷ 12   (5.5% → 0.004583...)
        BigDecimal monthlyRate = annualRate.divide(HUNDRED, MC).divide(TWELVE, MC);

        return switch (method) {
            case EQUAL_PAYMENT   -> equalPayment(principal, monthlyRate, termMonths, startDate);
            case EQUAL_PRINCIPAL -> equalPrincipal(principal, monthlyRate, termMonths, startDate);
            case BULLET          -> bullet(principal, monthlyRate, termMonths, startDate);
        };
    }

    // ===== 원리금균등: 매월 같은 금액 상환 =====
    private static List<ScheduleItem> equalPayment(BigDecimal principal, BigDecimal r, int n, LocalDate start) {
        // 월 상환액 = P × r × (1+r)^n / ((1+r)^n − 1)
        BigDecimal compound = BigDecimal.ONE.add(r).pow(n, MC);
        BigDecimal monthlyPayment = principal.multiply(r, MC)
                .multiply(compound, MC)
                .divide(compound.subtract(BigDecimal.ONE), MC)
                .setScale(0, RoundingMode.HALF_UP);

        List<ScheduleItem> items = new ArrayList<>();
        BigDecimal balance = principal;

        for (int i = 1; i <= n; i++) {
            BigDecimal interest = interestOf(balance, r);
            BigDecimal principalPart = (i == n)
                    ? balance                                    // 마지막 회차: 남은 원금 전액
                    : monthlyPayment.subtract(interest);
            balance = balance.subtract(principalPart);
            items.add(item(i, start, principalPart, interest, balance));
        }
        return items;
    }

    // ===== 원금균등: 매월 같은 원금 + 줄어드는 이자 =====
    private static List<ScheduleItem> equalPrincipal(BigDecimal principal, BigDecimal r, int n, LocalDate start) {
        BigDecimal monthlyPrincipal = principal.divide(BigDecimal.valueOf(n), 0, RoundingMode.DOWN);

        List<ScheduleItem> items = new ArrayList<>();
        BigDecimal balance = principal;

        for (int i = 1; i <= n; i++) {
            BigDecimal interest = interestOf(balance, r);
            BigDecimal principalPart = (i == n) ? balance : monthlyPrincipal;
            balance = balance.subtract(principalPart);
            items.add(item(i, start, principalPart, interest, balance));
        }
        return items;
    }

    // ===== 만기일시: 매월 이자만, 만기에 원금 전액 =====
    private static List<ScheduleItem> bullet(BigDecimal principal, BigDecimal r, int n, LocalDate start) {
        List<ScheduleItem> items = new ArrayList<>();
        BigDecimal balance = principal;

        for (int i = 1; i <= n; i++) {
            BigDecimal interest = interestOf(balance, r);
            BigDecimal principalPart = (i == n) ? balance : BigDecimal.ZERO;
            balance = balance.subtract(principalPart);
            items.add(item(i, start, principalPart, interest, balance));
        }
        return items;
    }

    // ===== 공통 =====

    /** 이자 = 남은 원금 × 월 금리, 원 미만 절사 */
    private static BigDecimal interestOf(BigDecimal balance, BigDecimal monthlyRate) {
        return balance.multiply(monthlyRate, MC).setScale(0, RoundingMode.DOWN);
    }

    private static ScheduleItem item(int no, LocalDate start, BigDecimal principal,
                                     BigDecimal interest, BigDecimal remaining) {
        return new ScheduleItem(
                no,
                start.plusMonths(no),
                principal,
                interest,
                principal.add(interest),
                remaining
        );
    }
}