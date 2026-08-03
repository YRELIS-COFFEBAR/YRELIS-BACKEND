package com.yrelis.coffeebar.dto;

import java.math.BigDecimal;
import com.yrelis.coffeebar.enums.PaymentMethod;
import com.yrelis.coffeebar.enums.PaymentStatus;

/** Resultado del pago devuelto a la tablet. */
public record PaymentResponse(
        Integer orderNumber,
        PaymentMethod paymentMethod,
        PaymentStatus status,
        String transactionId,
        BigDecimal amount,
        String message) {

    public boolean isApproved() {
        return status == PaymentStatus.APPROVED;
    }
}
