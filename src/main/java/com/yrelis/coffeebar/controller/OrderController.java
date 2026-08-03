package com.yrelis.coffeebar.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import com.yrelis.coffeebar.dto.CreateOrderRequest;
import com.yrelis.coffeebar.dto.OrderResponse;
import com.yrelis.coffeebar.dto.OrderSummaryResponse;
import com.yrelis.coffeebar.enums.OrderStatus;
import com.yrelis.coffeebar.service.OrderService;

/** Pedidos del restaurante. */
@RestController
@RequestMapping("/api/orders")
@Tag(name = "Pedidos", description = "Creación, consulta y avance de estado de pedidos")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registra un pedido desde la tablet")
    public OrderResponse createOrder(@Valid @RequestBody CreateOrderRequest request) {
        return orderService.createOrder(request);
    }

    @GetMapping
    @Operation(summary = "Lista todos los pedidos (más recientes primero)")
    public List<OrderSummaryResponse> listOrders(@RequestParam(required = false) OrderStatus status) {
        return orderService.listOrders();
    }

    @GetMapping("/{orderNumber}")
    @Operation(summary = "Obtiene un pedido por su número")
    public OrderResponse getOrder(@PathVariable Integer orderNumber) {
        return orderService.getOrder(orderNumber);
    }

    @PatchMapping("/{orderNumber}/status")
    @Operation(summary = "Cambia el estado del pedido (ej: PREPARING, READY, DELIVERED)")
    public OrderResponse updateStatus(
            @PathVariable Integer orderNumber,
            @RequestParam OrderStatus status) {
        return orderService.updateStatus(orderNumber, status);
    }
}
