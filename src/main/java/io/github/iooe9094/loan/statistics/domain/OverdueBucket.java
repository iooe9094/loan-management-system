package io.github.iooe9094.loan.statistics.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 연체 구간. 경계값(30·60·90일)은 StatisticsMapper.xml의 overdueBucketCase에서 정의한다.
 * 자산건전성 분류는 연체일수만으로 단순화한 값.
 */
@Getter
@RequiredArgsConstructor
public enum OverdueBucket {

    D1_29("1~29일", "정상"),
    D30_59("30~59일", "요주의"),
    D60_89("60~89일", "요주의"),
    D90_OVER("90일 이상", "고정이하");

    private final String displayName;
    private final String soundnessClass;   // 자산건전성 분류
}