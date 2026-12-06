package io.github.iooe9094.loan.customer.controller;

import io.github.iooe9094.loan.common.dto.PageResponse;
import io.github.iooe9094.loan.customer.dto.CustomerCreateRequest;
import io.github.iooe9094.loan.customer.dto.CustomerResponse;
import io.github.iooe9094.loan.customer.dto.CustomerSearchCondition;
import io.github.iooe9094.loan.customer.dto.CustomerUpdateRequest;
import io.github.iooe9094.loan.customer.dto.ResidentNoSearchRequest;
import io.github.iooe9094.loan.customer.service.CustomerService;
import io.github.iooe9094.loan.privacy.dto.UnmaskRequest;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@Tag(name = "01. 고객", description = "고객 등록·조회(마스킹)·원문 조회·실명번호 검색")
@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    // 고객 등록
    @PostMapping
    public ResponseEntity<Long> register(@Valid @RequestBody CustomerCreateRequest request) {
        Long customerId = customerService.register(request);
        return ResponseEntity
                .created(URI.create("/api/customers/" + customerId))
                .body(customerId);
    }

    // 고객 목록 조회 (검색 + 페이징)
    // @ParameterObject: 검색 조건 객체를 Swagger 문서에 필드별 쿼리 매개변수로 표시 (?name=...&page=1)
    @GetMapping
    public PageResponse<CustomerResponse> getCustomers(
            @Valid @ParameterObject @ModelAttribute CustomerSearchCondition condition) {
        return customerService.getCustomers(condition);
    }

    // 고객 단건 조회 (마스킹)
    @GetMapping("/{customerId}")
    public CustomerResponse getCustomer(@PathVariable Long customerId) {
        return customerService.getCustomer(customerId);
    }

    // 개인정보 원문 조회: 사유 필수, 접속기록 저장
    @PostMapping("/{customerId}/unmask")
    public CustomerResponse unmask(@PathVariable Long customerId,
                                   @Valid @RequestBody UnmaskRequest request,
                                   HttpServletRequest httpRequest) {
        return customerService.unmask(customerId, request.reason(), httpRequest.getRemoteAddr());
    }

    // 전체 고객 수
    @GetMapping("/count")
    public int count() {
        return customerService.count();
    }

    // 실명번호로 고객 찾기: 민감정보가 URL·접근 로그에 남지 않도록 POST 본문으로 받음
    @PostMapping("/resident-no-search")
    public CustomerResponse searchByResidentNo(@Valid @RequestBody ResidentNoSearchRequest request) {
        return customerService.findByResidentNo(request.residentNo());
    }

    // ===== Step 9 추가 =====

    // 고객 정보 수정
    @PutMapping("/{customerId}")
    public CustomerResponse update(@PathVariable Long customerId,
                                   @Valid @RequestBody CustomerUpdateRequest request) {
        return customerService.update(customerId, request);
    }

    // 고객 해지 (논리 삭제)
    @DeleteMapping("/{customerId}")
    public ResponseEntity<Void> close(@PathVariable Long customerId) {
        customerService.close(customerId);
        return ResponseEntity.noContent().build();
    }
}