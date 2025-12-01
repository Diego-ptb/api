package com.skintrades.api.features.auth.dto;

import lombok.Data;

@Data
public class ChangePasswordRequest {
    private String userId;
    private String newPassword;
    private String currentPassword; // optional
}