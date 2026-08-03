package com.yrelis.coffeebar.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Pedido en curso con resumen para la cocina. */
public record OrderSummaryResponse(
        Integer orderNumber,
        String customerName,
        String status,
        String paymentStatus,
        BigDecimal total,
        LocalDateTime createdAt) {

    public static OrderSummaryResponse from(com.yrelis.coffeebar.entity.CustomerOrder o) {
        return new OrderSummaryResponse(
                o.getOrderNumber(),
                o.getCustomerName(),
                o.getStatus().name(),
                o.getPaymentStatus().name(),
                o.getTotal(),
                o.getCreatedAt());
    }
}
