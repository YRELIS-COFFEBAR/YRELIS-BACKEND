package com.yrelis.coffeebar.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.yrelis.coffeebar.entity.CustomerOrder;
import com.yrelis.coffeebar.enums.OrderStatus;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {

    Optional<CustomerOrder> findByOrderNumber(Integer orderNumber);

    List<CustomerOrder> findAllByOrderByCreatedAtDesc();

    List<CustomerOrder> findByStatus(OrderStatus status);

    boolean existsByOrderNumber(Integer orderNumber);
}
