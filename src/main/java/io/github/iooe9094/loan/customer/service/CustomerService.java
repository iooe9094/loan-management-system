package io.github.iooe9094.loan.customer.service;

import io.github.iooe9094.loan.customer.domain.Customer;
import io.github.iooe9094.loan.customer.dto.CustomerCreateRequest;
import io.github.iooe9094.loan.customer.dto.CustomerResponse;
import io.github.iooe9094.loan.customer.exception.CustomerNotFoundException;
import io.github.iooe9094.loan.customer.mapper.CustomerMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import io.github.iooe9094.loan.common.dto.PageResponse;
import io.github.iooe9094.loan.customer.dto.CustomerSearchCondition;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerMapper customerMapper;

    @Transactional
    public Long register(CustomerCreateRequest request) {
        Customer customer = new Customer();
        customer.setCustomerName(request.getCustomerName());
        customer.setBirthDate(request.getBirthDate());
        customer.setPhone(request.getPhone().replace("-", ""));
        customer.setEmail(request.getEmail());
        customer.setCreatedBy("SYSTEM");

        customerMapper.insertCustomer(customer);
        return customer.getCustomerId();
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomer(Long customerId) {
        return customerMapper.selectCustomerById(customerId)
                .map(CustomerResponse::from)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
    }

    @Transactional(readOnly = true)
    public int count() {
        return customerMapper.countCustomers();
    }

    @Transactional(readOnly = true)
    public PageResponse<CustomerResponse> getCustomers(CustomerSearchCondition condition) {
        if (condition.getPhone() != null) {
            condition.setPhone(condition.getPhone().replace("-", ""));   // 저장 형식과 맞춤
        }

        long totalCount = customerMapper.countCustomersByCondition(condition);
        List<CustomerResponse> content = customerMapper.selectCustomers(condition).stream()
                .map(CustomerResponse::from)
                .toList();

        return PageResponse.of(content, condition.getPage(), condition.getSize(), totalCount);
    }
}