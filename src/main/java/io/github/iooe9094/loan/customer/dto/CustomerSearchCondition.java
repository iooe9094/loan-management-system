package io.github.iooe9094.loan.customer.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CustomerSearchCondition {

    @Size(max = 50, message = "검색어는 50자 이하입니다.")
    private String name;

    private String phone;

    @Min(value = 1, message = "페이지는 1 이상입니다.")
    private int page = 1;

    @Min(value = 1, message = "페이지 크기는 1 이상입니다.")
    @Max(value = 100, message = "페이지 크기는 100 이하입니다.")
    private int size = 10;

    // MyBatis XML에서 #{offset}으로 사용
    public int getOffset() {
        return (page - 1) * size;
    }
}