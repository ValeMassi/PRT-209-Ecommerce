
package com.prt209.ecommerce.dto;

import com.prt209.ecommerce.entity.InventoryMovementType;

public class InventoryMovementRequest {

    private Long productId;
    private InventoryMovementType movementType;
    private Integer quantity;
    private String reason;

    public InventoryMovementRequest() {
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public InventoryMovementType getMovementType() {
        return movementType;
    }

    public void setMovementType(InventoryMovementType movementType) {
        this.movementType = movementType;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
