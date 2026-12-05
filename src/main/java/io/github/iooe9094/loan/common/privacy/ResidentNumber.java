package io.github.iooe9094.loan.common.privacy;
import org.jspecify.annotations.NonNull;

import io.github.iooe9094.loan.common.exception.BusinessException;
import io.github.iooe9094.loan.common.exception.ErrorCode;

import java.time.DateTimeException;
import java.time.LocalDate;

/**
 * 주민등록번호 값 객체: 생성 시점에 형식·생년월일을 검증한다.
 * - 2020년 10월 이후 발급 번호는 마지막 자리가 무작위라 검증번호(체크섬)는 확인하지 않음
 * - toString()은 마스킹 값만 출력 (로그 유출 방지)
 */
public record ResidentNumber(String digits) {

    /** 검증을 거친 13자리 숫자만 허용 (parse 또는 생성자 모두 검증) */
    public ResidentNumber {
        if (digits == null || !digits.matches("^\\d{13}$")) {
            throw new BusinessException(ErrorCode.INVALID_RESIDENT_NO,
                    "주민등록번호는 숫자 13자리(하이픈 선택)여야 합니다.");
        }
        birthDateOf(digits);   // 생년월일·성별 자리 검증
    }

    /** "900515-1234567" 또는 "9005151234567" */
    public static ResidentNumber parse(String raw) {
        if (raw == null) {
            throw new BusinessException(ErrorCode.INVALID_RESIDENT_NO, "주민등록번호를 입력해 주세요.");
        }
        return new ResidentNumber(raw.strip().replaceFirst("^(\\d{6})-(\\d{7})$", "$1$2"));
    }

    public LocalDate birthDate() {
        return birthDateOf(digits);
    }

    /** 900515-1****** (생년월일 + 성별 자리까지만) */
    public String masked() {
        return digits.substring(0, 6) + "-" + digits.charAt(6) + "******";
    }

    @Override
    public @NonNull String toString() {
        return "ResidentNumber[" + masked() + "]";
    }

    /** 7번째 자리(성별·세기)로 출생 세기를 정하고 실제 존재하는 날짜인지 확인 */
    private static LocalDate birthDateOf(String digits) {
        int century = switch (digits.charAt(6)) {
            case '1', '2', '5', '6' -> 1900;   // 5·6: 외국인
            case '3', '4', '7', '8' -> 2000;   // 7·8: 외국인
            default -> 1800;                   // 9·0
        };

        int year = century + Integer.parseInt(digits.substring(0, 2));
        int month = Integer.parseInt(digits.substring(2, 4));
        int day = Integer.parseInt(digits.substring(4, 6));

        try {
            return LocalDate.of(year, month, day);
        } catch (DateTimeException e) {
            throw new BusinessException(ErrorCode.INVALID_RESIDENT_NO,
                    "주민등록번호의 생년월일이 올바르지 않습니다.");
        }
    }
}