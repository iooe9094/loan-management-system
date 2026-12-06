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
    PRODUCT_STATUS_UNCHANGED(HttpStatus.CONFLICT, "이미 해당 판매 상태입니다."),
    PRODUCT_NOT_ON_SALE(HttpStatus.CONFLICT, "판매중인 상품이 아닙니다."),

    // ===== 대출 신청 =====
    APPLICATION_NOT_FOUND(HttpStatus.NOT_FOUND, "대출 신청을 찾을 수 없습니다."),
    AMOUNT_OUT_OF_RANGE(HttpStatus.BAD_REQUEST, "신청 금액이 상품 한도를 벗어났습니다."),
    TERM_OUT_OF_RANGE(HttpStatus.BAD_REQUEST, "대출 기간이 상품 허용 범위를 벗어났습니다."),
    DUPLICATE_APPLICATION(HttpStatus.CONFLICT, "같은 상품으로 진행 중인 신청이 있습니다."),

    // ===== 심사 =====
    INVALID_STATUS_TRANSITION(HttpStatus.CONFLICT, "현재 상태에서는 요청한 처리를 할 수 없습니다."),
    APPLICATION_STATUS_CHANGED(HttpStatus.CONFLICT, "다른 사용자가 먼저 처리했습니다. 최신 상태를 확인해 주세요."),
    APPROVED_AMOUNT_EXCEEDED(HttpStatus.BAD_REQUEST, "승인금액은 신청금액을 초과할 수 없습니다."),

    // ===== 대출 실행 · 계좌 =====
    APPLICATION_NOT_APPROVED(HttpStatus.CONFLICT, "승인된 신청만 실행할 수 있습니다."),
    ACCOUNT_NOT_FOUND(HttpStatus.NOT_FOUND, "대출 계좌를 찾을 수 없습니다."),

    // ===== 상환 =====
    ACCOUNT_ALREADY_PAID_OFF(HttpStatus.CONFLICT, "이미 완제된 계좌입니다."),
    REPAYMENT_AMOUNT_MISMATCH(HttpStatus.BAD_REQUEST, "입금액이 이번 회차 납입액과 일치하지 않습니다."),

    // 영업일
    INVALID_BUSINESS_DATE(HttpStatus.BAD_REQUEST, "영업일은 현재 영업일 이후 날짜로만 변경할 수 있습니다."),
    BUSINESS_DATE_CHANGED(HttpStatus.CONFLICT, "영업일이 다른 요청으로 변경되었습니다. 다시 조회해 주세요."),

    // 배치
    BATCH_ALREADY_RUNNING(HttpStatus.CONFLICT, "같은 배치가 이미 실행 중입니다."),

    // 통계
    INVALID_PERIOD(HttpStatus.BAD_REQUEST, "조회 기간이 올바르지 않습니다."),

    // 인증
    LOGIN_FAILED(HttpStatus.UNAUTHORIZED, "아이디 또는 비밀번호가 올바르지 않습니다."),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다."),
    ACCESS_DENIED(HttpStatus.FORBIDDEN, "접근 권한이 없습니다."),
    CSRF_TOKEN_INVALID(HttpStatus.FORBIDDEN, "보안 토큰이 없거나 만료되었습니다. 화면을 새로고침해 주세요."),

    // 개인정보
    INVALID_RESIDENT_NO(HttpStatus.BAD_REQUEST, "주민등록번호가 올바르지 않습니다."),
    DUPLICATE_RESIDENT_NO(HttpStatus.CONFLICT, "이미 등록된 실명번호입니다.");

    private final HttpStatus status;
    private final String message;
}