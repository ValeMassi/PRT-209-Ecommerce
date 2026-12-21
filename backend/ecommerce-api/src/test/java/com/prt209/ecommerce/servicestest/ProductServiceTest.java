
package com.prt209.ecommerce.servicestest;

import com.prt209.ecommerce.entity.Product;
import com.prt209.ecommerce.repository.ProductRepository;
import com.prt209.ecommerce.service.ProductService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product product;

    @BeforeEach
    void setUp() {

        product = new Product();
        product.setId(1L);
        product.setName("Test Product");
        product.setDescription("Product for unit testing");
        product.setPrice(new BigDecimal("100000"));
        product.setStock(50);
        product.setActive(true);
    }

    @Test
    void getAllProducts_shouldReturnAllProducts() {

        when(productRepository.findAll())
                .thenReturn(List.of(product));

        List<Product> result = productService.getAllProducts();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test Product", result.get(0).getName());

        verify(productRepository).findAll();
    }

    @Test
    void searchProducts_shouldReturnProductsMatchingFilters() {

        when(productRepository.findAll(
                any(Specification.class)))
                .thenReturn(List.of(product));

        List<Product> result = productService.searchProducts(
                "Test",
                new BigDecimal("50000"),
                new BigDecimal("150000"),
                true,
                true
        );

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test Product", result.get(0).getName());

        verify(productRepository).findAll(
                any(Specification.class));
    }

    @Test
    void searchProducts_shouldReturnAllProducts_whenFiltersAreNull() {

        when(productRepository.findAll(
                any(Specification.class)))
                .thenReturn(List.of(product));

        List<Product> result = productService.searchProducts(
                null, null, null, null, null);

        assertEquals(1, result.size());

        verify(productRepository).findAll(
                any(Specification.class));
    }

    @Test
    void getProductById_shouldReturnProduct_whenProductExists() {

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        Optional<Product> result = productService.getProductById(1L);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
        assertEquals("Test Product", result.get().getName());

        verify(productRepository).findById(1L);
    }

    @Test
    void getProductById_shouldReturnEmpty_whenProductDoesNotExist() {

        when(productRepository.findById(99L))
                .thenReturn(Optional.empty());

        Optional<Product> result = productService.getProductById(99L);

        assertTrue(result.isEmpty());

        verify(productRepository).findById(99L);
    }

    @Test
    void createProduct_shouldSaveAndReturnProduct() {

        when(productRepository.save(product))
                .thenReturn(product);

        Product result = productService.createProduct(product);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Test Product", result.getName());

        verify(productRepository).save(product);
    }

    @Test
    void updateProduct_shouldUpdateProduct_whenProductExists() {

        Product productDetails = new Product();
        productDetails.setName("Updated Product");
        productDetails.setDescription("Updated description");
        productDetails.setPrice(new BigDecimal("200000"));
        productDetails.setStock(75);
        productDetails.setActive(false);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        when(productRepository.save(product))
                .thenReturn(product);

        Optional<Product> result =
                productService.updateProduct(1L, productDetails);

        assertTrue(result.isPresent());
        assertEquals("Updated Product", result.get().getName());
        assertEquals("Updated description", result.get().getDescription());
        assertEquals(0, new BigDecimal("200000")
                .compareTo(result.get().getPrice()));
        assertEquals(75, result.get().getStock());
        assertFalse(result.get().getActive());

        verify(productRepository).findById(1L);
        verify(productRepository).save(product);
    }

    @Test
    void updateProduct_shouldReturnEmpty_whenProductDoesNotExist() {

        Product productDetails = new Product();
        productDetails.setName("Updated Product");

        when(productRepository.findById(99L))
                .thenReturn(Optional.empty());

        Optional<Product> result =
                productService.updateProduct(99L, productDetails);

        assertTrue(result.isEmpty());

        verify(productRepository).findById(99L);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void deleteProduct_shouldDeleteProduct_whenProductExists() {

        when(productRepository.existsById(1L))
                .thenReturn(true);

        boolean result = productService.deleteProduct(1L);

        assertTrue(result);

        verify(productRepository).existsById(1L);
        verify(productRepository).deleteById(1L);
    }

    @Test
    void deleteProduct_shouldReturnFalse_whenProductDoesNotExist() {

        when(productRepository.existsById(99L))
                .thenReturn(false);

        boolean result = productService.deleteProduct(99L);

        assertFalse(result);

        verify(productRepository).existsById(99L);
        verify(productRepository, never()).deleteById(anyLong());
    }
}
