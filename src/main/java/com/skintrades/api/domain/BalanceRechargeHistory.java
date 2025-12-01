package com.skintrades.api.domain;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "balance_recharge_history")
@Data
public class BalanceRechargeHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    // Card details (stored for record but not used for processing)
    private String cardNumber;
    private String cardHolderName;
    private String expiryDate;
    private String cvv;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}