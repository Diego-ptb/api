package com.skintrades.api.domain;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "trades")
@Data
public class Trade {
    @Id
    private String id;

    @ManyToOne
    @JoinColumn(name = "initiator_user_id")
    private User initiator;

    @ManyToOne
    @JoinColumn(name = "target_user_id")
    private User target;

    private String status; // PENDING, ACCEPTED, DECLINED, CANCELLED, COMPLETED
    private String message;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime completedAt;

    @OneToMany(mappedBy = "trade", cascade = CascadeType.ALL)
    private List<TradeOffer> offers;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
