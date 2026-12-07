package com.hcmute.gqlshop.dto;

public record SaveProductInput(
        String name,
        Double price,
        Integer quantity,
        Double discount,
        String imagePath,
        String description,
        Boolean active,
        Long categoryId) {
}
