package com.skintrades.api.features.trade.service;

import com.skintrades.api.domain.*;
import com.skintrades.api.domain.repository.*;
import com.skintrades.api.features.trade.dto.TradeRequestDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@lombok.RequiredArgsConstructor
public class TradeService {

    private final TradeRepository tradeRepository;
    private final TradeOfferRepository tradeOfferRepository;
    private final UserRepository userRepository;
    private final InventoryRepository inventoryRepository;
    private final com.skintrades.api.features.friendship.service.FriendshipService friendshipService;
    // private final ApplicationEventPublisher eventPublisher; // Not used in
    // service yet, but was in test. Removing from test if not needed or adding here
    // if needed.

    @Transactional
    public Trade createTrade(TradeRequestDto request) {
        User initiator = userRepository.findById(request.getInitiatorId())
                .orElseThrow(() -> new RuntimeException("Initiator not found"));
        User target = userRepository.findById(request.getTargetId())
                .or(() -> userRepository.findByUsername(request.getTargetId()))
                .orElseThrow(() -> new RuntimeException("Target not found"));

        // Check if target accepts trades
        if (!Boolean.TRUE.equals(target.getTradeEnabled())) {
            // Check if they are friends
            boolean areFriends = friendshipService.areFriends(initiator.getId(), target.getId());
            if (!areFriends) {
                throw new RuntimeException("User does not accept trades from non-friends");
            }
        }

        Trade trade = new Trade();
        trade.setId(UUID.randomUUID().toString());
        trade.setInitiator(initiator);
        trade.setTarget(target);
        trade.setStatus("PENDING");
        trade.setMessage(request.getMessage());

        List<TradeOffer> offers = new ArrayList<>();

        // Process Initiator Items
        for (String itemId : request.getInitiatorItemIds()) {
            UserInventory item = inventoryRepository.findById(itemId)
                    .orElseThrow(() -> new RuntimeException("Item not found: " + itemId));
            if (!item.getUser().getId().equals(initiator.getId())) {
                throw new RuntimeException("Item does not belong to initiator");
            }
            item.lock();
            inventoryRepository.save(item);

            TradeOffer offer = new TradeOffer();
            offer.setId(UUID.randomUUID().toString());
            offer.setTrade(trade);
            offer.setUser(initiator);
            offer.setInventoryItem(item);
            offer.setOfferType("OFFER");
            offers.add(offer);
        }

        // Process Target Items
        for (String itemId : request.getTargetItemIds()) {
            UserInventory item = inventoryRepository.findById(itemId)
                    .orElseThrow(() -> new RuntimeException("Item not found: " + itemId));
            if (!item.getUser().getId().equals(target.getId())) {
                throw new RuntimeException("Item does not belong to target");
            }
            item.lock();
            inventoryRepository.save(item);

            TradeOffer offer = new TradeOffer();
            offer.setId(UUID.randomUUID().toString());
            offer.setTrade(trade);
            offer.setUser(target);
            offer.setInventoryItem(item);
            offer.setOfferType("REQUEST"); // From initiator perspective, this is a request
            offers.add(offer);
        }

        trade.setOffers(offers);
        return tradeRepository.save(trade);
    }

    public org.springframework.data.domain.Page<Trade> getUserTrades(String userId, String status,
            org.springframework.data.domain.Pageable pageable) {
        if (status != null && !status.isEmpty()) {
            return tradeRepository.findByUserIdAndStatus(userId, status, pageable);
        }
        return tradeRepository.findByUserId(userId, pageable);
    }

    @Transactional
    public Trade acceptTrade(String tradeId, String userId) {
        Trade trade = tradeRepository.findById(tradeId)
                .orElseThrow(() -> new RuntimeException("Trade not found"));

        if (!trade.getTarget().getId().equals(userId)) {
            throw new RuntimeException("Only target can accept trade");
        }

        if (!"PENDING".equals(trade.getStatus())) {
            throw new RuntimeException("Trade is not pending");
        }

        // Execute Trade
        for (TradeOffer offer : trade.getOffers()) {
            UserInventory item = offer.getInventoryItem();
            if (item != null) {
                // Swap owner
                User newOwner = item.getUser().getId().equals(trade.getInitiator().getId())
                        ? trade.getTarget()
                        : trade.getInitiator();

                item.setUser(newOwner);
                item.unlock(); // Set status to ACTIVE
                item.setTransferredAt(LocalDateTime.now());
                inventoryRepository.save(item);
            }
        }

        trade.setStatus("COMPLETED");
        trade.setCompletedAt(LocalDateTime.now());
        return tradeRepository.save(trade);
    }

    @Transactional
    public Trade declineTrade(String tradeId, String userId) {
        Trade trade = tradeRepository.findById(tradeId)
                .orElseThrow(() -> new RuntimeException("Trade not found"));

        // Allow both to decline/cancel?
        if (!trade.getTarget().getId().equals(userId) && !trade.getInitiator().getId().equals(userId)) {
            throw new RuntimeException("Not authorized");
        }

        if (!"PENDING".equals(trade.getStatus())) {
            throw new RuntimeException("Trade is not pending");
        }

        unlockItems(trade);

        trade.setStatus("DECLINED");
        return tradeRepository.save(trade);
    }

    private void unlockItems(Trade trade) {
        for (TradeOffer offer : trade.getOffers()) {
            UserInventory item = offer.getInventoryItem();
            if (item != null) {
                item.unlock();
                inventoryRepository.save(item);
            }
        }
    }
}
