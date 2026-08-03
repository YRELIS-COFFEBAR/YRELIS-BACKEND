package com.yrelis.coffeebar.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import com.yrelis.coffeebar.dto.PaymentGatewayRequest;
import com.yrelis.coffeebar.dto.PaymentResponse;
import com.yrelis.coffeebar.enums.PaymentMethod;
import com.yrelis.coffeebar.enums.PaymentStatus;

class MockPaymentGatewayTest {

    private final MockPaymentGateway gateway = new MockPaymentGateway();

    @Test
    void approvesAnyMethodWithTransactionId() {
        for (PaymentMethod method : PaymentMethod.values()) {
            PaymentResponse response = gateway.process(new PaymentGatewayRequest(
                    100, "Cliente", method, new BigDecimal("25.00")));
            assertThat(response.isApproved()).isTrue();
            assertThat(response.status()).isEqualTo(PaymentStatus.APPROVED);
            assertThat(response.transactionId()).startsWith("MOCK-");
            assertThat(response.orderNumber()).isEqualTo(100);
            assertThat(response.amount()).isEqualByComparingTo("25.00");
        }
    }
}
