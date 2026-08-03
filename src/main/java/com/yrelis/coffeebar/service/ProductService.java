package com.yrelis.coffeebar.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.yrelis.coffeebar.dto.CategoryDto;
import com.yrelis.coffeebar.dto.ProductDto;
import com.yrelis.coffeebar.entity.Category;
import com.yrelis.coffeebar.entity.Product;
import com.yrelis.coffeebar.exception.ResourceNotFoundException;
import com.yrelis.coffeebar.repository.CategoryRepository;
import com.yrelis.coffeebar.repository.ProductRepository;

/** Consulta del catálogo (categorías y productos). */
@Service
public class ProductService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public ProductService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> listCategories() {
        return categoryRepository.findAll().stream()
                .map(c -> new CategoryDto(c.getId(), c.getCode(), c.getName(), c.getImageUrl()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductDto> listActiveProducts() {
        return productRepository.findByActiveTrueOrderByNameAsc().stream()
                .map(ProductDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductDto> listActiveProductsByCategory(String categoryCode) {
        Category category = categoryRepository.findByCode(categoryCode);
        if (category == null) {
            throw new ResourceNotFoundException("Categoría no encontrada: " + categoryCode);
        }
        return productRepository.findByCategoryAndActiveTrue(category).stream()
                .map(ProductDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductDto getProductByCode(String code) {
        Product product = productRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + code));
        return ProductDto.from(product);
    }
}
