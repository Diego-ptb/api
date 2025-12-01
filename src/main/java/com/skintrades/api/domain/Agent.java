package com.skintrades.api.domain;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Entity
@Table(name = "agents")
@Data
public class Agent {
    @Id
    private String id;
    private String name;
    @Column(columnDefinition = "TEXT")
    private String description;
    @Column(columnDefinition = "TEXT")
    private String image;
    private BigDecimal price;
    private Boolean available;
    private String defIndex;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "rarity_id")
    private Rarity rarity;

    @ManyToOne
    @JoinColumn(name = "team_id")
    private Team team;

    private String abilities;
    private String role;
}
