package com.yrelis.coffeebar.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.yrelis.coffeebar.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findAllByOrderByNameAsc();

    Category findByCode(String code);
}
