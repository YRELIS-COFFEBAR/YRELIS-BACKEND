package com.yrelis.coffeebar.service;

import com.yrelis.coffeebar.dto.CreateOrderRequest;
import com.yrelis.coffeebar.dto.OrderItemRequest;
import com.yrelis.coffeebar.dto.OrderResponse;
import com.yrelis.coffeebar.dto.PaymentRequest;
import com.yrelis.coffeebar.dto.PaymentResponse;
import com.yrelis.coffeebar.entity.CustomerOrder;
import com.yrelis.coffeebar.entity.Product;
import com.yrelis.coffeebar.enums.OrderStatus;
import com.yrelis.coffeebar.enums.PaymentMethod;
import com.yrelis.coffeebar.enums.PaymentStatus;
import com.yrelis.coffeebar.exception.ResourceNotFoundException;
import com.yrelis.coffeebar.repository.CustomerOrderRepository;
import com.yrelis.coffeebar.repository.PaymentResultRepository;
import com.yrelis.coffeebar.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private CustomerOrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private PaymentResultRepository paymentResultRepository;

    @Mock
    private PaymentGateway paymentGateway;

    @Mock
    private WebSocketService webSocketService;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(
                orderRepository,
                productRepository,
                paymentResultRepository,
                paymentGateway,
                webSocketService
        );
    }

    @Test
    void createOrder_ShouldCreateOrderSuccessfully() {
        // Given
        String productCode = "P001";
        Product product = new Product();
        product.setCode(productCode);
        product.setName("Café Americano");
        product.setPrice(BigDecimal.valueOf(8.50));

        OrderItemRequest itemRequest = new OrderItemRequest(
                productCode,
                2,
                null,
                null
        );

        CreateOrderRequest request = new CreateOrderRequest(
                "Juan Pérez",
                PaymentMethod.YAPE,
                5,
                List.of(itemRequest)
        );

        CustomerOrder savedOrder = new CustomerOrder();
        savedOrder.setId(1L);
        savedOrder.setOrderNumber(100);
        savedOrder.setCustomerName("Juan Pérez");
        savedOrder.setPaymentMethod(PaymentMethod.YAPE);
        savedOrder.setStatus(OrderStatus.PENDING_PAYMENT);
        savedOrder.setPaymentStatus(PaymentStatus.PENDING);
        savedOrder.setTableNumber(5);

        when(productRepository.findByCode(productCode)).thenReturn(Optional.of(product));
        when(orderRepository.save(any(CustomerOrder.class))).thenReturn(savedOrder);
        when(orderRepository.findAll()).thenReturn(List.of());

        // When
        OrderResponse response = orderService.createOrder(request);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.customerName()).isEqualTo("Juan Pérez");
        assertThat(response.orderNumber()).isEqualTo(100);
        assertThat(response.tableNumber()).isEqualTo(5);

        verify(webSocketService).notifyNewOrder(any(CustomerOrder.class));
    }

    @Test
    void createOrder_ShouldThrowExceptionWhenProductNotFound() {
        // Given
        String productCode = "INVALIDO";
        OrderItemRequest itemRequest = new OrderItemRequest(
                productCode,
                1,
                null,
                null
        );

        CreateOrderRequest request = new CreateOrderRequest(
                "Juan Pérez",
                PaymentMethod.YAPE,
                5,
                List.of(itemRequest)
        );

        when(productRepository.findByCode(productCode)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> orderService.createOrder(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Producto no encontrado: " + productCode);
    }

    @Test
    void payOrder_ShouldProcessPaymentSuccessfully() {
        // Given
        Integer orderNumber = 100;
        CustomerOrder order = new CustomerOrder();
        order.setOrderNumber(orderNumber);
        order.setCustomerName("Juan Pérez");
        order.setStatus(OrderStatus.PENDING_PAYMENT);
        order.setPaymentStatus(PaymentStatus.PENDING);
        order.setTotal(BigDecimal.valueOf(17.00));

        PaymentRequest paymentRequest = new PaymentRequest(PaymentMethod.YAPE);

        // 🔥 CORREGIDO: Usar el constructor correcto de PaymentResponse
        // Asumiendo que PaymentResponse tiene: (orderNumber, paymentMethod, status, transactionId, amount, message)
        PaymentResponse paymentResponse = new PaymentResponse(
                orderNumber,                    // Integer orderNumber
                PaymentMethod.YAPE,             // PaymentMethod paymentMethod
                PaymentStatus.APPROVED,         // PaymentStatus status
                "TXN-123456",                   // String transactionId
                BigDecimal.valueOf(17.00),      // BigDecimal amount
                "Pago aprobado"                 // String message
        );

        when(orderRepository.findByOrderNumber(orderNumber)).thenReturn(Optional.of(order));
        when(paymentGateway.process(any())).thenReturn(paymentResponse);
        when(orderRepository.save(any(CustomerOrder.class))).thenReturn(order);

        // When
        PaymentResponse response = orderService.payOrder(orderNumber, paymentRequest);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.status()).isEqualTo(PaymentStatus.APPROVED);
        assertThat(response.transactionId()).isEqualTo("TXN-123456");

        verify(webSocketService).notifyOrderUpdate(any(CustomerOrder.class));
    }

    @Test
    void updateStatus_ShouldUpdateOrderStatus() {
        // Given
        Integer orderNumber = 100;
        CustomerOrder order = new CustomerOrder();
        order.setOrderNumber(orderNumber);
        order.setStatus(OrderStatus.PENDING_PAYMENT);

        when(orderRepository.findByOrderNumber(orderNumber)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(CustomerOrder.class))).thenReturn(order);

        // When
        OrderResponse response = orderService.updateStatus(orderNumber, OrderStatus.PREPARING);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.status()).isEqualTo(OrderStatus.PREPARING);

        verify(webSocketService).notifyOrderUpdate(any(CustomerOrder.class));
    }

    @Test
    void getOrder_ShouldReturnOrderWhenExists() {
        // Given
        Integer orderNumber = 100;
        CustomerOrder order = new CustomerOrder();
        order.setOrderNumber(orderNumber);
        order.setCustomerName("Juan Pérez");

        when(orderRepository.findByOrderNumber(orderNumber)).thenReturn(Optional.of(order));

        // When
        OrderResponse response = orderService.getOrder(orderNumber);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.orderNumber()).isEqualTo(orderNumber);
        assertThat(response.customerName()).isEqualTo("Juan Pérez");
    }

    @Test
    void getOrder_ShouldThrowExceptionWhenNotFound() {
        // Given
        Integer orderNumber = 999;

        when(orderRepository.findByOrderNumber(orderNumber)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> orderService.getOrder(orderNumber))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Orden no encontrada: " + orderNumber);
    }

    @Test
    void getActiveOrders_ShouldReturnActiveOrders() {
        // Given
        List<OrderStatus> activeStatuses = List.of(
                OrderStatus.PENDING_PAYMENT,
                OrderStatus.PAID,
                OrderStatus.PREPARING,
                OrderStatus.READY
        );

        CustomerOrder order1 = new CustomerOrder();
        order1.setOrderNumber(100);
        order1.setStatus(OrderStatus.PAID);

        CustomerOrder order2 = new CustomerOrder();
        order2.setOrderNumber(101);
        order2.setStatus(OrderStatus.PREPARING);

        when(orderRepository.findByStatusIn(activeStatuses)).thenReturn(List.of(order1, order2));

        // When
        List<OrderResponse> activeOrders = orderService.getActiveOrders();

        // Then
        assertThat(activeOrders).hasSize(2);
        assertThat(activeOrders.get(0).orderNumber()).isEqualTo(100);
        assertThat(activeOrders.get(1).orderNumber()).isEqualTo(101);
    }

    @Test
    void completeOrder_ShouldMarkOrderAsDelivered() {
        // Given
        Integer orderNumber = 100;
        CustomerOrder order = new CustomerOrder();
        order.setOrderNumber(orderNumber);
        order.setStatus(OrderStatus.READY);

        when(orderRepository.findByOrderNumber(orderNumber)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(CustomerOrder.class))).thenReturn(order);

        // When
        OrderResponse response = orderService.completeOrder(orderNumber);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.status()).isEqualTo(OrderStatus.DELIVERED);
        verify(webSocketService).notifyOrderUpdate(any(CustomerOrder.class));
    }

    @Test
    void getDailyStats_ShouldReturnStatistics() {
        // Given
        when(orderRepository.findByCreatedAtBetween(any(), any())).thenReturn(List.of());

        // When
        var stats = orderService.getDailyStats();

        // Then
        assertThat(stats).isNotNull();
        assertThat(stats.containsKey("totalPedidos")).isTrue();
        assertThat(stats.containsKey("totalVentas")).isTrue();
        assertThat(stats.containsKey("pedidosPendientes")).isTrue();
        assertThat(stats.containsKey("pedidosCompletados")).isTrue();
        assertThat(stats.containsKey("mesasActivas")).isTrue();
    }

    @Test
    void startPreparing_ShouldMarkOrderAsPreparing() {
        // Given
        Integer orderNumber = 100;
        CustomerOrder order = new CustomerOrder();
        order.setOrderNumber(orderNumber);
        order.setStatus(OrderStatus.PAID);

        when(orderRepository.findByOrderNumber(orderNumber)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(CustomerOrder.class))).thenReturn(order);

        // When
        OrderResponse response = orderService.startPreparing(orderNumber);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.status()).isEqualTo(OrderStatus.PREPARING);
        verify(webSocketService).notifyOrderUpdate(any(CustomerOrder.class));
    }

    @Test
    void markReady_ShouldMarkOrderAsReady() {
        // Given
        Integer orderNumber = 100;
        CustomerOrder order = new CustomerOrder();
        order.setOrderNumber(orderNumber);
        order.setStatus(OrderStatus.PREPARING);

        when(orderRepository.findByOrderNumber(orderNumber)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(CustomerOrder.class))).thenReturn(order);

        // When
        OrderResponse response = orderService.markReady(orderNumber);

        // Then
        assertThat(response).isNotNull();
        assertThat(response.status()).isEqualTo(OrderStatus.READY);
        verify(webSocketService).notifyOrderUpdate(any(CustomerOrder.class));
    }

    @Test
    void cancelOrder_ShouldMarkOrderAsCancelled() {
        // Given
        Integer orderNumber = 100;
        CustomerOrder order = new CustomerOrder();
        order.setOrderNumber(orderNumber);
        order.setStatus(OrderStatus.PENDING_PAYMENT);

        when(orderRepository.findByOrderNumber(orderNumber)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(CustomerOrder.class))).thenReturn(order);

        // When
        OrderResponse response = orderService.cancelOrder(orderNumber, "Cliente no llegó");

        // Then
        assertThat(response).isNotNull();
        assertThat(response.status()).isEqualTo(OrderStatus.CANCELLED);
        verify(webSocketService).notifyOrderUpdate(any(CustomerOrder.class));
    }
}