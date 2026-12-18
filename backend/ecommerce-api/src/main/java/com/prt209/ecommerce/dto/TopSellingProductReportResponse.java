
package com.prt209.ecommerce.dto;

public record TopSellingProductReportResponse(
        Long productId,
        String productName,
        Long unitsSold
) {
}
