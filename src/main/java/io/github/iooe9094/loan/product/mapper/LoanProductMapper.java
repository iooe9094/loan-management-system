package io.github.iooe9094.loan.product.mapper;

import io.github.iooe9094.loan.product.domain.LoanProduct;
import io.github.iooe9094.loan.product.domain.ProductStatus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface LoanProductMapper {

    // 상품 등록
    int insertProduct(LoanProduct product);

    // 상품 단건 조회
    Optional<LoanProduct> selectProductById(Long productId);

    // 상품 목록 조회 (status가 null이면 전체)
    List<LoanProduct> selectProducts(@Param("status") ProductStatus status);

    // 상품코드 중복 확인
    int countByProductCode(String productCode);

    // 판매 상태 변경
    int updateStatus(@Param("productId") Long productId,
                     @Param("status") ProductStatus status,
                     @Param("updatedBy") String updatedBy);
}