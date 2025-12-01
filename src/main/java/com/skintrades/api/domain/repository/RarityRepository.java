package com.skintrades.api.domain.repository;

import com.skintrades.api.domain.Rarity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RarityRepository extends JpaRepository<Rarity, String> {
}