package com.skintrades.api.features.friendship.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "DTO for sending a friend request", example = "{\"userId\":\"123e4567-e89b-12d3-a456-426614174000\",\"friendId\":\"123e4567-e89b-12d3-a456-426614174001\"}")
public class SendFriendRequestDto {
    @Schema(description = "ID of the user sending the request (usually from token)", example = "123e4567-e89b-12d3-a456-426614174000")
    private String userId;

    @Schema(description = "ID of the user to befriend", example = "123e4567-e89b-12d3-a456-426614174000")
    private String friendId;
}
