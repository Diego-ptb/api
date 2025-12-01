package com.skintrades.api.features.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Request to update user profile")
public class UpdateUserProfileRequest {
    @Schema(description = "Profile image URL", example = "https://example.com/image.png")
    private String image;

    @Schema(description = "User's theme preference", example = "dark", allowableValues = { "light", "dark" })
    private String theme;

    @Schema(description = "User's preferred language", example = "en", allowableValues = { "en", "es", "fr", "de" })
    private String language;

    @Schema(description = "Whether trading is enabled for the user", example = "true")
    private Boolean tradeEnabled;
}
