package io.github.iooe9094.loan.customer.exception;

import io.github.iooe9094.loan.common.exception.BusinessException;
import io.github.iooe9094.loan.common.exception.ErrorCode;

public class CustomerNotFoundException extends BusinessException {

    public CustomerNotFoundException(Long customerId) {
        super(ErrorCode.CUSTOMER_NOT_FOUND, "고객을 찾을 수 없습니다. (고객번호: " + customerId + ")");
    }
}