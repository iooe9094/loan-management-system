package io.github.iooe9094.loan.customer.dto;

import io.github.iooe9094.loan.customer.domain.Customer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CustomerResponseTest {

    private Customer sampleCustomer() {
        Customer customer = new Customer();
        customer.setCustomerId(1L);
        customer.setCustomerName("김실명");
        customer.setPhone("01022223333");
        customer.setEmail("realname@example.com");
        customer.setResidentNoEnc("v1:암호문");
        customer.setResidentNoMasked("850812-1******");
        customer.setStatus("ACTIVE");
        return customer;
    }

    @Test
    @DisplayName("마스킹 응답에는 원문 개인정보가 하나도 없음")
    void masked() {
        CustomerResponse response = CustomerResponse.masked(sampleCustomer());
        String json = response.toString();   // 레코드 toString은 모든 필드를 출력

        assertThat(response.masked()).isTrue();
        assertThat(json)
                .doesNotContain("김실명")
                .doesNotContain("01022223333")
                .doesNotContain("realname@")
                .doesNotContain("v1:")          // 암호문도 응답에 실리면 안 됨
                .contains("850812-1******");
    }

    @Test
    @DisplayName("원문 응답은 서비스가 복호화한 실명번호를 그대로 담음")
    void unmasked() {
        CustomerResponse response = CustomerResponse.unmasked(sampleCustomer(), "850812-1234567");

        assertThat(response.masked()).isFalse();
        assertThat(response.customerName()).isEqualTo("김실명");
        assertThat(response.residentNo()).isEqualTo("850812-1234567");
    }
}