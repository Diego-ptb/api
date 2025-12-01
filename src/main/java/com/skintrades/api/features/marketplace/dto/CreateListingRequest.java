package com.skintrades.api.features.marketplace.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Schema(description = "Request DTO for creating a new marketplace listing", example = "{\"userId\":\"123e4567-e89b-12d3-a456-426614174000\",\"inventoryItemId\":\"123e4567-e89b-12d3-a456-426614174001\",\"price\":100.50}")
public class CreateListingRequest {
    @Schema(description = "ID of the user creating the listing", example = "123e4567-e89b-12d3-a456-426614174000")
    private String userId;

    @Schema(description = "ID of the inventory item to list", example = "123e4567-e89b-12d3-a456-426614174000")
    private String inventoryItemId;

    @Schema(description = "Price for the listing", example = "100.50")
    private BigDecimal price;
}
