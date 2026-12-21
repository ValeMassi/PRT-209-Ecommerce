
package com.prt209.ecommerce.servicestest;

import com.prt209.ecommerce.dto.CreateOrderRequest;
import com.prt209.ecommerce.dto.OrderItemRequest;
import com.prt209.ecommerce.dto.OrderResponse;
import com.prt209.ecommerce.entity.*;
import com.prt209.ecommerce.repository.*;
import com.prt209.ecommerce.service.OrderService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderItemRepository orderItemRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private DiscountSettingsRepository discountSettingsRepository;

    @Mock
    private InventoryMovementRepository inventoryMovementRepository;

    @InjectMocks
    private OrderService orderService;

    private Customer customer;
    private Product product;
    private DiscountSettings settings;

    @BeforeEach
    void setUp() {

        customer = new Customer();
        customer.setId(1L);
        customer.setActive(true);

        product = new Product();
        product.setId(1L);
        product.setName("Test Product");
        product.setPrice(new BigDecimal("100000"));
        product.setStock(100);
        product.setActive(true);

        settings = new DiscountSettings();
        settings.setId(1);
        settings.setPromotionStartDate(null);
        settings.setPromotionEndDate(null);
        settings.setFrequentCustomerOrderThreshold(100);

        lenient().when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        lenient().when(discountSettingsRepository.findById(1))
                .thenReturn(Optional.of(settings));

        lenient().when(orderRepository.countByCustomerIdAndStatus(
                1L, OrderStatus.COMPLETED))
                .thenReturn(0L);

        lenient().when(productRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(product));

        lenient().when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        lenient().when(inventoryMovementRepository.save(any(InventoryMovement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void createOrder_shouldCreateOrderSuccessfully() {

        CreateOrderRequest request = createRequest(1L, false, 2);

        OrderResponse response = orderService.createOrder(request);

        assertNotNull(response);
        assertEquals(1L, response.getCustomerId());
        assertMoney("200000", response.getSubtotal());
        assertMoney("0", response.getDiscountPercentage());
        assertMoney("200000", response.getTotal());

        assertEquals(98, product.getStock());

        verify(orderRepository).save(any(Order.class));
        verify(inventoryMovementRepository).save(any(InventoryMovement.class));
    }

    @Test
    void createOrder_shouldApplyTenPercentPromotionDiscount() {

        activatePromotion();

        CreateOrderRequest request = createRequest(1L, false, 1);

        OrderResponse response = orderService.createOrder(request);

        assertMoney("10", response.getDiscountPercentage());
        assertMoney("10000", response.getDiscountAmount());
        assertMoney("90000", response.getTotal());
    }

    @Test
    void createOrder_shouldApplyFiftyPercentDiscountForRandomOrder() {

        activatePromotion();

        CreateOrderRequest request = createRequest(1L, true, 1);

        OrderResponse response = orderService.createOrder(request);

        assertMoney("50", response.getDiscountPercentage());
        assertMoney("50000", response.getDiscountAmount());
        assertMoney("50000", response.getTotal());
        assertTrue(response.getRandomOrder());
    }

    @Test
    void createOrder_shouldApplyAdditionalFivePercentForFrequentCustomer() {

        when(orderRepository.countByCustomerIdAndStatus(
                1L, OrderStatus.COMPLETED))
                .thenReturn(4L);

        settings.setFrequentCustomerOrderThreshold(5);

        CreateOrderRequest request = createRequest(1L, false, 1);

        OrderResponse response = orderService.createOrder(request);

        assertMoney("5", response.getDiscountPercentage());
        assertMoney("5000", response.getDiscountAmount());
        assertMoney("95000", response.getTotal());
    }

    @Test
    void createOrder_shouldCombinePromotionAndFrequentCustomerDiscounts() {

        activatePromotion();

        when(orderRepository.countByCustomerIdAndStatus(
                1L, OrderStatus.COMPLETED))
                .thenReturn(4L);

        settings.setFrequentCustomerOrderThreshold(5);

        CreateOrderRequest request = createRequest(1L, true, 1);

        OrderResponse response = orderService.createOrder(request);

        assertMoney("55", response.getDiscountPercentage());
        assertMoney("55000", response.getDiscountAmount());
        assertMoney("45000", response.getTotal());
    }

    @Test
    void createOrder_shouldNotApplyPromotionDiscountOutsideDateRange() {

        settings.setPromotionStartDate(LocalDate.now().minusDays(10));
        settings.setPromotionEndDate(LocalDate.now().minusDays(5));

        CreateOrderRequest request = createRequest(1L, false, 1);

        OrderResponse response = orderService.createOrder(request);

        assertMoney("0", response.getDiscountPercentage());
        assertMoney("0", response.getDiscountAmount());
        assertMoney("100000", response.getTotal());
    }

    @Test
    void createOrder_shouldNotApplyRandomDiscountOutsideDateRange() {

        settings.setPromotionStartDate(LocalDate.now().minusDays(10));
        settings.setPromotionEndDate(LocalDate.now().minusDays(5));

        CreateOrderRequest request = createRequest(1L, true, 1);

        OrderResponse response = orderService.createOrder(request);

        assertMoney("0", response.getDiscountPercentage());
        assertMoney("0", response.getDiscountAmount());
        assertMoney("100000", response.getTotal());
        assertTrue(response.getRandomOrder());
    }

    @Test
    void createOrder_shouldThrowException_whenCustomerDoesNotExist() {

        when(customerRepository.findById(1L))
                .thenReturn(Optional.empty());

        CreateOrderRequest request = createRequest(1L, false, 1);

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.createOrder(request)
        );

        verify(orderRepository, never()).save(any(Order.class));
        verifyNoInteractions(productRepository, inventoryMovementRepository);
    }

    @Test
    void createOrder_shouldThrowException_whenCustomerIsInactive() {

        customer.setActive(false);

        CreateOrderRequest request = createRequest(1L, false, 1);

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.createOrder(request)
        );

        verify(orderRepository, never()).save(any(Order.class));
        verifyNoInteractions(productRepository, inventoryMovementRepository);
    }

    @Test
    void createOrder_shouldThrowException_whenProductDoesNotExist() {

        when(productRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.empty());

        CreateOrderRequest request = createRequest(1L, false, 1);

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.createOrder(request)
        );

        verify(orderRepository, never()).save(any(Order.class));
        verify(inventoryMovementRepository, never())
                .save(any(InventoryMovement.class));
    }

    @Test
    void createOrder_shouldThrowException_whenProductIsInactive() {

        product.setActive(false);

        CreateOrderRequest request = createRequest(1L, false, 1);

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.createOrder(request)
        );

        assertEquals(100, product.getStock());

        verify(orderRepository, never()).save(any(Order.class));
        verify(inventoryMovementRepository, never())
                .save(any(InventoryMovement.class));
    }

    @Test
    void createOrder_shouldThrowException_whenStockIsInsufficient() {

        CreateOrderRequest request = createRequest(1L, false, 150);

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.createOrder(request)
        );

        assertEquals(100, product.getStock());

        verify(orderRepository, never()).save(any(Order.class));
        verify(inventoryMovementRepository, never())
                .save(any(InventoryMovement.class));
    }

    @Test
    void createOrder_shouldThrowException_whenRequestIsNull() {

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.createOrder(null)
        );

        verifyNoInteractions(
                customerRepository,
                productRepository,
                orderRepository,
                inventoryMovementRepository
        );
    }

    @Test
    void createOrder_shouldThrowException_whenItemsAreEmpty() {

        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerId(1L);
        request.setItems(List.of());

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.createOrder(request)
        );

        verifyNoInteractions(
                customerRepository,
                productRepository,
                orderRepository,
                inventoryMovementRepository
        );
    }

    @Test
    void createOrder_shouldThrowException_whenQuantityIsInvalid() {

        CreateOrderRequest request = createRequest(1L, false, 0);

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.createOrder(request)
        );

        assertEquals(100, product.getStock());

        verify(orderRepository, never()).save(any(Order.class));
        verify(inventoryMovementRepository, never())
                .save(any(InventoryMovement.class));
    }

    @Test
    void createOrder_shouldRegisterInventoryMovementWithCorrectStock() {

        CreateOrderRequest request = createRequest(1L, false, 10);

        orderService.createOrder(request);

        ArgumentCaptor<InventoryMovement> captor =
                ArgumentCaptor.forClass(InventoryMovement.class);

        verify(inventoryMovementRepository).save(captor.capture());

        InventoryMovement movement = captor.getValue();

        assertEquals(InventoryMovementType.EXIT, movement.getMovementType());
        assertEquals(10, movement.getQuantity());
        assertEquals(100, movement.getPreviousStock());
        assertEquals(90, movement.getNewStock());
        assertEquals("Order inventory deduction", movement.getReason());
    }

    @Test
    void createOrder_shouldCalculateOrderItemCorrectly() {

        CreateOrderRequest request = createRequest(1L, false, 3);

        orderService.createOrder(request);

        ArgumentCaptor<Order> captor =
                ArgumentCaptor.forClass(Order.class);

        verify(orderRepository).save(captor.capture());

        Order savedOrder = captor.getValue();

        assertEquals(1, savedOrder.getItems().size());

        OrderItem item = savedOrder.getItems().get(0);

        assertEquals(3, item.getQuantity());
        assertMoney("100000", item.getUnitPrice());
        assertMoney("300000", item.getLineTotal());
    }

    private CreateOrderRequest createRequest(
            Long customerId,
            Boolean randomOrder,
            Integer quantity) {

        OrderItemRequest item = new OrderItemRequest();
        item.setProductId(1L);
        item.setQuantity(quantity);

        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerId(customerId);
        request.setRandomOrder(randomOrder);
        request.setItems(List.of(item));

        return request;
    }

    private void activatePromotion() {

        LocalDate today = LocalDate.now();

        settings.setPromotionStartDate(today.minusDays(1));
        settings.setPromotionEndDate(today.plusDays(1));
    }

    private void assertMoney(String expected, BigDecimal actual) {

        assertNotNull(actual);
        assertEquals(
                0,
                new BigDecimal(expected).compareTo(actual),
                "Expected " + expected + " but was " + actual
        );
    }
}
