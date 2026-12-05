package io.github.iooe9094.loan.customer.controller;

import io.github.iooe9094.loan.customer.dto.CustomerCreateRequest;
import io.github.iooe9094.loan.customer.dto.CustomerResponse;
import io.github.iooe9094.loan.customer.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.github.iooe9094.loan.common.dto.PageResponse;
import io.github.iooe9094.loan.customer.dto.CustomerSearchCondition;

import java.net.URI;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    public ResponseEntity<Long> register(@Valid @RequestBody CustomerCreateRequest request) {
        Long customerId = customerService.register(request);
        return ResponseEntity
                .created(URI.create("/api/customers/" + customerId))
                .body(customerId);
    }

    @GetMapping("/{customerId}")
    public CustomerResponse getCustomer(@PathVariable Long customerId) {
        return customerService.getCustomer(customerId);
    }

    @GetMapping("/count")
    public int count() {
        return customerService.count();
    }

    @GetMapping
    public PageResponse<CustomerResponse> getCustomers(@Valid @ModelAttribute CustomerSearchCondition condition) {
        return customerService.getCustomers(condition);
    }
}