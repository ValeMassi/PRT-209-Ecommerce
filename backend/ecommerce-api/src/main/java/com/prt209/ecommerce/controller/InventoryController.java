
package com.prt209.ecommerce.controller;

import com.prt209.ecommerce.dto.InventoryMovementRequest;
import com.prt209.ecommerce.entity.InventoryMovement;
import com.prt209.ecommerce.repository.InventoryMovementRepository;
import com.prt209.ecommerce.service.InventoryService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;
    private final InventoryMovementRepository inventoryMovementRepository;

    public InventoryController(
            InventoryService inventoryService,
            InventoryMovementRepository inventoryMovementRepository) {

        this.inventoryService = inventoryService;
        this.inventoryMovementRepository = inventoryMovementRepository;
    }

    @PostMapping("/movements")
    public ResponseEntity<InventoryMovement> registerMovement(
            @RequestBody InventoryMovementRequest request) {

        InventoryMovement movement =
                inventoryService.registerMovement(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(movement);
    }

    @GetMapping("/movements")
    public ResponseEntity<List<InventoryMovement>> getAllMovements() {

        return ResponseEntity.ok(inventoryMovementRepository.findAll());
    }

    @GetMapping("/products/{productId}/movements")
    public ResponseEntity<List<InventoryMovement>> getProductMovements(
            @PathVariable Long productId) {

        return ResponseEntity.ok(
                inventoryMovementRepository
                        .findByProductIdOrderByCreatedAtDesc(productId));
    }
}
