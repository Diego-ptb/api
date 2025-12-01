package com.skintrades.api.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "rarities")
@Data
public class Rarity {
    @Id
    private String id;
    private String name;
    private String color;
}
