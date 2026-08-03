package com.yrelis.coffeebar.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.yrelis.coffeebar.dto.CreateOrderRequest;
import com.yrelis.coffeebar.dto.OrderItemRequest;
import com.yrelis.coffeebar.dto.OrderResponse;
import com.yrelis.coffeebar.dto.OrderSummaryResponse;
import com.yrelis.coffeebar.dto.PaymentGatewayRequest;
import com.yrelis.coffeebar.dto.PaymentRequest;
import com.yrelis.coffeebar.dto.PaymentResponse;
import com.yrelis.coffeebar.entity.CustomerOrder;
import com.yrelis.coffeebar.entity.OrderItem;
import com.yrelis.coffeebar.entity.PaymentResult;
import com.yrelis.coffeebar.entity.Product;
import com.yrelis.coffeebar.enums.OrderStatus;
import com.yrelis.coffeebar.enums.PaymentStatus;
import com.yrelis.coffeebar.exception.InvalidOrderStateException;
import com.yrelis.coffeebar.exception.ResourceNotFoundException;
import com.yrelis.coffeebar.repository.CustomerOrderRepository;
import com.yrelis.coffeebar.repository.PaymentResultRepository;
import com.yrelis.coffeebar.repository.ProductRepository;

/** Ciclo de vida del pedido: creación, pago y avance de estado. */
@Service
public class OrderService {

    private static final List<OrderStatus> PAYABLE_STATES =
            List.of(OrderStatus.PENDING_PAYMENT);

    private final CustomerOrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final PaymentResultRepository paymentResultRepository;
    private final PaymentGateway paymentGateway;

    public OrderService(
            CustomerOrderRepository orderRepository,
            ProductRepository productRepository,
            PaymentResultRepository paymentResultRepository,
            PaymentGateway paymentGateway) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.paymentResultRepository = paymentResultRepository;
        this.paymentGateway = paymentGateway;
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        CustomerOrder order = new CustomerOrder();
        order.setCustomerName(request.customerName().trim());
        order.setPaymentMethod(request.paymentMethod());
        order.setStatus(OrderStatus.PENDING_PAYMENT);
        order.setPaymentStatus(PaymentStatus.PENDING);
        order.setCreatedAt(LocalDateTime.now());
        order.setOrderNumber(nextOrderNumber());

        BigDecimal subtotal = BigDecimal.ZERO;
        for (OrderItemRequest itemRequest : request.items()) {
            Product product = productRepository.findByCode(itemRequest.productId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Producto no encontrado: " + itemRequest.productId()));

            BigDecimal addon = itemRequest.effectiveAddonPrice();
            BigDecimal unitPrice = product.getPrice().add(addon);
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(itemRequest.quantity()));

            OrderItem item = new OrderItem();
            item.setProductName(product.getName());
            item.setQuantity(itemRequest.quantity());
            item.setUnitPrice(product.getPrice());
            item.setAddonName(itemRequest.addonName());
            item.setAddonPrice(addon.signum() == 0 ? null : addon);
            item.setLineTotal(lineTotal);
            order.addItem(item);

            subtotal = subtotal.add(lineTotal);
        }

        order.setSubtotal(subtotal);
        order.setTotal(subtotal);
        return OrderResponse.from(orderRepository.save(order));
    }

    @Transactional
    public PaymentResponse payOrder(Integer orderNumber, PaymentRequest request) {
        CustomerOrder order = findByOrderNumber(orderNumber);
        if (!PAYABLE_STATES.contains(order.getStatus())) {
            throw new InvalidOrderStateException(
                    "La orden " + orderNumber + " no está pendiente de pago (estado: " + order.getStatus() + ").");
        }

        PaymentResponse response = paymentGateway.process(new PaymentGatewayRequest(
                order.getOrderNumber(),
                order.getCustomerName(),
                request.paymentMethod(),
                order.getTotal()));

        order.setPaymentMethod(request.paymentMethod());
        order.setTransactionId(response.transactionId());
        order.setPaymentStatus(response.status());
        order.setStatus(response.isApproved() ? OrderStatus.PAID : OrderStatus.CANCELLED);
        orderRepository.save(order);

        savePaymentResult(order, response);
        return response;
    }

    @Transactional
    public OrderResponse updateStatus(Integer orderNumber, OrderStatus newStatus) {
        CustomerOrder order = findByOrderNumber(orderNumber);
        order.setStatus(newStatus);
        return OrderResponse.from(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Integer orderNumber) {
        return OrderResponse.from(findByOrderNumber(orderNumber));
    }

    @Transactional(readOnly = true)
    public List<OrderSummaryResponse> listOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(OrderSummaryResponse::from)
                .toList();
    }

    private CustomerOrder findByOrderNumber(Integer orderNumber) {
        return orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Orden no encontrada: " + orderNumber));
    }

    private void savePaymentResult(CustomerOrder order, PaymentResponse response) {
        PaymentResult result = new PaymentResult();
        result.setOrderNumber(order.getOrderNumber());
        result.setPaymentMethod(order.getPaymentMethod());
        result.setStatus(response.status());
        result.setTransactionId(response.transactionId());
        result.setAmount(response.amount());
        result.setMessage(response.message());
        result.setCreatedAt(LocalDateTime.now());
        paymentResultRepository.save(result);
    }

    private Integer nextOrderNumber() {
        return orderRepository.findAll().stream()
                .map(CustomerOrder::getOrderNumber)
                .max(Integer::compareTo)
                .map(n -> n + 1)
                .orElse(100);
    }
}
