package com.skintrades.api.features.inventory.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Schema(description = "Request DTO for updating an inventory item", example = "{\"wearValue\":0.25,\"stattrak\":true,\"souvenir\":false}")
public class UpdateInventoryItemRequest {
    @Schema(description = "Updated wear value of the item", example = "0.25")
    private BigDecimal wearValue;

    @Schema(description = "Whether the item has StatTrak", example = "true")
    private Boolean stattrak;

    @Schema(description = "Whether the item is a souvenir", example = "false")
    private Boolean souvenir;
    // Add other editable fields as needed
}
