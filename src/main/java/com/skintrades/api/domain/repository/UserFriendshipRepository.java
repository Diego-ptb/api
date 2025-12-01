package com.skintrades.api.domain.repository;

import com.skintrades.api.domain.UserFriendship;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserFriendshipRepository extends JpaRepository<UserFriendship, String> {

    @Query("SELECT f FROM UserFriendship f WHERE (f.user1.id = :userId OR f.user2.id = :userId) AND f.status = 'ACCEPTED'")
    List<UserFriendship> findAcceptedFriendships(String userId);

    @Query("SELECT f FROM UserFriendship f WHERE ((f.user1.id = :user1Id AND f.user2.id = :user2Id) OR (f.user1.id = :user2Id AND f.user2.id = :user1Id))")
    Optional<UserFriendship> findByBothUsers(String user1Id, String user2Id);

    @Query("SELECT f FROM UserFriendship f WHERE f.user2.id = :userId AND f.status = 'PENDING'")
    List<UserFriendship> findPendingRequestsForUser(String userId);
}
