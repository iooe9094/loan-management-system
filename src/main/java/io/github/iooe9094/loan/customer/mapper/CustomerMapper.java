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

    // ===== Step 18 추가 =====

    /** 실명번호 중복 확인 (해지 고객 포함) */
    int countByResidentNoHash(@Param("residentNoHash") String residentNoHash);

    /** 실명번호로 고객 찾기 (해시 일치 검색) */
    Optional<Customer> selectCustomerByResidentNoHash(@Param("residentNoHash") String residentNoHash);
}