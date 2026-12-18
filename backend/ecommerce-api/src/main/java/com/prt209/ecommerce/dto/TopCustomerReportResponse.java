
package com.prt209.ecommerce.dto;

public record TopCustomerReportResponse(
        Long customerId,
        String customerName,
        Long totalOrders
) {
}
