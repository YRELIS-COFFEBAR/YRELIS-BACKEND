package com.yrelis.coffeebar.service;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import com.yrelis.coffeebar.config.IzipayProperties;
import com.yrelis.coffeebar.dto.PaymentGatewayRequest;
import com.yrelis.coffeebar.dto.PaymentResponse;
import com.yrelis.coffeebar.enums.PaymentStatus;
import com.yrelis.coffeebar.exception.PaymentProcessingException;

/**
 * Integración real con Izipay vía REST.
 *
 * <p>Se activa con {@code izipay.mock-enabled=false}. El endpoint y el contrato del
 * body dependen de la configuración del comercio; se exponen las credenciales
 * (usuario/contraseña) y la URL base vía configuración para poder ajustarlos.
 */
@Service
@ConditionalOnProperty(name = "izipay.mock-enabled", havingValue = "false")
public class IzipayPaymentGateway implements PaymentGateway {

    private static final Logger log = LoggerFactory.getLogger(IzipayPaymentGateway.class);

    private final RestClient restClient;

    public IzipayPaymentGateway(IzipayProperties properties) {
        String token = Base64.getEncoder().encodeToString(
                (properties.username() + ":" + properties.password()).getBytes(StandardCharsets.UTF_8));
        this.restClient = RestClient.builder()
                .baseUrl(properties.baseUrl())
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Basic " + token)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .requestFactory(new org.springframework.http.client.JdkClientHttpRequestFactory())
                .build();
    }

    @Override
    public PaymentResponse process(PaymentGatewayRequest request) {
        try {
            ResponseEntity<IzipayResponse> response = restClient.post()
                    .uri("/v1/transactions")
                    .body(new IzipayRequest(
                            request.orderNumber(),
                            request.customerName(),
                            request.paymentMethod().name(),
                            request.amount()))
                    .retrieve()
                    .toEntity(IzipayResponse.class);

            if (response.getStatusCode() == HttpStatus.OK || response.getStatusCode() == HttpStatus.CREATED) {
                IzipayResponse body = response.getBody();
                if (body != null && "APPROVED".equalsIgnoreCase(body.status())) {
                    return new PaymentResponse(
                            request.orderNumber(),
                            request.paymentMethod(),
                            PaymentStatus.APPROVED,
                            body.transactionId(),
                            request.amount(),
                            body.message());
                }
                return new PaymentResponse(
                        request.orderNumber(),
                        request.paymentMethod(),
                        PaymentStatus.REJECTED,
                        body == null ? null : body.transactionId(),
                        request.amount(),
                        body == null ? "Transacción rechazada" : body.message());
            }
            throw new PaymentProcessingException("Izipay respondió con " + response.getStatusCode());
        } catch (PaymentProcessingException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Error invocando Izipay para la orden {}", request.orderNumber(), ex);
            throw new PaymentProcessingException("No se pudo procesar el pago con Izipay: " + ex.getMessage(), ex);
        }
    }

    private record IzipayRequest(
            Integer orderNumber,
            String customerName,
            String paymentMethod,
            java.math.BigDecimal amount) {
    }

    private record IzipayResponse(
            String status,
            String transactionId,
            String message) {
    }
}
