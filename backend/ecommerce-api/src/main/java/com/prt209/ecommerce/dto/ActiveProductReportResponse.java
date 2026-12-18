
package com.prt209.ecommerce.dto;

import java.math.BigDecimal;

public record ActiveProductReportResponse(
        Long id,
        String name,
        BigDecimal price,
        Integer stock
) {
}
