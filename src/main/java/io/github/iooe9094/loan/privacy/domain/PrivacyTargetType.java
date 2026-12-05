package io.github.iooe9094.loan.privacy.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** 개인정보 대상 구분 */
@Getter
@RequiredArgsConstructor
public enum PrivacyTargetType {

    CUSTOMER("고객");

    private final String description;
}