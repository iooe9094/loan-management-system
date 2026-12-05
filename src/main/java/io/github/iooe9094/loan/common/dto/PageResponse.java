package io.github.iooe9094.loan.common.dto;

import java.util.List;

public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalCount,
        int totalPages
) {
    public static <T> PageResponse<T> of(List<T> content, int page, int size, long totalCount) {
        int totalPages = (int) Math.ceil((double) totalCount / size);
        return new PageResponse<>(content, page, size, totalCount, totalPages);
    }
}