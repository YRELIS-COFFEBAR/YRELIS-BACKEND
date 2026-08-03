package com.yrelis.coffeebar.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.yrelis.coffeebar.dto.CategoryDto;
import com.yrelis.coffeebar.service.ProductService;

/** Categorías del menú. */
@RestController
@RequestMapping("/api/categories")
@Tag(name = "Categorías", description = "Consulta de categorías del menú")
public class CategoryController {

    private final ProductService productService;

    public CategoryController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    @Operation(summary = "Lista todas las categorías del menú")
    public List<CategoryDto> listCategories() {
        return productService.listCategories();
    }
}
