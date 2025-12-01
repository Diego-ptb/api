package com.skintrades.api.features.filters.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Schema(description = "Option with id and name", example = "{\"id\":\"ak47\",\"name\":\"AK-47\"}")
public class OptionDto {
    @Schema(description = "Unique identifier", example = "ak47")
    private String id;

    @Schema(description = "Display name", example = "AK-47")
    private String name;
}