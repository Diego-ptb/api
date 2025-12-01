package com.skintrades.api.features.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Schema(description = "DTO representing an item in a user's inventory", example = "{\"id\":\"123e4567-e89b-12d3-a456-426614174000\",\"catalogItemId\":\"550d1eaf-8fce-4d99-8e0a-2c4e5f8a9b0c\",\"itemType\":\"skin\",\"itemName\":\"AK-47 | Redline\",\"category\":\"Weapon\",\"status\":\"AVAILABLE\",\"wearValue\":0.15,\"minFloat\":0.10,\"maxFloat\":0.20,\"wearCategory\":\"Factory New\",\"stattrak\":true,\"souvenir\":false,\"image\":\"https://example.com/image.png\",\"rarityColor\":\"#ff0000\",\"rarityName\":\"Covert\",\"description\":\"A rare skin for AK-47\"}")
public class InventoryItemDto {
        @Schema(description = "Unique identifier of the inventory item", example = "123e4567-e89b-12d3-a456-426614174000")
        private String id;

        @Schema(description = "ID of the catalog item (skin, soundtrack, etc.)", example = "550d1eaf-8fce-4d99-8e0a-2c4e5f8a9b0c")
        private String catalogItemId;

        @Schema(description = "Type of the catalog item", example = "skin", allowableValues = { "skin", "soundtrack",
                        "crate", "agent", "sticker" })
        private String itemType;

        @Schema(description = "Name of the item", example = "AK-47 | Redline")
        private String itemName;

        @Schema(description = "Category of the item", example = "Weapon")
        private String category;

        @Schema(description = "Status of the item", example = "AVAILABLE", allowableValues = { "AVAILABLE", "LISTED",
                        "TRADED" })
        private String status;

        @Schema(description = "Wear value of the item", example = "0.15")
        private BigDecimal wearValue;

        @Schema(description = "Minimum float value", example = "0.10")
        private Float minFloat;

        @Schema(description = "Maximum float value", example = "0.20")
        private Float maxFloat;

        @Schema(description = "Wear category", example = "Factory New")
        private String wearCategory;

        @Schema(description = "Whether the item has StatTrak", example = "true")
        private Boolean stattrak;

        @Schema(description = "Whether the item is a souvenir", example = "false")
        private Boolean souvenir;

        @Schema(description = "Whether the item can have StatTrak", example = "true")
        private Boolean canHaveStattrak;

        @Schema(description = "Whether the item can have souvenir", example = "true")
        private Boolean canHaveSouvenir;

        @Schema(description = "Image URL of the item", example = "https://example.com/image.png")
        private String image;

        @Schema(description = "Rarity color code", example = "#ff0000")
        private String rarityColor;

        @Schema(description = "Rarity name", example = "Covert")
        private String rarityName;

        @Schema(description = "Description of the item", example = "A rare skin for AK-47")
        private String description;
}
