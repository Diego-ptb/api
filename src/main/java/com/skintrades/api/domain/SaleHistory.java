package com.skintrades.api.domain;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "sale_history")
@Data
public class SaleHistory {
    @Id
    private String id;

    private String itemType; // "Skin", "Soundtrack", etc.
    private String catalogItemId; // ID from catalog (skin_id, soundtrack_id, etc.)

    private BigDecimal price;
    private BigDecimal wearValue; // Nullable, only for skins

    private LocalDateTime soldAt;

    @PrePersist
    protected void onCreate() {
        soldAt = LocalDateTime.now();
    }
}
