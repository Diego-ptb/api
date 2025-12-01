package com.skintrades.api.features.filters.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.List;

@Data
@Schema(description = "Filter options for agents")
public class AgentFilters {
    @Schema(description = "List of available teams", example = "[{\"id\":\"counter-terrorist\",\"name\":\"Counter-Terrorist\"}, {\"id\":\"terrorist\",\"name\":\"Terrorist\"}]")
    private List<OptionDto> teams;

    @Schema(description = "List of available rarities", example = "[{\"id\":\"consumer\",\"name\":\"Consumer Grade\"}, {\"id\":\"industrial\",\"name\":\"Industrial Grade\"}]")
    private List<OptionDto> rarities;
}