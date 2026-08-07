package com.yrelis.coffeebar.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.yrelis.coffeebar.entity.CustomerOrder;
import com.yrelis.coffeebar.enums.OrderStatus;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {

    Optional<CustomerOrder> findByOrderNumber(Integer orderNumber);

    List<CustomerOrder> findAllByOrderByCreatedAtDesc();

    List<CustomerOrder> findByStatus(OrderStatus status);

    boolean existsByOrderNumber(Integer orderNumber);

    // 🆕 NUEVOS MÉTODOS
    List<CustomerOrder> findByStatusIn(List<OrderStatus> statuses);

    List<CustomerOrder> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    List<CustomerOrder> findByTableNumber(Integer tableNumber);

    @Query("SELECT o FROM CustomerOrder o WHERE o.status IN :statuses ORDER BY o.createdAt DESC")
    List<CustomerOrder> findActiveOrders(@Param("statuses") List<OrderStatus> statuses);
}