package com.skintrades.api.features.friendship.service;

import com.skintrades.api.domain.User;
import com.skintrades.api.domain.UserFriendship;
import com.skintrades.api.domain.repository.UserFriendshipRepository;
import com.skintrades.api.domain.repository.UserRepository;
import com.skintrades.api.features.friendship.dto.FriendshipDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FriendshipService {

    private final UserFriendshipRepository friendshipRepository;
    private final UserRepository userRepository;

    @Transactional
    public FriendshipDto sendFriendRequest(String userId, String friendId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        User friend = userRepository.findById(friendId)
                .or(() -> userRepository.findByUsername(friendId))
                .orElseThrow(() -> new RuntimeException("Friend not found"));

        // Check if friendship already exists
        Optional<UserFriendship> existing = friendshipRepository.findByBothUsers(userId, friendId);
        if (existing.isPresent()) {
            throw new RuntimeException("Friendship already exists or request pending");
        }

        UserFriendship friendship = new UserFriendship();
        friendship.setId(UUID.randomUUID().toString());
        friendship.setUser1(user);
        friendship.setUser2(friend);
        friendship.setStatus("PENDING");

        UserFriendship saved = friendshipRepository.save(friendship);
        return mapToDto(saved, userId);
    }

    @Transactional
    public FriendshipDto acceptFriendRequest(String friendshipId, String userId) {
        UserFriendship friendship = friendshipRepository.findById(friendshipId)
                .orElseThrow(() -> new RuntimeException("Friend request not found"));

        if (!friendship.getUser2().getId().equals(userId)) {
            throw new RuntimeException("Not authorized to accept this request");
        }

        if (!"PENDING".equals(friendship.getStatus())) {
            throw new RuntimeException("Request is not pending");
        }

        friendship.setStatus("ACCEPTED");
        UserFriendship saved = friendshipRepository.save(friendship);
        return mapToDto(saved, userId);
    }

    @Transactional
    public void declineFriendRequest(String friendshipId, String userId) {
        UserFriendship friendship = friendshipRepository.findById(friendshipId)
                .orElseThrow(() -> new RuntimeException("Friend request not found"));

        if (!friendship.getUser2().getId().equals(userId)) {
            throw new RuntimeException("Not authorized to decline this request");
        }

        friendshipRepository.delete(friendship);
    }

    public List<FriendshipDto> getFriends(String userId) {
        List<UserFriendship> friendships = friendshipRepository.findAcceptedFriendships(userId);
        List<FriendshipDto> result = new ArrayList<>();

        for (UserFriendship friendship : friendships) {
            User friend = friendship.getUser1().getId().equals(userId)
                    ? friendship.getUser2()
                    : friendship.getUser1();

            FriendshipDto dto = new FriendshipDto();
            dto.setId(friendship.getId());
            dto.setFriendId(friend.getId());
            dto.setFriendUsername(friend.getUsername());
            dto.setFriendImage(friend.getImage());
            dto.setStatus(friendship.getStatus());
            dto.setCreatedAt(friendship.getCreatedAt());
            result.add(dto);
        }

        return result;
    }

    public List<FriendshipDto> getPendingRequests(String userId) {
        List<UserFriendship> friendships = friendshipRepository.findPendingRequestsForUser(userId);
        List<FriendshipDto> result = new ArrayList<>();

        for (UserFriendship friendship : friendships) {
            FriendshipDto dto = new FriendshipDto();
            dto.setId(friendship.getId());
            dto.setFriendId(friendship.getUser1().getId());
            dto.setFriendUsername(friendship.getUser1().getUsername());
            dto.setFriendImage(friendship.getUser1().getImage());
            dto.setStatus(friendship.getStatus());
            dto.setCreatedAt(friendship.getCreatedAt());
            result.add(dto);
        }

        return result;
    }

    public boolean areFriends(String user1Id, String user2Id) {
        Optional<UserFriendship> friendship = friendshipRepository.findByBothUsers(user1Id, user2Id);
        return friendship.isPresent() && "ACCEPTED".equals(friendship.get().getStatus());
    }

    private FriendshipDto mapToDto(UserFriendship friendship, String currentUserId) {
        User friend = friendship.getUser1().getId().equals(currentUserId)
                ? friendship.getUser2()
                : friendship.getUser1();

        FriendshipDto dto = new FriendshipDto();
        dto.setId(friendship.getId());
        dto.setFriendId(friend.getId());
        dto.setFriendUsername(friend.getUsername());
        dto.setFriendImage(friend.getImage());
        dto.setStatus(friendship.getStatus());
        dto.setCreatedAt(friendship.getCreatedAt());
        return dto;
    }
}
