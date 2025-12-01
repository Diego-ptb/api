package com.skintrades.api.features.marketplace.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Request DTO for tracking a view on a marketplace item", example = "{\"itemType\":\"listing\",\"itemId\":\"123e4567-e89b-12d3-a456-426614174000\",\"userId\":\"123e4567-e89b-12d3-a456-426614174001\"}")
public class TrackViewRequest {
    @Schema(description = "Type of the item being viewed", example = "listing", allowableValues = { "listing", "skin",
            "soundtrack", "crate", "agent", "sticker" })
    private String itemType;

    @Schema(description = "Unique identifier of the item", example = "123e4567-e89b-12d3-a456-426614174000")
    private String itemId;

    @Schema(description = "ID of the user viewing the item (nullable for anonymous views)", example = "123e4567-e89b-12d3-a456-426614174000")
    private String userId; // Nullable for anonymous
}
