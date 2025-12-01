package com.skintrades.api.domain.repository;

import com.skintrades.api.domain.TradeOffer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TradeOfferRepository extends JpaRepository<TradeOffer, String> {
}
