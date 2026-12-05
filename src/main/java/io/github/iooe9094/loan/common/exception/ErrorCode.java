package io.github.iooe9094.loan.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // ===== 고객 =====
    CUSTOMER_NOT_FOUND(HttpStatus.NOT_FOUND, "고객을 찾을 수 없습니다."),

    // ===== 대출 상품 =====
    PRODUCT_NOT_FOUND(HttpStatus.NOT_FOUND, "대출 상품을 찾을 수 없습니다."),
    DUPLICATE_PRODUCT_CODE(HttpStatus.CONFLICT, "이미 사용 중인 상품코드입니다."),
    PRODUCT_STATUS_UNCHANGED(HttpStatus.CONFLICT, "이미 해당 판매 상태입니다.");

    private final HttpStatus status;
    private final String message;
}