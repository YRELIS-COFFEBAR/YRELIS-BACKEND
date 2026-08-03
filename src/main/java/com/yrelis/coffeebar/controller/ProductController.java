package com.yrelis.coffeebar.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.yrelis.coffeebar.dto.ProductDto;
import com.yrelis.coffeebar.service.ProductService;

/** Catálogo de productos. */
@RestController
@RequestMapping("/api/products")
@Tag(name = "Productos", description = "Consulta de productos del menú")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    @Operation(summary = "Lista los productos activos del menú")
    public List<ProductDto> listProducts() {
        return productService.listActiveProducts();
    }

    @GetMapping("/category/{categoryCode}")
    @Operation(summary = "Lista los productos activos de una categoría")
    public List<ProductDto> listByCategory(@PathVariable String categoryCode) {
        return productService.listActiveProductsByCategory(categoryCode);
    }

    @GetMapping("/{code}")
    @Operation(summary = "Obtiene un producto por su código")
    public ProductDto getByCode(@PathVariable String code) {
        return productService.getProductByCode(code);
    }
}
