package io.github.iooe9094.loan.common.privacy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class MaskingUtilsTest {

    @ParameterizedTest(name = "{0} → {1}")
    @DisplayName("이름 마스킹")
    @CsvSource({
            "홍길동, 홍*동",
            "남궁민수, 남**수",
            "홍길, 홍*",
            "김, *"
    })
    void maskName(String input, String expected) {
        assertThat(MaskingUtils.maskName(input)).isEqualTo(expected);
    }

    @ParameterizedTest(name = "{0} → {1}")
    @DisplayName("휴대폰·전화번호 마스킹")
    @CsvSource({
            "010-1234-5678, 010-****-5678",
            "02-123-4567, 02-***-4567",
            "01012345678, 010****5678",
            "abcd, ****"                 // 알 수 없는 형식 → 전부 가림
    })
    void maskPhone(String input, String expected) {
        assertThat(MaskingUtils.maskPhone(input)).isEqualTo(expected);
    }

    @ParameterizedTest(name = "{0} → {1}")
    @DisplayName("이메일 마스킹")
    @CsvSource({
            "audit@example.com, au***@example.com",
            "ab@x.com, a*@x.com",
            "a@x.com, *@x.com",          // 1자 아이디도 원문 노출 없음
            "invalid-email, *************",
            "a@b@c.com, *********"       // @가 여러 개 → 전부 가림
    })
    void maskEmail(String input, String expected) {
        assertThat(MaskingUtils.maskEmail(input)).isEqualTo(expected);
    }

    @Test
    @DisplayName("null·빈 값은 그대로 (값이 없으면 가릴 것도 없음)")
    void nullOrBlank() {
        assertThat(MaskingUtils.maskName(null)).isNull();
        assertThat(MaskingUtils.maskPhone(null)).isNull();
        assertThat(MaskingUtils.maskEmail("")).isEmpty();
    }
}