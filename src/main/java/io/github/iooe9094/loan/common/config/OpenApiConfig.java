package io.github.iooe9094.loan.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Swagger 문서 첫 화면 정보 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI loanManagementOpenApi() {
        return new OpenAPI().info(new Info()
                .title("여신관리시스템 API")
                .version("v1")
                .description("""
                        은행 여신 업무(접수 → 심사 → 실행 → 상환 → 연체 관리) 내부 직원용 API

                        **사용 방법**
                        1. `00. 인증` → `POST /api/auth/login` 실행 (관리자 계정)
                        2. 이후 요청은 세션 쿠키로 자동 인증됩니다.

                        **참고**
                        - 고객 개인정보는 기본 마스킹, 원문은 `POST /api/customers/{id}/unmask` (사유 필수, 접속기록 저장)
                        - 거래일·연체 판단은 시스템 날짜가 아니라 **영업일** 기준입니다.
                        """));
    }
}