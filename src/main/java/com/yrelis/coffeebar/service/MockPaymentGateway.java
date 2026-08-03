package com.yrelis.coffeebar.service;

import java.math.BigDecimal;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import com.yrelis.coffeebar.dto.PaymentGatewayRequest;
import com.yrelis.coffeebar.dto.PaymentResponse;
import com.yrelis.coffeebar.enums.PaymentStatus;

/**
 * Simula el terminal POS (tarjeta) y los QR de Yape/Plin para probar el flujo
 * completo sin credenciales reales. Activo por defecto.
 */
@Service
@ConditionalOnProperty(name = "izipay.mock-enabled", havingValue = "true", matchIfMissing = true)
public class MockPaymentGateway implements PaymentGateway {

    private static final Logger log = LoggerFactory.getLogger(MockPaymentGateway.class);

    @Override
    public PaymentResponse process(PaymentGatewayRequest request) {
        String transactionId = "MOCK-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        BigDecimal amount = request.amount();
        log.info("Pago simulado {} por S/ {} (orden {}) aprobado. Txn: {}",
                request.paymentMethod(), amount, request.orderNumber(), transactionId);
        return new PaymentResponse(
                request.orderNumber(),
                request.paymentMethod(),
                PaymentStatus.APPROVED,
                transactionId,
                amount,
                "Pago aprobado (simulado)");
    }
}
