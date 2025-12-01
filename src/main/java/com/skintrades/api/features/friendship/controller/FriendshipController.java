package com.skintrades.api.features.friendship.controller;

import com.skintrades.api.domain.ApiResponse;
import com.skintrades.api.features.friendship.dto.FriendshipDto;
import com.skintrades.api.features.friendship.dto.SendFriendRequestDto;
import com.skintrades.api.features.friendship.service.FriendshipService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/friendships")
@RequiredArgsConstructor
@io.swagger.v3.oas.annotations.tags.Tag(name = "Friendships", description = "Endpoints for managing friend relationships")
public class FriendshipController {

    private final FriendshipService friendshipService;

    @PostMapping
    @io.swagger.v3.oas.annotations.Operation(summary = "Send Friend Request", description = "Sends a friend request to another user.")
    public ResponseEntity<FriendshipDto> sendFriendRequest(@RequestBody SendFriendRequestDto request) {
        return ResponseEntity.ok(friendshipService.sendFriendRequest(request.getUserId(), request.getFriendId()));
    }

    @PostMapping("/{id}/accept")
    @io.swagger.v3.oas.annotations.Operation(summary = "Accept Friend Request", description = "Accepts a pending friend request.")
    public ResponseEntity<FriendshipDto> acceptFriendRequest(@PathVariable String id, @RequestParam String userId) {
        return ResponseEntity.ok(friendshipService.acceptFriendRequest(id, userId));
    }

    @PostMapping("/{id}/decline")
    @io.swagger.v3.oas.annotations.Operation(summary = "Decline Friend Request", description = "Declines a pending friend request.")
    public ResponseEntity<ApiResponse> declineFriendRequest(@PathVariable String id, @RequestParam String userId) {
        friendshipService.declineFriendRequest(id, userId);
        return ResponseEntity.ok(new ApiResponse("Friend request declined successfully"));
    }

    @GetMapping
    @io.swagger.v3.oas.annotations.Operation(summary = "Get Friends", description = "Returns the list of accepted friends for a user.")
    public ResponseEntity<List<FriendshipDto>> getFriends(@RequestParam String userId) {
        return ResponseEntity.ok(friendshipService.getFriends(userId));
    }

    @GetMapping("/pending")
    @io.swagger.v3.oas.annotations.Operation(summary = "Get Pending Requests", description = "Returns pending friend requests for a user.")
    public ResponseEntity<List<FriendshipDto>> getPendingRequests(@RequestParam String userId) {
        return ResponseEntity.ok(friendshipService.getPendingRequests(userId));
    }
}
