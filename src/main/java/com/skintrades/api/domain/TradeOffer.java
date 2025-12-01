package com.skintrades.api.domain;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "trade_offers")
@Data
public class TradeOffer {
    @Id
    private String id;

    @ManyToOne
    @JoinColumn(name = "trade_id")
    private Trade trade;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user; // The user who OWNS this item/money (could be initiator or target)

    @ManyToOne
    @JoinColumn(name = "inventory_item_id")
    private UserInventory inventoryItem;

    private BigDecimal offeredMoney;
    private String currency;
    private String offerType; // OFFER (giving), REQUEST (asking) - redundant if we check user_id?
    // Actually, if user_id is the owner, then it's always "OFFER" from that user's
    // perspective in the trade pool.
    // But let's keep the field as per DB schema.

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
