package com.skintrades.api.features.trade.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.List;

@Data
@Schema(description = "DTO for creating a trade request between users", example = "{\"initiatorId\":\"123e4567-e89b-12d3-a456-426614174000\",\"targetId\":\"johndoe\",\"initiatorItemIds\":[\"item1\",\"item2\"],\"targetItemIds\":[\"item3\"],\"message\":\"Let's trade!\"}")
public class TradeRequestDto {
    @Schema(description = "ID of the user initiating the trade", example = "123e4567-e89b-12d3-a456-426614174000")
    private String initiatorId;

    @Schema(description = "ID or username of the target user for the trade", example = "johndoe")
    private String targetId;

    @Schema(description = "List of inventory item IDs offered by the initiator", example = "[\"item1\", \"item2\"]")
    private List<String> initiatorItemIds;

    @Schema(description = "List of inventory item IDs requested from the target", example = "[\"item3\", \"item4\"]")
    private List<String> targetItemIds;

    @Schema(description = "Optional message from the initiator", example = "Let's trade!")
    private String message;
}
