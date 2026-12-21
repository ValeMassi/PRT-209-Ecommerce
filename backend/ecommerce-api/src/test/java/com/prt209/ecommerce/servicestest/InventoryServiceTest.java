
package com.prt209.ecommerce.servicestest;

import com.prt209.ecommerce.dto.InventoryMovementRequest;
import com.prt209.ecommerce.entity.InventoryMovement;
import com.prt209.ecommerce.entity.InventoryMovementType;
import com.prt209.ecommerce.entity.Product;
import com.prt209.ecommerce.repository.InventoryMovementRepository;
import com.prt209.ecommerce.repository.ProductRepository;
import com.prt209.ecommerce.service.InventoryService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private InventoryMovementRepository inventoryMovementRepository;

    @InjectMocks
    private InventoryService inventoryService;

    private Product product;

    @BeforeEach
    void setUp() {
        product = new Product();
        product.setId(1L);
        product.setName("Test Product");
        product.setStock(100);
        product.setActive(true);
    }

    @Test
    void registerMovement_shouldIncreaseStock_whenEntryIsRegistered() {

        InventoryMovementRequest request = createRequest(
                InventoryMovementType.ENTRY, 50);

        when(productRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(product));

        when(inventoryMovementRepository.save(any(InventoryMovement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        InventoryMovement result = inventoryService.registerMovement(request);

        assertEquals(150, product.getStock());
        assertNotNull(result);

        verify(productRepository).save(product);
        verify(inventoryMovementRepository).save(any(InventoryMovement.class));
    }

    @Test
    void registerMovement_shouldDecreaseStock_whenExitIsRegistered() {

        InventoryMovementRequest request = createRequest(
                InventoryMovementType.EXIT, 30);

        when(productRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(product));

        when(inventoryMovementRepository.save(any(InventoryMovement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        InventoryMovement result = inventoryService.registerMovement(request);

        assertEquals(70, product.getStock());
        assertNotNull(result);

        verify(productRepository).save(product);
        verify(inventoryMovementRepository).save(any(InventoryMovement.class));
    }

    @Test
    void registerMovement_shouldApplyPositiveAdjustment() {

        InventoryMovementRequest request = createRequest(
                InventoryMovementType.ADJUSTMENT, 20);

        when(productRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(product));

        when(inventoryMovementRepository.save(any(InventoryMovement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        inventoryService.registerMovement(request);

        assertEquals(120, product.getStock());
        verify(productRepository).save(product);
    }

    @Test
    void registerMovement_shouldApplyNegativeAdjustment() {

        InventoryMovementRequest request = createRequest(
                InventoryMovementType.ADJUSTMENT, -40);

        when(productRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(product));

        when(inventoryMovementRepository.save(any(InventoryMovement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        inventoryService.registerMovement(request);

        assertEquals(60, product.getStock());
        verify(productRepository).save(product);
    }

    @Test
    void registerMovement_shouldThrowException_whenExitExceedsStock() {

        InventoryMovementRequest request = createRequest(
                InventoryMovementType.EXIT, 150);

        when(productRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(product));

        assertThrows(
                IllegalArgumentException.class,
                () -> inventoryService.registerMovement(request)
        );

        assertEquals(100, product.getStock());

        verify(productRepository, never()).save(any(Product.class));
        verify(inventoryMovementRepository, never())
                .save(any(InventoryMovement.class));
    }

    @Test
    void registerMovement_shouldThrowException_whenAdjustmentProducesNegativeStock() {

        InventoryMovementRequest request = createRequest(
                InventoryMovementType.ADJUSTMENT, -150);

        when(productRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(product));

        assertThrows(
                IllegalArgumentException.class,
                () -> inventoryService.registerMovement(request)
        );

        assertEquals(100, product.getStock());

        verify(productRepository, never()).save(any(Product.class));
        verify(inventoryMovementRepository, never())
                .save(any(InventoryMovement.class));
    }

    @Test
    void registerMovement_shouldThrowException_whenProductDoesNotExist() {

        InventoryMovementRequest request = createRequest(
                InventoryMovementType.ENTRY, 10);

        when(productRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> inventoryService.registerMovement(request)
        );

        verify(productRepository, never()).save(any(Product.class));
        verify(inventoryMovementRepository, never())
                .save(any(InventoryMovement.class));
    }

    @Test
    void registerMovement_shouldThrowException_whenRequestIsNull() {

        assertThrows(
                IllegalArgumentException.class,
                () -> inventoryService.registerMovement(null)
        );

        verifyNoInteractions(productRepository, inventoryMovementRepository);
    }

    @Test
    void registerMovement_shouldThrowException_whenProductIdIsInvalid() {

        InventoryMovementRequest request = createRequest(
                InventoryMovementType.ENTRY, 10);

        request.setProductId(0L);

        assertThrows(
                IllegalArgumentException.class,
                () -> inventoryService.registerMovement(request)
        );

        verifyNoInteractions(productRepository, inventoryMovementRepository);
    }

    @Test
    void registerMovement_shouldThrowException_whenMovementTypeIsNull() {

        InventoryMovementRequest request = createRequest(null, 10);

        assertThrows(
                IllegalArgumentException.class,
                () -> inventoryService.registerMovement(request)
        );

        verifyNoInteractions(productRepository, inventoryMovementRepository);
    }

    @Test
    void registerMovement_shouldThrowException_whenQuantityIsZero() {

        InventoryMovementRequest request = createRequest(
                InventoryMovementType.ENTRY, 0);

        assertThrows(
                IllegalArgumentException.class,
                () -> inventoryService.registerMovement(request)
        );

        verifyNoInteractions(productRepository, inventoryMovementRepository);
    }

    @Test
    void registerMovement_shouldThrowException_whenEntryQuantityIsNegative() {

        InventoryMovementRequest request = createRequest(
                InventoryMovementType.ENTRY, -10);

        assertThrows(
                IllegalArgumentException.class,
                () -> inventoryService.registerMovement(request)
        );

        verifyNoInteractions(productRepository, inventoryMovementRepository);
    }

    @Test
    void registerMovement_shouldThrowException_whenExitQuantityIsNegative() {

        InventoryMovementRequest request = createRequest(
                InventoryMovementType.EXIT, -10);

        assertThrows(
                IllegalArgumentException.class,
                () -> inventoryService.registerMovement(request)
        );

        verifyNoInteractions(productRepository, inventoryMovementRepository);
    }

    @Test
    void registerMovement_shouldSaveCorrectStockInformation() {

        InventoryMovementRequest request = createRequest(
                InventoryMovementType.EXIT, 25);

        when(productRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(product));

        when(inventoryMovementRepository.save(any(InventoryMovement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        inventoryService.registerMovement(request);

        ArgumentCaptor<InventoryMovement> captor =
                ArgumentCaptor.forClass(InventoryMovement.class);

        verify(inventoryMovementRepository).save(captor.capture());

        InventoryMovement movement = captor.getValue();

        assertEquals(InventoryMovementType.EXIT, movement.getMovementType());
        assertEquals(25, movement.getQuantity());
        assertEquals(100, movement.getPreviousStock());
        assertEquals(75, movement.getNewStock());
        assertEquals("Unit test movement", movement.getReason());
    }

    private InventoryMovementRequest createRequest(
            InventoryMovementType movementType,
            Integer quantity) {

        InventoryMovementRequest request = new InventoryMovementRequest();

        request.setProductId(1L);
        request.setMovementType(movementType);
        request.setQuantity(quantity);
        request.setReason("Unit test movement");

        return request;
    }
}
