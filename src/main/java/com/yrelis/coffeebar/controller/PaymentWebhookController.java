package com.yrelis.coffeebar.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Webhooks de confirmación enviados por Izipay. */
@RestController
@RequestMapping("/api/payments")
@Tag(name = "Pagos", description = "Webhooks y confirmaciones de Izipay")
public class PaymentWebhookController {

    @PostMapping("/notify")
    @Operation(summary = "Recibe la notificación de Izipay")
    public Map<String, String> notify(@RequestBody Map<String, Object> payload) {
        return Map.of("ack", "received");
    }
}
