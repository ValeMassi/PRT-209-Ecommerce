
package com.prt209.ecommerce.service;

import com.prt209.ecommerce.entity.Product;
import com.prt209.ecommerce.repository.ProductRepository;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Get all products
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Search products using optional filters
    public List<Product> searchProducts(
            String name,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean active,
            Boolean inStock) {

        Specification<Product> specification = (root, query, cb) -> cb.conjunction();

        if (name != null && !name.isBlank()) {
            specification = specification.and((root, query, cb) ->
                    cb.like(
                            cb.lower(root.get("name")),
                            "%" + name.trim().toLowerCase() + "%"
                    ));
        }

        if (minPrice != null) {
            specification = specification.and((root, query, cb) ->
                    cb.greaterThanOrEqualTo(root.get("price"), minPrice));
        }

        if (maxPrice != null) {
            specification = specification.and((root, query, cb) ->
                    cb.lessThanOrEqualTo(root.get("price"), maxPrice));
        }

        if (active != null) {
            specification = specification.and((root, query, cb) ->
                    cb.equal(root.get("active"), active));
        }

        if (inStock != null) {
            specification = specification.and((root, query, cb) ->
                    inStock
                            ? cb.greaterThan(root.get("stock"), 0)
                            : cb.lessThanOrEqualTo(root.get("stock"), 0));
        }

        return productRepository.findAll(specification);
    }

    // Get product by ID
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    // Create product
    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    // Update product
    public Optional<Product> updateProduct(Long id, Product productDetails) {
        return productRepository.findById(id)
                .map(existingProduct -> {
                    existingProduct.setName(productDetails.getName());
                    existingProduct.setDescription(productDetails.getDescription());
                    existingProduct.setPrice(productDetails.getPrice());
                    existingProduct.setStock(productDetails.getStock());
                    existingProduct.setActive(productDetails.getActive());

                    return productRepository.save(existingProduct);
                });
    }

    // Delete product
    public boolean deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            return false;
        }

        productRepository.deleteById(id);
        return true;
    }
}
