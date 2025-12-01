package com.skintrades.api.features.filters.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.List;

@Data
@Schema(description = "Filter options for stickers")
public class StickerFilters {
    @Schema(description = "List of available rarities", example = "[{\"id\":\"consumer\",\"name\":\"Consumer Grade\"}, {\"id\":\"industrial\",\"name\":\"Industrial Grade\"}]")
    private List<OptionDto> rarities;

    @Schema(description = "List of available types", example = "[{\"id\":\"Paper\",\"name\":\"Paper\"}, {\"id\":\"Glitter\",\"name\":\"Glitter\"}]")
    private List<OptionDto> types;
}