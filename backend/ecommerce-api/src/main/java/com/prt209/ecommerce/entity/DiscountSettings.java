
package com.prt209.ecommerce.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "discount_settings")
public class DiscountSettings {

    @Id
    @Column(name = "id")
    private Integer id;

    @Column(name = "promotion_start_date")
    private LocalDate promotionStartDate;

    @Column(name = "promotion_end_date")
    private LocalDate promotionEndDate;

    @Column(name = "frequent_customer_order_threshold", nullable = false)
    private Integer frequentCustomerOrderThreshold;

    public DiscountSettings() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public LocalDate getPromotionStartDate() {
        return promotionStartDate;
    }

    public void setPromotionStartDate(LocalDate promotionStartDate) {
        this.promotionStartDate = promotionStartDate;
    }

    public LocalDate getPromotionEndDate() {
        return promotionEndDate;
    }

    public void setPromotionEndDate(LocalDate promotionEndDate) {
        this.promotionEndDate = promotionEndDate;
    }

    public Integer getFrequentCustomerOrderThreshold() {
        return frequentCustomerOrderThreshold;
    }

    public void setFrequentCustomerOrderThreshold(
            Integer frequentCustomerOrderThreshold) {
        this.frequentCustomerOrderThreshold = frequentCustomerOrderThreshold;
    }
}
