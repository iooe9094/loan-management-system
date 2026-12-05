package io.github.iooe9094.loan.customer.mapper;

import io.github.iooe9094.loan.customer.domain.Customer;
import org.apache.ibatis.annotations.Mapper;
import io.github.iooe9094.loan.customer.dto.CustomerSearchCondition;
import java.util.List;

import java.util.Optional;

@Mapper
public interface CustomerMapper {

    int countCustomers();

    int insertCustomer(Customer customer);

    Optional<Customer> selectCustomerById(Long customerId);

    List<Customer> selectCustomers(CustomerSearchCondition condition);

    long countCustomersByCondition(CustomerSearchCondition condition);
}