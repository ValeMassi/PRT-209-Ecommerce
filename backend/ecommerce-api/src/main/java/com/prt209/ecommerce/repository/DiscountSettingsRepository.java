
package com.prt209.ecommerce.repository;

import com.prt209.ecommerce.entity.DiscountSettings;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiscountSettingsRepository
        extends JpaRepository<DiscountSettings, Integer> {
}
