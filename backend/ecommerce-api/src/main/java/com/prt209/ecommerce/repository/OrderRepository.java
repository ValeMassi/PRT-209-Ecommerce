
package com.prt209.ecommerce.repository;

import com.prt209.ecommerce.entity.Order;
import com.prt209.ecommerce.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    long countByCustomerIdAndStatus(Long customerId,  OrderStatus status);
}
