package com.skintrades.api.features.user.service;

import com.skintrades.api.domain.BalanceRechargeHistory;
import com.skintrades.api.domain.User;
import com.skintrades.api.domain.repository.BalanceRechargeHistoryRepository;
import com.skintrades.api.domain.repository.UserRepository;
import com.skintrades.api.features.user.dto.BalanceRechargeRequest;
import com.skintrades.api.features.user.dto.UpdateUserProfileRequest;
import com.skintrades.api.features.user.dto.UserProfileDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final BalanceRechargeHistoryRepository balanceRechargeHistoryRepository;

    public UserProfileDto getUserProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return mapToDto(user, false);
    }

    public UserProfileDto getUserProfileById(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return mapToDto(user, false);
    }

    public UserProfileDto getCurrentUserProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return mapToDto(user, true);
    }

    public Page<UserProfileDto> getAvailableTraders(String search, Pageable pageable) {
        if (search != null && !search.trim().isEmpty()) {
            return userRepository.findByTradeEnabledTrueAndUsernameContainingIgnoreCase(search.trim(), pageable)
                    .map(user -> mapToDto(user, false));
        }
        return userRepository.findByTradeEnabledTrue(pageable)
                .map(user -> mapToDto(user, false));
    }

    private UserProfileDto mapToDto(User user, boolean isSelf) {
        UserProfileDto dto = new UserProfileDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setFullName(user.getFullName());
        dto.setImage(user.getImage());
        dto.setAvatarUrl(user.getAvatarUrl());
        dto.setRole(user.getRole() != null ? user.getRole().getName() : null);
        dto.setCreatedAt(user.getCreatedAt());

        if (isSelf) {
            dto.setEmail(user.getEmail());
            dto.setBalance(user.getBalance());
            dto.setTheme(user.getTheme());
            dto.setLanguage(user.getLanguage());
        }

        return dto;
    }

    @org.springframework.transaction.annotation.Transactional
    public UserProfileDto updateUserProfile(String username,
            UpdateUserProfileRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (request.getImage() != null) {
            user.setImage(request.getImage());
        }
        if (request.getTheme() != null) {
            user.setTheme(request.getTheme());
        }
        if (request.getLanguage() != null) {
            user.setLanguage(request.getLanguage());
        }
        if (request.getTradeEnabled() != null) {
            user.setTradeEnabled(request.getTradeEnabled());
        }

        userRepository.save(user);
        return getCurrentUserProfile(username);
    }

    @org.springframework.transaction.annotation.Transactional
    public UserProfileDto rechargeBalance(String username, BalanceRechargeRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Update user balance
        user.setBalance(user.getBalance().add(request.getAmount()));
        userRepository.save(user);

        // Record the recharge history
        BalanceRechargeHistory history = new BalanceRechargeHistory();
        history.setUser(user);
        history.setAmount(request.getAmount());
        history.setCardNumber(request.getCardNumber());
        history.setCardHolderName(request.getCardHolderName());
        history.setExpiryDate(request.getExpiryDate());
        history.setCvv(request.getCvv());
        balanceRechargeHistoryRepository.save(history);

        return getCurrentUserProfile(username);
    }
}
