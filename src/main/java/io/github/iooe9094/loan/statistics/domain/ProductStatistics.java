package io.github.iooe9094.loan.statistics.domain;

import io.github.iooe9094.loan.product.domain.ProductStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/** 상품별 집계 1행 (ROLLUP 합계 행이면 상품 정보가 null, totalRow = 1) */
@Getter
@Setter
public class ProductStatistics {

    private Long productId;
    private String productCode;
    private String productName;
    private ProductStatus productStatus;
    private int totalRow;                       // GROUPING() 결과: 합계 행이면 1

    private long accountCount;
    private long openAccountCount;
    private long overdueAccountCount;

    private BigDecimal totalExecutedAmount;
    private BigDecimal totalOutstandingBalance;
    private BigDecimal overdueBalance;
    private BigDecimal weightedAverageRate;     // 잔액가중평균금리(%), 잔액이 0이면 null

    /** ROLLUP 합계 행 여부 */
    public boolean isTotalRowFlag() {
        return totalRow == 1;
    }
}