package com.skintrades.api.features.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Schema(description = "Balance recharge request")
public class BalanceRechargeRequest {
    @NotNull
    @Positive
    @Schema(description = "Amount to recharge", example = "50.00")
    private BigDecimal amount;

    @Schema(description = "Card number (last 4 digits for record)", example = "****1234")
    private String cardNumber;

    @Schema(description = "Card holder name", example = "John Doe")
    private String cardHolderName;

    @Schema(description = "Card expiry date (MM/YY)", example = "12/25")
    private String expiryDate;

    @Schema(description = "Card CVV", example = "123")
    private String cvv;
}