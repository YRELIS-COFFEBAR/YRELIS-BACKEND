package com.yrelis.coffeebar.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.yrelis.coffeebar.dto.CategoryDto;
import com.yrelis.coffeebar.dto.ProductDto;
import com.yrelis.coffeebar.entity.Category;
import com.yrelis.coffeebar.entity.Product;
import com.yrelis.coffeebar.exception.ResourceNotFoundException;
import com.yrelis.coffeebar.repository.CategoryRepository;
import com.yrelis.coffeebar.repository.ProductRepository;

class ProductServiceTest {

    private CategoryRepository categoryRepository;
    private ProductRepository productRepository;
    private ProductService productService;

    @BeforeEach
    void setUp() {
        categoryRepository = mock(CategoryRepository.class);
        productRepository = mock(ProductRepository.class);
        productService = new ProductService(categoryRepository, productRepository);
    }

    private Category category(String code, String name) {
        Category category = new Category();
        category.setId(1L);
        category.setCode(code);
        category.setName(name);
        return category;
    }

    private Product product(String code, String name) {
        Product product = new Product();
        product.setId(1L);
        product.setCode(code);
        product.setName(name);
        product.setPrice(BigDecimal.TEN);
        product.setActive(true);
        product.setCategory(category("cafes", "Cafés"));
        return product;
    }

    @Test
    void listCategoriesMapsToDtos() {
        when(categoryRepository.findAll()).thenReturn(List.of(category("cafes", "Cafés")));
        List<CategoryDto> result = productService.listCategories();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).code()).isEqualTo("cafes");
        assertThat(result.get(0).name()).isEqualTo("Cafés");
    }

    @Test
    void listActiveProductsMapsToDtos() {
        when(productRepository.findByActiveTrueOrderByNameAsc()).thenReturn(List.of(product("espresso", "Espresso")));
        List<ProductDto> result = productService.listActiveProducts();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).code()).isEqualTo("espresso");
        assertThat(result.get(0).price()).isEqualByComparingTo(BigDecimal.TEN);
        assertThat(result.get(0).categoryId()).isEqualTo(1L);
    }

    @Test
    void listByCategoryThrowsWhenCategoryMissing() {
        when(categoryRepository.findByCode("otro")).thenReturn(null);
        assertThatThrownBy(() -> productService.listActiveProductsByCategory("otro"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getProductByCodeReturnsDto() {
        when(productRepository.findByCode("espresso")).thenReturn(Optional.of(product("espresso", "Espresso")));
        ProductDto dto = productService.getProductByCode("espresso");
        assertThat(dto.name()).isEqualTo("Espresso");
    }

    @Test
    void getProductByCodeThrowsWhenMissing() {
        when(productRepository.findByCode("otro")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> productService.getProductByCode("otro"))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
