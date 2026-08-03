package com.yrelis.coffeebar.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.yrelis.coffeebar.entity.Category;
import com.yrelis.coffeebar.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByActiveTrueOrderByNameAsc();

    List<Product> findByCategoryAndActiveTrue(Category category);

    Optional<Product> findByCode(String code);

    boolean existsByName(String name);
}
