package com.yrelis.coffeebar.enums;

/** Estado de la transacción de pago en Izipay. */
public enum PaymentStatus {
    PENDING,
    APPROVED,
    REJECTED,
    FAILED,
    CANCELLED,
    REFUNDED
}
