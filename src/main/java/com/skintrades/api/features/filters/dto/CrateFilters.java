package com.skintrades.api.features.filters.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.List;

@Data
@Schema(description = "Filter options for crates")
public class CrateFilters {
    @Schema(description = "List of available crate types", example = "[{\"id\":\"Weapon Case\",\"name\":\"Weapon Case\"}, {\"id\":\"Sticker Capsule\",\"name\":\"Sticker Capsule\"}]")
    private List<OptionDto> types;

    @Schema(description = "List of available rarities", example = "[{\"id\":\"consumer\",\"name\":\"Consumer Grade\"}, {\"id\":\"industrial\",\"name\":\"Industrial Grade\"}]")
    private List<OptionDto> rarities;
}