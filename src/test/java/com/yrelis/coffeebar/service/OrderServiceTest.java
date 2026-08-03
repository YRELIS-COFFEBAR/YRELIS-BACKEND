package com.yrelis.coffeebar.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.yrelis.coffeebar.dto.CreateOrderRequest;
import com.yrelis.coffeebar.dto.OrderItemRequest;
import com.yrelis.coffeebar.dto.OrderResponse;
import com.yrelis.coffeebar.dto.PaymentRequest;
import com.yrelis.coffeebar.dto.PaymentResponse;
import com.yrelis.coffeebar.entity.Category;
import com.yrelis.coffeebar.entity.CustomerOrder;
import com.yrelis.coffeebar.entity.Product;
import com.yrelis.coffeebar.enums.OrderStatus;
import com.yrelis.coffeebar.enums.PaymentMethod;
import com.yrelis.coffeebar.enums.PaymentStatus;
import com.yrelis.coffeebar.exception.InvalidOrderStateException;
import com.yrelis.coffeebar.exception.ResourceNotFoundException;
import com.yrelis.coffeebar.repository.CustomerOrderRepository;
import com.yrelis.coffeebar.repository.PaymentResultRepository;
import com.yrelis.coffeebar.repository.ProductRepository;

class OrderServiceTest {

