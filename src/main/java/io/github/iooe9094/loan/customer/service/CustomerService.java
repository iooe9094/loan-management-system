package io.github.iooe9094.loan.customer.service;

import io.github.iooe9094.loan.common.dto.PageResponse;
import io.github.iooe9094.loan.customer.domain.Customer;
import io.github.iooe9094.loan.customer.dto.CustomerCreateRequest;
import io.github.iooe9094.loan.customer.dto.CustomerResponse;
import io.github.iooe9094.loan.customer.dto.CustomerSearchCondition;
import io.github.iooe9094.loan.customer.dto.CustomerUpdateRequest;
import io.github.iooe9094.loan.customer.exception.CustomerNotFoundException;
import io.github.iooe9094.loan.customer.mapper.CustomerMapper;
import io.github.iooe9094.loan.common.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerMapper customerMapper;

    // 고객 등록
    @Transactional
    public Long register(CustomerCreateRequest request) {
        Customer customer = new Customer();
        customer.setCustomerName(request.getCustomerName());
        customer.setBirthDate(request.getBirthDate());
        customer.setPhone(request.getPhone().replace("-", ""));
        customer.setEmail(request.getEmail());
        customer.setCreatedBy(CurrentUser.loginId());   // 로그인 기능 이후 사용자 ID로 변경

        customerMapper.insertCustomer(customer);
        return customer.getCustomerId();
    }

    // 고객 단건 조회
    @Transactional(readOnly = true)
    public CustomerResponse getCustomer(Long customerId) {
        return customerMapper.selectCustomerById(customerId)
                .map(CustomerResponse::from)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
    }

    // 고객 목록 조회 (검색 + 페이징)
    @Transactional(readOnly = true)
    public PageResponse<CustomerResponse> getCustomers(CustomerSearchCondition condition) {
        if (condition.getPhone() != null) {
            condition.setPhone(condition.getPhone().replace("-", ""));
        }

        long totalCount = customerMapper.countCustomersByCondition(condition);
        List<CustomerResponse> content = customerMapper.selectCustomers(condition).stream()
                .map(CustomerResponse::from)
                .toList();

        return PageResponse.of(content, condition.getPage(), condition.getSize(), totalCount);
    }

    // 전체 고객 수
    @Transactional(readOnly = true)
    public int count() {
        return customerMapper.countCustomers();
    }

    // ===== Step 9 추가 =====

    // 고객 정보 수정
    @Transactional
    public CustomerResponse update(Long customerId, CustomerUpdateRequest request) {
        Customer customer = new Customer();
        customer.setCustomerId(customerId);
        customer.setCustomerName(request.getCustomerName());
        customer.setPhone(request.getPhone().replace("-", ""));
        customer.setEmail(request.getEmail());
        customer.setUpdatedBy(CurrentUser.loginId());   // 로그인 기능 이후 사용자 ID로 변경

        int updated = customerMapper.updateCustomer(customer);
        if (updated == 0) {
            throw new CustomerNotFoundException(customerId);
        }

        return customerMapper.selectCustomerById(customerId)
                .map(CustomerResponse::from)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
    }

    // 고객 해지 (논리 삭제)
    @Transactional
    public void close(Long customerId) {
        int updated = customerMapper.closeCustomer(customerId, CurrentUser.loginId());
        if (updated == 0) {
            throw new CustomerNotFoundException(customerId);
        }
    }
}