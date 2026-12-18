
package com.prt209.ecommerce.repository;

import com.prt209.ecommerce.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ReportRepository extends JpaRepository<Product, Long> {

    @Query(value = """
            SELECT
                p.id,
                p.nombre,
                p.precio,
                p.stock
            FROM dbo.products p
            WHERE p.activo = 1
            ORDER BY p.nombre
            """, nativeQuery = true)
    List<Object[]> findActiveProductsReport();

    @Query(value = """
            SELECT TOP 5
                p.id,
                p.nombre,
                SUM(oi.quantity) AS units_sold
            FROM dbo.order_items oi
            INNER JOIN dbo.orders o ON o.id = oi.order_id
            INNER JOIN dbo.products p ON p.id = oi.product_id
            WHERE o.status = 'COMPLETED'
            GROUP BY p.id, p.nombre
            ORDER BY SUM(oi.quantity) DESC, p.nombre ASC
            """, nativeQuery = true)
    List<Object[]> findTopSellingProducts();

    @Query(value = """
            SELECT TOP 5
                c.id,
                c.name,
                COUNT(o.id) AS total_orders
            FROM dbo.customers c
            INNER JOIN dbo.orders o ON o.customer_id = c.id
            WHERE o.status = 'COMPLETED'
            GROUP BY c.id, c.name
            ORDER BY COUNT(o.id) DESC, c.name ASC
            """, nativeQuery = true)
    List<Object[]> findTopCustomers();
}
