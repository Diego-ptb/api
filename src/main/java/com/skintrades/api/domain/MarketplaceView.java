package com.skintrades.api.domain;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "marketplace_views")
@Data
public class MarketplaceView {
    @Id
    private String id;

    private String itemType; // "Skin", "Soundtrack", etc.
    private String catalogItemId; // ID from catalog (skin_id, soundtrack_id, etc.)

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = true)
    private User user; // Nullable for anonymous views

    private String ipAddress; // For tracking anonymous users
    private LocalDateTime viewedAt;

    @PrePersist
    protected void onCreate() {
        viewedAt = LocalDateTime.now();
    }
}
