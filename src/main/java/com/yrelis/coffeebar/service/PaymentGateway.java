package com.yrelis.coffeebar.service;

import com.yrelis.coffeebar.dto.PaymentGatewayRequest;
import com.yrelis.coffeebar.dto.PaymentResponse;

/**
 * Puerta de acceso a la pasarela de pagos.
 *
 * <p>Dos implementaciones:
 * <ul>
 *   <li>{@link MockPaymentGateway}: simula el terminal POS y los QR (por defecto).</li>
 *   <li>{@link IzipayPaymentGateway}: API real de Izipay (activada con
 *       {@code izipay.mock-enabled=false}).</li>
 * </ul>
 */
public interface PaymentGateway {

    PaymentResponse process(PaymentGatewayRequest request);
}
