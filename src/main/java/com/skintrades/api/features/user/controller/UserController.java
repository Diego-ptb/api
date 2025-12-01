package com.skintrades.api.features.user.controller;

import com.skintrades.api.features.user.dto.BalanceRechargeRequest;
import com.skintrades.api.features.user.dto.UpdateUserProfileRequest;
import com.skintrades.api.features.user.dto.UserProfileDto;
import com.skintrades.api.features.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.multipart.MultipartFile;
import com.skintrades.api.features.storage.service.StorageService;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@io.swagger.v3.oas.annotations.tags.Tag(name = "Users", description = "Endpoints for user profiles")
public class UserController {

    private final UserService userService;
    private final StorageService storageService;

    @GetMapping("/me")
    @io.swagger.v3.oas.annotations.Operation(summary = "Get Current User Profile", description = "Returns the profile of the currently authenticated user.")
    public ResponseEntity<UserProfileDto> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return ResponseEntity.ok(userService.getCurrentUserProfile(username));
    }

    @GetMapping("/{userId}")
    @io.swagger.v3.oas.annotations.Operation(summary = "Get User Profile", description = "Returns the public profile of a specific user.")
    public ResponseEntity<UserProfileDto> getUserById(@PathVariable String userId) {
        return ResponseEntity.ok(userService.getUserProfileById(userId));
    }

    @PutMapping("/me")
    @io.swagger.v3.oas.annotations.Operation(summary = "Update Current User Profile", description = "Updates the current user's profile (image, theme, language, trade settings).")
    public ResponseEntity<UserProfileDto> updateProfile(
            @RequestBody UpdateUserProfileRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return ResponseEntity.ok(userService.updateUserProfile(username, request));
    }

    @GetMapping("/available-for-trade")
    @io.swagger.v3.oas.annotations.Operation(summary = "Get Available Traders", description = "Returns a paginated list of users who have enabled trading. Supports search by username.")
    public ResponseEntity<Page<UserProfileDto>> getAvailableTraders(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(userService.getAvailableTraders(search, pageable));
    }

    @PostMapping(value = "/me/image", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    @io.swagger.v3.oas.annotations.Operation(summary = "Upload Profile Image", description = "Uploads a new profile image for the current user.")
    public ResponseEntity<UserProfileDto> uploadProfileImage(
            @RequestParam("file") MultipartFile file) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        // Validate file
        if (file.isEmpty()) {
            throw new RuntimeException("File is empty");
        }

        // Upload to Supabase
        // We'll use "avatars" as the folder path
        String imageUrl = storageService.uploadFile(file, "avatars");

        // Update user profile
        UpdateUserProfileRequest request = new UpdateUserProfileRequest();
        request.setImage(imageUrl);

        return ResponseEntity.ok(userService.updateUserProfile(username, request));
    }

    @PostMapping("/me/balance/recharge")
    @io.swagger.v3.oas.annotations.Operation(summary = "Recharge Balance", description = "Recharges the user's balance with the specified amount. Card details are stored for record purposes only.")
    public ResponseEntity<UserProfileDto> rechargeBalance(@RequestBody BalanceRechargeRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return ResponseEntity.ok(userService.rechargeBalance(username, request));
    }
}
