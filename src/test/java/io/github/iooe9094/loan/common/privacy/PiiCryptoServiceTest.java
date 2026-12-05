package io.github.iooe9094.loan.common.privacy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PiiCryptoServiceTest {

    /** 테스트 전용 키 (실제 키가 아님) */
    private static String testKey(byte fill) {
        byte[] key = new byte[32];
        Arrays.fill(key, fill);
        return Base64.getEncoder().encodeToString(key);
    }

    private final PiiCryptoService crypto = new PiiCryptoService(testKey((byte) 1));

    @Test
    @DisplayName("암호화 → 복호화하면 원문이 그대로 나옴")
    void roundTrip() {
        String encrypted = crypto.encrypt("9005151234567");

        assertThat(encrypted).startsWith("v1:").doesNotContain("9005151234567");
        assertThat(crypto.decrypt(encrypted)).isEqualTo("9005151234567");
    }

    @Test
    @DisplayName("같은 평문도 암호화할 때마다 암호문이 다름 (무작위 IV)")
    void randomIv() {
        assertThat(crypto.encrypt("9005151234567"))
                .isNotEqualTo(crypto.encrypt("9005151234567"));
    }

    @Test
    @DisplayName("검색 해시는 같은 입력이면 항상 같고, 64자 16진수")
    void hash() {
        String hash = crypto.hash("9005151234567");

        assertThat(hash).isEqualTo(crypto.hash("9005151234567"))
                .hasSize(64)
                .matches("^[0-9a-f]{64}$");
        assertThat(crypto.hash("9005151234568")).isNotEqualTo(hash);
    }

    @Test
    @DisplayName("키가 다르면 해시도 다름 (키 없이는 사전 공격 불가)")
    void hashDependsOnKey() {
        PiiCryptoService otherKey = new PiiCryptoService(testKey((byte) 2));

        assertThat(otherKey.hash("9005151234567")).isNotEqualTo(crypto.hash("9005151234567"));
    }

    @Test
    @DisplayName("다른 키로는 복호화 실패")
    void wrongKey() {
        String encrypted = crypto.encrypt("9005151234567");
        PiiCryptoService otherKey = new PiiCryptoService(testKey((byte) 2));

        assertThatThrownBy(() -> otherKey.decrypt(encrypted))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("암호문이 1바이트라도 변조되면 복호화 실패 (GCM 인증 태그)")
    void tampered() {
        String encrypted = crypto.encrypt("9005151234567");
        byte[] bytes = Base64.getDecoder().decode(encrypted.substring(3));
        bytes[bytes.length - 1] ^= 1;   // 마지막 1비트 뒤집기
        String tampered = "v1:" + Base64.getEncoder().encodeToString(bytes);

        assertThatThrownBy(() -> crypto.decrypt(tampered))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("키가 없거나 32바이트가 아니면 생성 실패 (서버가 뜨지 않음)")
    void invalidKey() {
        assertThatThrownBy(() -> new PiiCryptoService(""))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> new PiiCryptoService(Base64.getEncoder().encodeToString(new byte[16])))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("32바이트");
    }
}