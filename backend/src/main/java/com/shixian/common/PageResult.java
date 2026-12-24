package com.shixian.common;

import java.util.List;

/**
 * 分页结果。
 */
public record PageResult<T>(List<T> records, long total, int page, int size, int totalPages) {

    public static <T> PageResult<T> of(List<T> all, int page, int size) {
        int total = all.size();
        int totalPages = total == 0 ? 0 : (total + size - 1) / size;
        int from = Math.min((page - 1) * size, total);
        int to = Math.min(from + size, total);
        return new PageResult<>(List.copyOf(all.subList(from, to)), total, page, size, totalPages);
    }
}
