package com.yrelis.coffeebar.dto;

import com.yrelis.coffeebar.enums.PaymentMethod;

/** Solicitud de procesamiento de pago de un pedido. */
public record PaymentRequest(
        PaymentMethod paymentMethod) {
}
