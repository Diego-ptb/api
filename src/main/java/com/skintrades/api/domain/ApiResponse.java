package com.skintrades.api.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@Schema(description = "Generic API response", example = "{\"message\":\"Operation completed successfully\"}")
public class ApiResponse {
    @Schema(description = "Response message", example = "Operation completed successfully")
    private String message;
}