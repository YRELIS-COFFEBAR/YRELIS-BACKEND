package com.yrelis.coffeebar.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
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

    // ================================================================
    // 🆕 NUEVOS ENDPOINTS PARA EL MESERO
    // ================================================================

    @GetMapping("/active")
    @Operation(summary = "Lista los pedidos activos para el mesero")
    public List<OrderResponse> getActiveOrders() {
        return orderService.getActiveOrders();
    }

    @PatchMapping("/{orderNumber}/complete")
    @Operation(summary = "Marca el pedido como completado/entregado")
    public OrderResponse completeOrder(@PathVariable Integer orderNumber) {
        return orderService.completeOrder(orderNumber);
    }

    @PatchMapping("/{orderNumber}/start-preparing")
    @Operation(summary = "Marca el pedido como en preparación")
    public OrderResponse startPreparing(@PathVariable Integer orderNumber) {
        return orderService.startPreparing(orderNumber);
    }

    @PatchMapping("/{orderNumber}/ready")
    @Operation(summary = "Marca el pedido como listo para servir")
    public OrderResponse markReady(@PathVariable Integer orderNumber) {
        return orderService.markReady(orderNumber);
    }

    @GetMapping("/stats/daily")
    @Operation(summary = "Estadísticas del día para el mesero")
    public Map<String, Object> getDailyStats() {
        return orderService.getDailyStats();
    }

    @PatchMapping("/{orderNumber}/cancel")
    @Operation(summary = "Cancela un pedido")
    public OrderResponse cancelOrder(
            @PathVariable Integer orderNumber,
            @RequestBody(required = false) Map<String, String> request) {
        String reason = request != null ? request.get("reason") : null;
        return orderService.cancelOrder(orderNumber, reason);
    }

    @GetMapping("/table/{tableNumber}")
    @Operation(summary = "Obtiene pedidos por número de mesa")
    public List<OrderResponse> getOrdersByTable(@PathVariable Integer tableNumber) {
        return orderService.getOrdersByTable(tableNumber);
    }
}