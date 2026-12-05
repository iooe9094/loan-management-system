package io.github.iooe9094.loan.common.privacy;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 개인정보 마스킹
 * 원칙: 형식을 알 수 없는 값은 일부 노출 대신 전부 가린다 (Fail-safe)
 */
public final class MaskingUtils {

    private static final String MASK = "*";

    /** 010-1234-5678, 02-123-4567 */
    private static final Pattern PHONE_WITH_HYPHEN = Pattern.compile("^(\\d{2,3})-(\\d{3,4})-(\\d{4})$");

    private MaskingUtils() {
    }

    /** 홍길동 → 홍*동, 남궁민수 → 남**수, 홍길 → 홍*, 김 → * */
    public static String maskName(String name) {
        if (isBlank(name)) {
            return name;
        }
        String value = name.strip();
        int length = value.length();

        if (length == 1) {
            return MASK;
        }
        if (length == 2) {
            return value.charAt(0) + MASK;
        }
        return value.charAt(0) + MASK.repeat(length - 2) + value.charAt(length - 1);
    }

    /** 010-1234-5678 → 010-****-5678, 01012345678 → 010****5678 */
    public static String maskPhone(String phone) {
        if (isBlank(phone)) {
            return phone;
        }
        String value = phone.strip();

        // 1) 하이픈 형식: 가운데 자리만 가림
        Matcher matcher = PHONE_WITH_HYPHEN.matcher(value);
        if (matcher.matches()) {
            return matcher.group(1) + "-" + MASK.repeat(matcher.group(2).length()) + "-" + matcher.group(3);
        }

        // 2) 숫자만 10~11자리: 앞 3자리·뒤 4자리만 보임
        if (value.matches("^\\d{10,11}$")) {
            return value.substring(0, 3) + MASK.repeat(value.length() - 7) + value.substring(value.length() - 4);
        }

        // 3) 알 수 없는 형식: 전부 가림
        return MASK.repeat(value.length());
    }

    /** audit@example.com → au***@example.com, ab@x.com → a*@x.com */
    public static String maskEmail(String email) {
        if (isBlank(email)) {
            return email;
        }
        String value = email.strip();
        int at = value.indexOf('@');

        // @가 없거나 맨 앞이거나 여러 개면 알 수 없는 형식 → 전부 가림
        if (at <= 0 || at != value.lastIndexOf('@')) {
            return MASK.repeat(value.length());
        }

        String local = value.substring(0, at);
        String domain = value.substring(at);                     // "@example.com"
        int visible = Math.min(2, local.length() - 1);           // 최소 1자는 가림

        return local.substring(0, visible) + MASK.repeat(local.length() - visible) + domain;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}