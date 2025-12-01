package com.skintrades.api.features.catalog.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@Schema(description = "DTO representing a summary of a catalog item", example = "{\"id\":\"123e4567-e89b-12d3-a456-426614174000\",\"name\":\"AK-47 | Redline\",\"image\":\"https://example.com/image.png\",\"price\":100.50,\"rarityColor\":\"#ff0000\",\"rarityName\":\"Covert\",\"metadata\":{\"wear\":\"Factory New\"}}")
public class CatalogItemSummaryDto {
    @Schema(description = "Unique identifier of the catalog item", example = "123e4567-e89b-12d3-a456-426614174000")
    private String id;

    @Schema(description = "Name of the item", example = "AK-47 | Redline")
    private String name;

    @Schema(description = "Image URL of the item", example = "https://example.com/image.png")
    private String image;

    @Schema(description = "Suggested price of the item", example = "100.50")
    private BigDecimal price;

    @Schema(description = "Rarity color code for UI display", example = "#ff0000")
    private String rarityColor; // Optional, for UI

    @Schema(description = "Rarity name for UI display", example = "Covert")
    private String rarityName; // Optional, for UI

    @Schema(description = "Additional metadata about the item", example = "{\"wear\": \"Factory New\"}")
    private java.util.Map<String, Object> metadata;
}
