
package com.prt209.ecommerce.controller;

import com.prt209.ecommerce.dto.CreateOrderRequest;
import com.prt209.ecommerce.dto.OrderResponse;
import com.prt209.ecommerce.entity.Order;
import com.prt209.ecommerce.repository.OrderRepository;
import com.prt209.ecommerce.service.OrderService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final OrderRepository orderRepository;

    public OrderController(
            OrderService orderService,
            OrderRepository orderRepository) {
        this.orderService = orderService;
        this.orderRepository = orderRepository;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @RequestBody CreateOrderRequest request) {

        OrderResponse response = orderService.createOrder(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                orderRepository.findById(id)
                        .orElseThrow(() ->
                                new IllegalArgumentException("Order not found.")));
    }

    @GetMapping("/customers/{customerId}")
    public ResponseEntity<List<Order>> getCustomerOrders(
            @PathVariable Long customerId) {

        return ResponseEntity.ok(
                orderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId));
    }
}
