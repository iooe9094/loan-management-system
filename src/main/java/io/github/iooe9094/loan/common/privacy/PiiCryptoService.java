package io.github.iooe9094.loan.common.privacy;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.HexFormat;

/**
 * 개인정보 암호화·검색용 해시
 * - 암호화: AES-256-GCM, 저장 형식 "v1:" + Base64(IV 12바이트 + 암호문 + 인증태그)
 * - 해시: HMAC-SHA256 (키가 있어야 계산 가능 → 사전 공격 방지)
 * - 마스터 키 하나에서 암호화용·해시용 키를 따로 파생
 */
@Component
public class PiiCryptoService {

    private static final String VERSION = "v1";
    private static final String CIPHER_ALGORITHM = "AES/GCM/NoPadding";
    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final int KEY_BYTES = 32;        // 256비트
    private static final int IV_BYTES = 12;         // GCM 권장 IV 길이
    private static final int TAG_BITS = 128;        // 인증 태그 길이

    private final SecretKey encryptionKey;
    private final SecretKey hashKey;
    private final SecureRandom secureRandom = new SecureRandom();

    public PiiCryptoService(@Value("${app.crypto.master-key}") String masterKeyBase64) {
        if (masterKeyBase64 == null || masterKeyBase64.isBlank()) {
            throw new IllegalStateException(
                    "PII_MASTER_KEY 환경 변수가 없습니다. (생성: openssl rand -base64 32)");
        }

        byte[] masterKey;
        try {
            masterKey = Base64.getDecoder().decode(masterKeyBase64.strip());
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("PII_MASTER_KEY가 올바른 Base64 형식이 아닙니다.");
        }

        if (masterKey.length != KEY_BYTES) {
            throw new IllegalStateException(
                    "PII_MASTER_KEY는 32바이트(256비트)여야 합니다. (현재 " + masterKey.length + "바이트)");
        }

        // 용도별 키 파생: 같은 마스터 키라도 용도 문자열이 다르면 전혀 다른 키가 됨
        this.encryptionKey = new SecretKeySpec(derive(masterKey, "loan-pii-encryption-v1"), "AES");
        this.hashKey = new SecretKeySpec(derive(masterKey, "loan-pii-search-hash-v1"), HMAC_ALGORITHM);

        Arrays.fill(masterKey, (byte) 0);   // 마스터 키 원본은 메모리에서 지움
    }

    /** 암호화: 같은 평문도 매번 다른 암호문 (IV가 매번 무작위) */
    public String encrypt(String plainText) {
        try {
            byte[] iv = new byte[IV_BYTES];
            secureRandom.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, encryptionKey, new GCMParameterSpec(TAG_BITS, iv));
            byte[] cipherText = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

            byte[] combined = ByteBuffer.allocate(IV_BYTES + cipherText.length)
                    .put(iv)
                    .put(cipherText)
                    .array();

            return VERSION + ":" + Base64.getEncoder().encodeToString(combined);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("개인정보 암호화에 실패했습니다.", e);
        }
    }

    /** 복호화: 키가 다르거나 암호문이 한 글자라도 바뀌면 실패 (GCM 인증 태그) */
    public String decrypt(String encrypted) {
        String prefix = VERSION + ":";
        if (encrypted == null || !encrypted.startsWith(prefix)) {
            throw new IllegalArgumentException("지원하지 않는 암호문 형식입니다.");
        }

        byte[] combined = Base64.getDecoder().decode(encrypted.substring(prefix.length()));
        if (combined.length <= IV_BYTES) {
            throw new IllegalArgumentException("암호문 길이가 올바르지 않습니다.");
        }

        try {
            Cipher cipher = Cipher.getInstance(CIPHER_ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, encryptionKey, new GCMParameterSpec(TAG_BITS, combined, 0, IV_BYTES));
            byte[] plain = cipher.doFinal(combined, IV_BYTES, combined.length - IV_BYTES);
            return new String(plain, StandardCharsets.UTF_8);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("개인정보 복호화에 실패했습니다. (키 불일치 또는 데이터 변조)", e);
        }
    }

    /** 검색·중복 확인용 해시: 같은 입력이면 항상 같은 값 (64자 16진수) */
    public String hash(String value) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(hashKey);
            return HexFormat.of().formatHex(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("개인정보 해시 계산에 실패했습니다.", e);
        }
    }

    /** HMAC(마스터 키, 용도) → 용도별 32바이트 키 */
    private static byte[] derive(byte[] masterKey, String purpose) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(masterKey, HMAC_ALGORITHM));
            return mac.doFinal(purpose.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("암호화 키 파생에 실패했습니다.", e);
        }
    }
}