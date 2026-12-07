package com.hcmute.gqlshop.dto;

import java.util.List;

import org.springframework.data.domain.Page;

public record PaginationPayload<T>(
        List<T> items,
        long totalItems,
        int totalPages,
        int pageNumber,
        int pageSize) {

    public static <T> PaginationPayload<T> of(Page<T> page) {
        return new PaginationPayload<>(
                page.getContent(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.getNumber(),
                page.getSize());
    }
}
