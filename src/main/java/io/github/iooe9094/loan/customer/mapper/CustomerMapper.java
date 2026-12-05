package io.github.iooe9094.loan.customer.mapper;

import io.github.iooe9094.loan.customer.domain.Customer;
import io.github.iooe9094.loan.customer.dto.CustomerSearchCondition;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface CustomerMapper {

    int countCustomers();

    int insertCustomer(Customer customer);

    Optional<Customer> selectCustomerById(Long customerId);

    List<Customer> selectCustomers(CustomerSearchCondition condition);

    long countCustomersByCondition(CustomerSearchCondition condition);

    // ===== Step 9 추가 =====
    int updateCustomer(Customer customer);

    int closeCustomer(@Param("customerId") Long customerId,
                      @Param("updatedBy") String updatedBy);
}