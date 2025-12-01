package com.skintrades.api.features.filters.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.List;

@Data
@Schema(description = "Filter options for skins")
public class SkinFilters {
    @Schema(description = "List of available weapons", example = "[{\"id\":\"ak47\",\"name\":\"AK-47\"}, {\"id\":\"m4a1\",\"name\":\"M4A1\"}]")
    private List<OptionDto> weapons;

    @Schema(description = "List of available rarities", example = "[{\"id\":\"consumer\",\"name\":\"Consumer Grade\"}, {\"id\":\"industrial\",\"name\":\"Industrial Grade\"}]")
    private List<OptionDto> rarities;
}