package com.skintrades.api.features.marketplace.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "DTO representing price history for an item", example = "{\"price\":100.50,\"wearValue\":0.15,\"soldAt\":\"2023-10-01T12:00:00\"}")
public class PriceHistoryDto {
    @Schema(description = "Price at which the item was sold", example = "100.50")
    private BigDecimal price;

    @Schema(description = "Wear value of the item at the time of sale", example = "0.15")
    private BigDecimal wearValue;

    @Schema(description = "Timestamp when the item was sold", example = "2023-10-01T12:00:00")
    private LocalDateTime soldAt;
}
