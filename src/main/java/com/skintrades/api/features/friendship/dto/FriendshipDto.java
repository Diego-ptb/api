package com.skintrades.api.features.friendship.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Schema(description = "DTO representing a friendship relationship", example = "{\"id\":\"123e4567-e89b-12d3-a456-426614174000\",\"friendId\":\"123e4567-e89b-12d3-a456-426614174001\",\"friendUsername\":\"johndoe\",\"friendImage\":\"https://example.com/image.png\",\"status\":\"ACCEPTED\",\"createdAt\":\"2023-10-01T12:00:00\"}")
public class FriendshipDto {
    @Schema(description = "Unique identifier of the friendship", example = "123e4567-e89b-12d3-a456-426614174000")
    private String id;

    @Schema(description = "ID of the friend", example = "123e4567-e89b-12d3-a456-426614174000")
    private String friendId;

    @Schema(description = "Username of the friend", example = "johndoe")
    private String friendUsername;

    @Schema(description = "Profile image URL of the friend", example = "https://example.com/image.png")
    private String friendImage;

    @Schema(description = "Status of the friendship", example = "ACCEPTED", allowableValues = { "PENDING", "ACCEPTED",
            "BLOCKED" })
    private String status;

    @Schema(description = "Timestamp when the friendship was created", example = "2023-10-01T12:00:00")
    private LocalDateTime createdAt;
}
