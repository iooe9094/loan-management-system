package io.github.iooe9094.loan.common.privacy;

import io.github.iooe9094.loan.common.exception.BusinessException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** 테스트 번호는 모두 가짜 번호 */
class ResidentNumberTest {

    @Test
    @DisplayName("하이픈 있어도 없어도 같은 번호로 인식")
    void parse() {
        assertThat(ResidentNumber.parse("900515-1234567"))
                .isEqualTo(ResidentNumber.parse("9005151234567"));
    }

    @Test
    @DisplayName("생년월일 추출: 1·2 → 1900년대, 3·4 → 2000년대")
    void birthDate() {
        assertThat(ResidentNumber.parse("900515-1234567").birthDate()).isEqualTo(LocalDate.of(1990, 5, 15));
        assertThat(ResidentNumber.parse("050301-3234567").birthDate()).isEqualTo(LocalDate.of(2005, 3, 1));
    }

    @Test
    @DisplayName("마스킹: 생년월일과 성별 자리까지만")
    void masked() {
        assertThat(ResidentNumber.parse("900515-1234567").masked()).isEqualTo("900515-1******");
    }

    @Test
    @DisplayName("toString()에 뒷자리가 나오지 않음 (로그 유출 방지)")
    void toStringMasked() {
        assertThat(ResidentNumber.parse("900515-1234567").toString())
                .contains("900515-1******")
                .doesNotContain("234567");
    }

    @ParameterizedTest(name = "{0}")
    @DisplayName("잘못된 번호는 객체를 만들 수 없음")
    @ValueSource(strings = {
            "90051-1234567",     // 앞자리 5자리
            "900515-123456",     // 뒷자리 6자리
            "abcdef-1234567",    // 숫자 아님
            "901315-1234567",    // 13월
            "900230-1234567"     // 2월 30일
    })
    void invalid(String input) {
        assertThatThrownBy(() -> ResidentNumber.parse(input))
                .isInstanceOf(BusinessException.class);
    }
}