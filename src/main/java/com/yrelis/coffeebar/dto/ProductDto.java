package com.yrelis.coffeebar.dto;

import java.math.BigDecimal;
import com.yrelis.coffeebar.entity.Product;

/** Producto expuesto por la API (mantiene los campos usados por la tablet Angular). */
public record ProductDto(
        Long id,
        String code,
        String name,
        String description,
        BigDecimal price,
        String unit,
        String badge,
        String imageUrl,
        boolean active,
        String addonLabel,
        BigDecimal addonPrice,
        Long categoryId) {

    public static ProductDto from(Product p) {
        return new ProductDto(
                p.getId(),
                p.getCode(),
                p.getName(),
                p.getDescription(),
                p.getPrice(),
                p.getUnit(),
                p.getBadge(),
                p.getImageUrl(),
                p.isActive(),
                p.getAddonLabel(),
                p.getAddonPrice(),
                p.getCategory() == null ? null : p.getCategory().getId());
    }
}
