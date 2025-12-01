package com.skintrades.api.features.filters.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "DTO containing filter options for different item types", example = "{\"skins\":{\"weapons\":[{\"id\":\"ak47\",\"name\":\"AK-47\"}],\"rarities\":[{\"id\":\"consumer\",\"name\":\"Consumer Grade\"}]},\"crates\":{\"types\":[{\"id\":\"Weapon Case\",\"name\":\"Weapon Case\"}],\"rarities\":[{\"id\":\"consumer\",\"name\":\"Consumer Grade\"}]},\"soundtracks\":null,\"stickers\":{\"rarities\":[{\"id\":\"consumer\",\"name\":\"Consumer Grade\"}],\"types\":[{\"id\":\"Paper\",\"name\":\"Paper\"}]},\"agents\":{\"teams\":[{\"id\":\"counter-terrorist\",\"name\":\"Counter-Terrorist\"}],\"rarities\":[{\"id\":\"consumer\",\"name\":\"Consumer Grade\"}]}}")
public class FilterOptionsDto {
    @Schema(description = "Filter options for skins")
    private SkinFilters skins;

    @Schema(description = "Filter options for crates")
    private CrateFilters crates;

    @Schema(description = "Filter options for soundtracks (null for now)")
    private Object soundtracks;

    @Schema(description = "Filter options for stickers")
    private StickerFilters stickers;

    @Schema(description = "Filter options for agents")
    private AgentFilters agents;
}