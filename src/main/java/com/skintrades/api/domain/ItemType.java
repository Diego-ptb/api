package com.skintrades.api.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "item_types")
@Data
public class ItemType {
    @Id
    private Long id;
    private String name;
    private String displayName;
    private String description;
}
