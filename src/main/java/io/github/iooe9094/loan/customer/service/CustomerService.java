package io.github.iooe9094.loan.customer.service;

import io.github.iooe9094.loan.customer.domain.Customer;
import io.github.iooe9094.loan.customer.dto.CustomerCreateRequest;
import io.github.iooe9094.loan.customer.dto.CustomerResponse;
import io.github.iooe9094.loan.customer.exception.CustomerNotFoundException;
import io.github.iooe9094.loan.customer.mapper.CustomerMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
}