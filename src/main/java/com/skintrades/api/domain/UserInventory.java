package com.skintrades.api.domain;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_inventory")
@Data
public class UserInventory {
    @Id
    private String id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "item_type_id")
    private ItemType itemType;

    @ManyToOne
    @JoinColumn(name = "skin_id", nullable = true)
    private Skin skin;

    @ManyToOne
    @JoinColumn(name = "soundtrack_id", nullable = true)
    private Soundtrack soundtrack;

    @ManyToOne
    @JoinColumn(name = "case_id", nullable = true)
    private Crate crateItem;

    @ManyToOne
    @JoinColumn(name = "agent_id", nullable = true)
    private Agent agent;

    @ManyToOne
    @JoinColumn(name = "sticker_id", nullable = true)
    private Sticker sticker;

    private Integer quantity;
    private String status;
    private LocalDateTime acquiredAt;
    private BigDecimal acquiredPrice;
    private BigDecimal wearValue;
    private Boolean stattrak;
    private Boolean souvenir;
    private LocalDateTime transferredAt;

    public boolean isAvailable() {
        return "ACTIVE".equals(this.status);
    }

    public void lock() {
        if (!isAvailable()) {
            throw new IllegalStateException("Item is not available");
        }
        this.status = "LOCKED";
    }

    public void unlock() {
        this.status = "ACTIVE";
    }
}
