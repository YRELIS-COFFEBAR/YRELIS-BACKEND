package com.yrelis.coffeebar.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuración de la integración con Izipay.
 *
 * <p>Con {@code mock-enabled=true} (por defecto) el sistema simula el terminal POS
 * (tarjeta) y los códigos QR (Yape/Plin), permitiendo probar el flujo completo sin
 * credenciales. Con {@code mock-enabled=false} se usa la API real de Izipay.
 */
@ConfigurationProperties(prefix = "izipay")
public record IzipayProperties(
        boolean mockEnabled,
        String baseUrl,
        String username,
        String password,
        String merchantCode,
        String notifyUrl) {

    public IzipayProperties {
        if (baseUrl == null) {
            baseUrl = "https://sandbox-api.izipay.pe";
        }
        if (notifyUrl == null) {
            notifyUrl = "http://localhost:8080/api/payments/notify";
        }
    }
}
