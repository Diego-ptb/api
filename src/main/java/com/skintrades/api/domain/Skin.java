package com.skintrades.api.domain;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Entity
@Table(name = "skins")
@Data
public class Skin {
    @Id
    private String id;
    private String name;
    @Column(columnDefinition = "TEXT")
    private String description;
    @Column(columnDefinition = "TEXT")
    private String image;
    private BigDecimal price;

    @ManyToOne
    @JoinColumn(name = "weapon_id")
    private Weapon weapon;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "rarity_id")
    private Rarity rarity;

    @ManyToOne
    @JoinColumn(name = "pattern_id")
    private Pattern pattern;

    @ManyToOne
    @JoinColumn(name = "team_id")
    private Team team;

    private String paintIndex;
    private Float minFloat;
    private Float maxFloat;
    private Boolean stattrak;
    private Boolean souvenir;
    private Double floatValue;
}
