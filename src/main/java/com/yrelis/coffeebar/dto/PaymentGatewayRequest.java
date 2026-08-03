package com.yrelis.coffeebar.dto;

import java.math.BigDecimal;
import com.yrelis.coffeebar.enums.PaymentMethod;

/** Contexto enviado al proveedor de pagos para iniciar una transacción. */
public record PaymentGatewayRequest(
        Integer orderNumber,
        String customerName,
        PaymentMethod paymentMethod,
        BigDecimal amount) {
}
