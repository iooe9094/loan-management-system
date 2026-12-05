package io.github.iooe9094.loan.auth.security;

import io.github.iooe9094.loan.common.exception.ErrorCode;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * 시큐리티 필터 단계의 401·403 응답을 ErrorResponse와 같은 JSON 형식으로 작성
 * (필터는 컨트롤러보다 앞이라 GlobalExceptionHandler가 처리하지 못함)
 */
public final class SecurityErrorWriter {

    private SecurityErrorWriter() {
    }

    public static void write(HttpServletResponse response, ErrorCode errorCode) throws IOException {
        response.setStatus(errorCode.getStatus().value());
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(String.format(
                "{\"code\":\"%s\",\"message\":\"%s\",\"errors\":[]}",
                errorCode.name(), errorCode.getMessage()));
    }
}