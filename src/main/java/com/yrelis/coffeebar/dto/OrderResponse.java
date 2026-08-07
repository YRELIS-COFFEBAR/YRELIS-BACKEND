package com.yrelis.coffeebar.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.yrelis.coffeebar.entity.CustomerOrder;
import com.yrelis.coffeebar.entity.OrderItem;
import com.yrelis.coffeebar.enums.OrderStatus;
import com.yrelis.coffeebar.enums.PaymentMethod;
import com.yrelis.coffeebar.enums.PaymentStatus;

/** Pedido tal como se expone al frontend. */
public record OrderResponse(
        Long id,
        Integer orderNumber,
        String customerName,
        Integer tableNumber, // 🆕 NUEVO
        PaymentMethod paymentMethod,
        OrderStatus status,
        PaymentStatus paymentStatus,
        String transactionId,
        BigDecimal subtotal,
        BigDecimal total,
        LocalDateTime createdAt,
        List<Item> items) {

    public record Item(
            String productId,      // 🆕 NUEVO
            String productName,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal lineTotal,
            String addonName,
            BigDecimal addonPrice) {
    }

    public static OrderResponse from(CustomerOrder order) {
        List<Item> items = order.getItems().stream()
                .map(OrderResponse::toItem)
                .toList();
        return new OrderResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getCustomerName(),
                order.getTableNumber(), // 🆕
                order.getPaymentMethod(),
                order.getStatus(),
                order.getPaymentStatus(),
                order.getTransactionId(),
                order.getSubtotal(),
                order.getTotal(),
                order.getCreatedAt(),
                items);
    }

    private static Item toItem(OrderItem it) {
        return new Item(
                it.getProductId() != null ? it.getProductId() : "unknown",
                it.getProductName(),
                it.getQuantity(),
                it.getUnitPrice(),
                it.getLineTotal(),
                it.getAddonName(),
                it.getAddonPrice());
    }
}