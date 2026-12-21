
package com.prt209.ecommerce.service;

import com.prt209.ecommerce.dto.InventoryMovementRequest;
import com.prt209.ecommerce.entity.InventoryMovement;
import com.prt209.ecommerce.entity.InventoryMovementType;
import com.prt209.ecommerce.entity.Product;
import com.prt209.ecommerce.repository.InventoryMovementRepository;
import com.prt209.ecommerce.repository.ProductRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {

    private final ProductRepository productRepository;
    private final InventoryMovementRepository inventoryMovementRepository;

    public InventoryService(
            ProductRepository productRepository,
            InventoryMovementRepository inventoryMovementRepository) {

        this.productRepository = productRepository;
        this.inventoryMovementRepository = inventoryMovementRepository;
    }

    @Transactional
    public InventoryMovement registerMovement(InventoryMovementRequest request) {

        if (request == null) {
            throw new IllegalArgumentException("Movement request is required.");
        }

        if (request.getProductId() == null || request.getProductId() <= 0) {
            throw new IllegalArgumentException("A valid product ID is required.");
        }

        if (request.getMovementType() == null) {
            throw new IllegalArgumentException("Movement type is required.");
        }

        if (request.getQuantity() == null || request.getQuantity() == 0) {
            throw new IllegalArgumentException("Quantity cannot be zero.");
        }

        if (request.getMovementType() != InventoryMovementType.ADJUSTMENT
                && request.getQuantity() < 0) {
            throw new IllegalArgumentException(
                    "Quantity must be positive for entries and exits.");
        }

        // Retrieve the product using a pessimistic write lock.
        Product product = productRepository.findByIdForUpdate(request.getProductId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Product not found."));

        int previousStock = product.getStock();
        int quantity = request.getQuantity();
        int newStock;

        switch (request.getMovementType()) {

            case ENTRY:
                newStock = Math.addExact(previousStock, quantity);
                break;

            case EXIT:
                if (quantity > previousStock) {
                    throw new IllegalArgumentException(
                            "Insufficient stock for this operation.");
                }
                newStock = previousStock - quantity;
                break;

            case ADJUSTMENT:
                newStock = Math.addExact(previousStock, quantity);
                if (newStock < 0) {
                    throw new IllegalArgumentException(
                            "Stock cannot be negative.");
                }
                break;

            default:
                throw new IllegalArgumentException("Invalid movement type.");
        }

        product.setStock(newStock);
        productRepository.save(product);

        InventoryMovement movement = new InventoryMovement();
        movement.setProduct(product);
        movement.setMovementType(request.getMovementType());
        movement.setQuantity(quantity);
        movement.setPreviousStock(previousStock);
        movement.setNewStock(newStock);
        movement.setReason(request.getReason());

        return inventoryMovementRepository.save(movement);
    }
}
