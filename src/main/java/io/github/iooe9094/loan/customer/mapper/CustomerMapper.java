package io.github.iooe9094.loan.customer.mapper;

import io.github.iooe9094.loan.customer.domain.Customer;
import org.apache.ibatis.annotations.Mapper;

import java.util.Optional;

@Mapper
public interface CustomerMapper {

    int countCustomers();

    int insertCustomer(Customer customer);

    Optional<Customer> selectCustomerById(Long customerId);
}