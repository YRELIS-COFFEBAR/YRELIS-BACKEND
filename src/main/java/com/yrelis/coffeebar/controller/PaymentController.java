package com.yrelis.coffeebar.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.yrelis.coffeebar.dto.PaymentRequest;
import com.yrelis.coffeebar.dto.PaymentResponse;
import com.yrelis.coffeebar.service.OrderService;

/** Pagos procesados contra el terminal POS / QR (Yape, Plin) o Izipay. */
@RestController
@RequestMapping("/api/orders")
@Tag(name = "Pagos", description = "Procesamiento de pagos de pedidos")
public class PaymentController {

    private final OrderService orderService;

    public PaymentController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/{orderNumber}/payments")
    @Operation(summary = "Procesa el pago de un pedido")
    public PaymentResponse pay(@PathVariable Integer orderNumber, @Valid @RequestBody PaymentRequest request) {
        return orderService.payOrder(orderNumber, request);
    }
}
