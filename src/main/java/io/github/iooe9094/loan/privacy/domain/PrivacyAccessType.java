package io.github.iooe9094.loan.privacy.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** 개인정보 수행업무 구분 */
@Getter
@RequiredArgsConstructor
public enum PrivacyAccessType {

    UNMASK("원문 조회");

    private final String description;
}