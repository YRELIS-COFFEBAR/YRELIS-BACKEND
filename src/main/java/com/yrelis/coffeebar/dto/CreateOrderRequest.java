package com.yrelis.coffeebar.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import com.yrelis.coffeebar.enums.PaymentMethod;

/** Solicitud para crear un pedido. */
public record CreateOrderRequest(
        @NotBlank(message = "El nombre del cliente es obligatorio.")
        String customerName,

        @NotNull(message = "El método de pago es obligatorio.")
        PaymentMethod paymentMethod,

        @Valid
        @NotEmpty(message = "El pedido debe tener al menos un producto.")
        List<OrderItemRequest> items) {
}
