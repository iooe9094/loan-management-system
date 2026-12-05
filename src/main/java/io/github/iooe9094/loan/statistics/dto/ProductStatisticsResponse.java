package io.github.iooe9094.loan.statistics.dto;

import java.time.LocalDate;
import java.util.List;

/** 상품별 현황: 상품 행 목록 + 합계 행 */
public record ProductStatisticsResponse(
        LocalDate baseDate,
        List<ProductStatisticsRow> products,
        ProductStatisticsRow total
) {
}