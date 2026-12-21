
package com.prt209.ecommerce.service;

import com.prt209.ecommerce.dto.CreateOrderRequest;
import com.prt209.ecommerce.dto.OrderItemRequest;
import com.prt209.ecommerce.dto.OrderItemResponse;
import com.prt209.ecommerce.dto.OrderResponse;
import com.prt209.ecommerce.entity.*;
import com.prt209.ecommerce.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final DiscountSettingsRepository discountSettingsRepository;
    private final InventoryMovementRepository inventoryMovementRepository;

    public OrderService(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            CustomerRepository customerRepository,
            ProductRepository productRepository,
            DiscountSettingsRepository discountSettingsRepository,
            InventoryMovementRepository inventoryMovementRepository) {

        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.discountSettingsRepository = discountSettingsRepository;
        this.inventoryMovementRepository = inventoryMovementRepository;
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {

        if (request == null || request.getCustomerId() == null
                || request.getCustomerId() <= 0) {
            throw new IllegalArgumentException("A valid customer ID is required.");
        }

        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("At least one order item is required.");
        }

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Customer not found."));

        if (!Boolean.TRUE.equals(customer.getActive())) {
            throw new IllegalArgumentException("Customer is inactive.");
        }

        DiscountSettings settings = discountSettingsRepository.findById(1)
                .orElseThrow(() ->
                        new IllegalStateException("Discount settings not found."));

        LocalDate today = LocalDate.now();

        boolean promotionActive =
                settings.getPromotionStartDate() != null
                && settings.getPromotionEndDate() != null
                && !today.isBefore(settings.getPromotionStartDate())
                && !today.isAfter(settings.getPromotionEndDate());

        long completedOrders = orderRepository.countByCustomerIdAndStatus(
                customer.getId(), OrderStatus.COMPLETED);

        boolean frequentCustomer =
                completedOrders + 1 >= settings.getFrequentCustomerOrderThreshold();

        boolean randomOrder = Boolean.TRUE.equals(request.getRandomOrder());

        BigDecimal discountPercentage = BigDecimal.ZERO;

        if (promotionActive) {
            discountPercentage = randomOrder
                    ? new BigDecimal("50")
                    : new BigDecimal("10");
        }

        if (frequentCustomer) {
            discountPercentage = discountPercentage.add(new BigDecimal("5"));
        }

        Order order = new Order();
        order.setCustomer(customer);
        order.setRandomOrder(randomOrder);
        order.setStatus(OrderStatus.COMPLETED);

        BigDecimal subtotal = BigDecimal.ZERO;

        for (OrderItemRequest itemRequest : request.getItems()) {

            if (itemRequest.getProductId() == null
                    || itemRequest.getProductId() <= 0) {
                throw new IllegalArgumentException("A valid product ID is required.");
            }

            if (itemRequest.getQuantity() == null
                    || itemRequest.getQuantity() <= 0) {
                throw new IllegalArgumentException("Product quantity must be positive.");
            }

            // Retrieve the product using a pessimistic write lock.
            Product product = productRepository.findByIdForUpdate(
                    itemRequest.getProductId())
                    .orElseThrow(() ->
                            new IllegalArgumentException("Product not found."));

            if (!Boolean.TRUE.equals(product.getActive())) {
                throw new IllegalArgumentException("Product is inactive: " + product.getName());
            }

            int previousStock = product.getStock();
            int quantity = itemRequest.getQuantity();

            if (quantity > previousStock) {
                throw new IllegalArgumentException(
                        "Insufficient stock for product: " + product.getName());
            }

            int newStock = previousStock - quantity;

            product.setStock(newStock);
            productRepository.save(product);

            InventoryMovement movement = new InventoryMovement();
            movement.setProduct(product);
            movement.setMovementType(InventoryMovementType.EXIT);
            movement.setQuantity(quantity);
            movement.setPreviousStock(previousStock);
            movement.setNewStock(newStock);
            movement.setReason("Order inventory deduction");

            inventoryMovementRepository.save(movement);

            BigDecimal unitPrice = product.getPrice();
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(quantity));

            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(quantity);
            orderItem.setUnitPrice(unitPrice);
            orderItem.setLineTotal(lineTotal);

            order.addItem(orderItem);

            subtotal = subtotal.add(lineTotal);
        }

        BigDecimal discountAmount = subtotal
                .multiply(discountPercentage)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

        BigDecimal total = subtotal.subtract(discountAmount);

        order.setSubtotal(subtotal);
        order.setDiscountPercentage(discountPercentage);
        order.setDiscountAmount(discountAmount);
        order.setTotal(total);

        Order savedOrder = orderRepository.save(order);

        return mapToResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {

        return orderRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Order not found."));

        return mapToResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getCustomerOrders(Long customerId) {

        return orderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private OrderResponse mapToResponse(Order order) {

        OrderResponse response = new OrderResponse();

        response.setId(order.getId());
        response.setCustomerId(order.getCustomer().getId());
        response.setSubtotal(order.getSubtotal());
        response.setDiscountPercentage(order.getDiscountPercentage());
        response.setDiscountAmount(order.getDiscountAmount());
        response.setTotal(order.getTotal());
        response.setRandomOrder(order.getRandomOrder());
        response.setStatus(order.getStatus().name());
        response.setCreatedAt(order.getCreatedAt());

        List<OrderItemResponse> items = new ArrayList<>();

        for (OrderItem orderItem : order.getItems()) {

            OrderItemResponse itemResponse = new OrderItemResponse();

            itemResponse.setProductId(orderItem.getProduct().getId());
            itemResponse.setProductName(orderItem.getProduct().getName());
            itemResponse.setQuantity(orderItem.getQuantity());
            itemResponse.setUnitPrice(orderItem.getUnitPrice());
            itemResponse.setLineTotal(orderItem.getLineTotal());

            items.add(itemResponse);
        }

        response.setItems(items);

        return response;
    }
}
