package com.skintrades.api.features.marketplace.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "DTO representing a most viewed item in the marketplace", example = "{\"itemType\":\"listing\",\"itemId\":\"123e4567-e89b-12d3-a456-426614174000\",\"itemName\":\"AK-47 | Redline\",\"image\":\"https://example.com/image.png\",\"viewCount\":150,\"rarityName\":\"Covert\",\"rarityColor\":\"#eb4b4b\"}")
public class MostViewedItemDto {
    @JsonProperty("itemType")
    @Schema(description = "Type of the item", example = "listing", allowableValues = { "listing", "skin", "soundtrack",
            "crate", "agent", "sticker" })
    private String itemType;

    @JsonProperty("itemId")
    @Schema(description = "Unique identifier of the item", example = "123e4567-e89b-12d3-a456-426614174000")
    private String itemId;

    @JsonProperty("itemName")
    @Schema(description = "Name of the item", example = "AK-47 | Redline")
    private String itemName;

    @JsonProperty("image")
    @Schema(description = "Image URL of the item", example = "https://example.com/image.png")
    private String image;

    @JsonProperty("viewCount")
    @Schema(description = "Number of views", example = "150")
    private Long viewCount;

    @JsonProperty("rarityName")
    @Schema(description = "Rarity name of the item (if applicable)", example = "Covert")
    private String rarityName;

    @JsonProperty("rarityColor")
    @Schema(description = "Rarity color of the item (if applicable)", example = "#eb4b4b")
    private String rarityColor;
}
