package com.skintrades.api.features.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Schema(description = "Request DTO for adding an item to a user's inventory", example = "{\"userId\":\"123e4567-e89b-12d3-a456-426614174000\",\"category\":\"skin\",\"itemId\":\"123e4567-e89b-12d3-a456-426614174001\",\"acquiredPrice\":50.00}")
public class AddToInventoryRequest {
    @Schema(description = "ID of the user (usually from authentication token)", example = "123e4567-e89b-12d3-a456-426614174000")
    private String userId; // In real app, this comes from token

    @Schema(description = "Category of the item", example = "skin")
    private String category;

    @Schema(description = "ID of the catalog item", example = "123e4567-e89b-12d3-a456-426614174000")
    private String itemId;

    @Schema(description = "Price at which the item was acquired", example = "50.00")
    private BigDecimal acquiredPrice;
}
