package com.yrelis.coffeebar.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/** Línea de un pedido entrante. */
public record OrderItemRequest(
        @NotBlank(message = "El identificador del producto es obligatorio.")
        String productId,  // ✅ YA TIENES ESTE CAMPO

        @NotNull(message = "La cantidad es obligatoria.")
        @Min(value = 1, message = "La cantidad mínima es 1.")
        Integer quantity,

        String addonName,

        BigDecimal addonPrice) {

    public BigDecimal effectiveAddonPrice() {
        return addonPrice == null ? BigDecimal.ZERO : addonPrice;
    }
}