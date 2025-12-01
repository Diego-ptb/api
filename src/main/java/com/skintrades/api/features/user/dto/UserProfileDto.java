package com.skintrades.api.features.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "DTO representing a user's profile information", example = "{\"id\":\"123e4567-e89b-12d3-a456-426614174000\",\"username\":\"johndoe\",\"email\":\"john.doe@example.com\",\"fullName\":\"John Doe\",\"image\":\"https://example.com/image.png\",\"avatarUrl\":\"https://example.com/avatar.png\",\"balance\":150.75,\"role\":\"USER\",\"theme\":\"dark\",\"language\":\"en\",\"createdAt\":\"2023-10-01T12:00:00\"}")
public class UserProfileDto {
    @Schema(description = "Unique identifier of the user", example = "123e4567-e89b-12d3-a456-426614174000")
    private String id;

    @Schema(description = "Username of the user", example = "johndoe")
    private String username;

    @Schema(description = "Email address of the user", example = "john.doe@example.com")
    private String email;

    @Schema(description = "Full name of the user", example = "John Doe")
    private String fullName;

    @Schema(description = "Profile image URL", example = "https://example.com/image.png")
    private String image;

    @Schema(description = "Avatar URL (deprecated, use image instead)", example = "https://example.com/avatar.png")
    private String avatarUrl; // Keeping for backward compatibility

    @Schema(description = "User's account balance", example = "150.75")
    private BigDecimal balance;

    @Schema(description = "Role of the user", example = "USER", allowableValues = { "USER", "ADMIN" })
    private String role;

    @Schema(description = "User's theme preference", example = "dark", allowableValues = { "light", "dark" })
    private String theme;

    @Schema(description = "User's preferred language", example = "en", allowableValues = { "en", "es", "fr", "de" })
    private String language;

    @Schema(description = "Account creation timestamp", example = "2023-10-01T12:00:00")
    private LocalDateTime createdAt;
}