    private CustomerOrderRepository orderRepository;
    private ProductRepository productRepository;
    private PaymentResultRepository paymentResultRepository;
    private PaymentGateway paymentGateway;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderRepository = mock(CustomerOrderRepository.class);
        productRepository = mock(ProductRepository.class);
        paymentResultRepository = mock(PaymentResultRepository.class);
        paymentGateway = mock(PaymentGateway.class);
        orderService = new OrderService(orderRepository, productRepository, paymentResultRepository, paymentGateway);
    }

    private Product product(String code, String name, BigDecimal price) {
        Product product = new Product();
        product.setId(1L);
        product.setCode(code);
        product.setName(name);
        product.setPrice(price);
        product.setCategory(new Category());
        return product;
    }

    @Test
    void createOrderComputesSubtotalWithAddons() {
        when(productRepository.findByCode("cafe")).thenReturn(Optional.of(product("cafe", "Café", BigDecimal.TEN)));
        when(orderRepository.findAll()).thenReturn(List.of());
        when(orderRepository.save(any(CustomerOrder.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CreateOrderRequest request = new CreateOrderRequest(
                "Cliente",
                PaymentMethod.YAPE,
                List.of(new OrderItemRequest("cafe", 2, "Leche", new BigDecimal("1"))));

        OrderResponse response = orderService.createOrder(request);

        assertThat(response.orderNumber()).isEqualTo(100);
        assertThat(response.subtotal()).isEqualByComparingTo("22.00");
        assertThat(response.total()).isEqualByComparingTo("22.00");
        assertThat(response.status()).isEqualTo(OrderStatus.PENDING_PAYMENT);
        assertThat(response.items()).hasSize(1);
        assertThat(response.items().get(0).lineTotal()).isEqualByComparingTo("22.00");
    }

    @Test
    void createOrderThrowsWhenProductNotFound() {
        when(productRepository.findByCode("no-existe")).thenReturn(Optional.empty());
        CreateOrderRequest request = new CreateOrderRequest(
                "Cliente",
                PaymentMethod.PLIN,
                List.of(new OrderItemRequest("no-existe", 1, null, null)));

        assertThatThrownBy(() -> orderService.createOrder(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("no-existe");
    }

    @Test
    void payOrderApprovesAndMarksOrderPaid() {
        Category category = new Category();
        Product product = product("cafe", "Café", BigDecimal.TEN);
        when(productRepository.findByCode("cafe")).thenReturn(Optional.of(product));
        when(orderRepository.findAll()).thenReturn(List.of());

        CustomerOrder[] saved = new CustomerOrder[1];
        when(orderRepository.save(any(CustomerOrder.class))).thenAnswer(invocation -> {
            saved[0] = invocation.getArgument(0);
            return saved[0];
        });
        when(orderRepository.findByOrderNumber(100)).thenAnswer(invocation -> Optional.of(saved[0]));
        when(paymentGateway.process(any())).thenReturn(new PaymentResponse(
                100, PaymentMethod.VISA, PaymentStatus.APPROVED, "TXN-1", new BigDecimal("10.00"), "OK"));

        orderService.createOrder(new CreateOrderRequest(
                "Cliente", PaymentMethod.VISA, List.of(new OrderItemRequest("cafe", 1, null, null))));

        PaymentResponse payment = orderService.payOrder(100, new PaymentRequest(PaymentMethod.VISA));

        assertThat(payment.isApproved()).isTrue();
        assertThat(saved[0].getStatus()).isEqualTo(OrderStatus.PAID);
        assertThat(saved[0].getPaymentStatus()).isEqualTo(PaymentStatus.APPROVED);
        assertThat(saved[0].getTransactionId()).isEqualTo("TXN-1");
        verify(paymentResultRepository).save(any());
    }

    @Test
    void payOrderRejectedCancelsOrder() {
        Category category = new Category();
        Product product = product("cafe", "Café", BigDecimal.TEN);
        when(productRepository.findByCode("cafe")).thenReturn(Optional.of(product));
        when(orderRepository.findAll()).thenReturn(List.of());

        CustomerOrder[] saved = new CustomerOrder[1];
        when(orderRepository.save(any(CustomerOrder.class))).thenAnswer(invocation -> {
            saved[0] = invocation.getArgument(0);
            return saved[0];
        });
        when(orderRepository.findByOrderNumber(100)).thenAnswer(invocation -> Optional.of(saved[0]));
        when(paymentGateway.process(any())).thenReturn(new PaymentResponse(
                100, PaymentMethod.PLIN, PaymentStatus.REJECTED, "TXN-2", new BigDecimal("10.00"), "Rechazado"));

        orderService.createOrder(new CreateOrderRequest(
                "Cliente", PaymentMethod.PLIN, List.of(new OrderItemRequest("cafe", 1, null, null))));

        PaymentResponse payment = orderService.payOrder(100, new PaymentRequest(PaymentMethod.PLIN));

        assertThat(payment.isApproved()).isFalse();
        assertThat(saved[0].getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void payOrderThrowsWhenOrderAlreadyPaid() {
        Category category = new Category();
        Product product = product("cafe", "Café", BigDecimal.TEN);
        when(productRepository.findByCode("cafe")).thenReturn(Optional.of(product));
        when(orderRepository.findAll()).thenReturn(List.of());

        CustomerOrder[] saved = new CustomerOrder[1];
        when(orderRepository.save(any(CustomerOrder.class))).thenAnswer(invocation -> {
            saved[0] = invocation.getArgument(0);
            return saved[0];
        });
        when(orderRepository.findByOrderNumber(100)).thenAnswer(invocation -> Optional.of(saved[0]));
        when(paymentGateway.process(any())).thenReturn(new PaymentResponse(
                100, PaymentMethod.YAPE, PaymentStatus.APPROVED, "TXN-3", new BigDecimal("10.00"), "OK"));

        orderService.createOrder(new CreateOrderRequest(
                "Cliente", PaymentMethod.YAPE, List.of(new OrderItemRequest("cafe", 1, null, null))));
        orderService.payOrder(100, new PaymentRequest(PaymentMethod.YAPE));

        assertThatThrownBy(() -> orderService.payOrder(100, new PaymentRequest(PaymentMethod.YAPE)))
                .isInstanceOf(InvalidOrderStateException.class);
    }

    @Test
    void getOrderThrowsWhenMissing() {
        when(orderRepository.findByOrderNumber(999)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> orderService.getOrder(999))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateStatusChangesOrderState() {
        Category category = new Category();
        Product product = product("cafe", "Café", BigDecimal.TEN);
        when(productRepository.findByCode("cafe")).thenReturn(Optional.of(product));
        when(orderRepository.findAll()).thenReturn(List.of());

        CustomerOrder[] saved = new CustomerOrder[1];
        when(orderRepository.save(any(CustomerOrder.class))).thenAnswer(invocation -> {
            saved[0] = invocation.getArgument(0);
            return saved[0];
        });
        when(orderRepository.findByOrderNumber(100)).thenAnswer(invocation -> Optional.of(saved[0]));

        orderService.createOrder(new CreateOrderRequest(
                "Cliente", PaymentMethod.VISA, List.of(new OrderItemRequest("cafe", 1, null, null))));

        OrderResponse response = orderService.updateStatus(100, OrderStatus.READY);

        assertThat(response.status()).isEqualTo(OrderStatus.READY);
    }
}
