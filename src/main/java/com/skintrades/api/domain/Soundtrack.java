package com.skintrades.api.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import java.math.BigDecimal;

@Entity
@Table(name = "soundtracks")
@Data
public class Soundtrack {
    @Id
    private String id;
    private String name;
    @jakarta.persistence.Column(columnDefinition = "TEXT")
    private String description;
    @jakarta.persistence.Column(columnDefinition = "TEXT")
    private String image;
    private BigDecimal price;
    private String artist;
    private Integer duration;
    private String genre;
    private Boolean available;
}
