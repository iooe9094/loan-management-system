package io.github.iooe9094.loan.customer.exception;

public class CustomerNotFoundException extends RuntimeException {

    public CustomerNotFoundException(Long customerId) {
        super("고객을 찾을 수 없습니다. (고객번호: " + customerId + ")");
    }
}