package com.skintrades.api.features.marketplace.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "DTO representing a marketplace listing", example = "{\"id\":\"123e4567-e89b-12d3-a456-426614174000\",\"sellerName\":\"John Doe\",\"itemName\":\"AK-47 | Redline\",\"itemImage\":\"https://example.com/image.png\",\"price\":100.50,\"createdAt\":\"2023-10-01T12:00:00\",\"status\":\"ACTIVE\",\"wearValue\":0.15,\"minFloat\":0.10,\"maxFloat\":0.20,\"wearCategory\":\"Factory New\",\"rarityColor\":\"#ff0000\",\"rarityName\":\"Covert\"}")
public class ListingDto {
    @JsonProperty("id")
    @Schema(description = "Unique identifier of the listing", example = "123e4567-e89b-12d3-a456-426614174000")
    private String id;

    @JsonProperty("sellerName")
    @Schema(description = "Name of the seller", example = "John Doe")
    private String sellerName;

    @JsonProperty("itemName")
    @Schema(description = "Name of the item being listed", example = "AK-47 | Redline")
    private String itemName;

    @JsonProperty("itemImage")
    @Schema(description = "Image URL of the item", example = "https://example.com/image.png")
    private String itemImage;

    @JsonProperty("price")
    @Schema(description = "Price of the listing", example = "100.50")
    private BigDecimal price;

    @JsonProperty("createdAt")
    @Schema(description = "Creation timestamp", example = "2023-10-01T12:00:00")
    private LocalDateTime createdAt;

    @JsonProperty("status")
    @Schema(description = "Status of the listing", example = "ACTIVE", allowableValues = { "ACTIVE", "SOLD",
            "CANCELLED" })
    private String status;

    @JsonProperty("wearValue")
    @Schema(description = "Wear value of the item", example = "0.15")
    private BigDecimal wearValue;

    @JsonProperty("minFloat")
    @Schema(description = "Minimum float value", example = "0.10")
    private Float minFloat;

    @JsonProperty("maxFloat")
    @Schema(description = "Maximum float value", example = "0.20")
    private Float maxFloat;

    @JsonProperty("wearCategory")
    @Schema(description = "Wear category", example = "Factory New")
    private String wearCategory;

    @JsonProperty("rarityColor")
    @Schema(description = "Rarity color code for UI display", example = "#ff0000")
    private String rarityColor;

    @JsonProperty("rarityName")
    @Schema(description = "Rarity name", example = "Covert")
    private String rarityName;
}
