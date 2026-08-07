package com.yrelis.coffeebar.service;

import com.yrelis.coffeebar.entity.CustomerOrder;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class WebSocketService {

    private final SimpMessagingTemplate messagingTemplate;

    public WebSocketService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void notifyNewOrder(CustomerOrder order) {
        messagingTemplate.convertAndSend("/topic/new_order", order);
        System.out.println("📢 WebSocket: Nuevo pedido #" + order.getOrderNumber());
    }

    public void notifyOrderUpdate(CustomerOrder order) {
        Map<String, Object> update = new HashMap<>();
        update.put("orderId", order.getId());
        update.put("orderNumber", order.getOrderNumber());
        update.put("status", order.getStatus().name());
        update.put("order", order);

        messagingTemplate.convertAndSend("/topic/order_updated", update);
        System.out.println("📢 WebSocket: Pedido #" + order.getOrderNumber() + " actualizado a " + order.getStatus());
    }
}