package com.yrelis.coffeebar.dto;

/** Categoría expuesta por la API. */
public record CategoryDto(
        Long id,
        String code,
        String name,
        String imageUrl) {
}
