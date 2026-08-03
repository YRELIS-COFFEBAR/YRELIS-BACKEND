package com.yrelis.coffeebar.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.yrelis.coffeebar.entity.PaymentResult;

public interface PaymentResultRepository extends JpaRepository<PaymentResult, Long> {
}
