package com.skintrades.api.domain.repository;

import com.skintrades.api.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByUsername(String username);

    org.springframework.data.domain.Page<User> findByTradeEnabledTrue(
            org.springframework.data.domain.Pageable pageable);

    org.springframework.data.domain.Page<User> findByTradeEnabledTrueAndUsernameContainingIgnoreCase(
            String username, org.springframework.data.domain.Pageable pageable);
}
