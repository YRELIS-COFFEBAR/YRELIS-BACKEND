package com.yrelis.coffeebar.enums;

/** Ciclo de vida de un pedido (visto por la mesera). */
public enum OrderStatus {
    PENDING_PAYMENT,
    PAID,
    PREPARING,
    READY,
    DELIVERED,
    CANCELLED
}
