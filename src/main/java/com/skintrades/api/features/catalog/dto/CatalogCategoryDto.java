package com.skintrades.api.features.catalog.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Schema(description = "DTO representing a catalog category", example = "{\"key\":\"weapons\",\"name\":\"Weapons\",\"link\":\"/catalog/weapons\"}")
public class CatalogCategoryDto {
    @Schema(description = "Unique key of the category", example = "weapons")
    private String key;

    @Schema(description = "Display name of the category", example = "Weapons")
    private String name;

    @Schema(description = "Link to the category page", example = "/catalog/weapons")
    private String link;
}
