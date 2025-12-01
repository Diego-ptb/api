package com.skintrades.api.features.marketplace.service;

import com.skintrades.api.domain.*;
import com.skintrades.api.domain.repository.*;
import com.skintrades.api.features.marketplace.dto.CreateListingRequest;
import com.skintrades.api.features.marketplace.dto.ListingDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class MarketplaceService {

    @Autowired
    private ListingRepository listingRepository;
    @Autowired
    private InventoryRepository inventoryRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private MarketplaceViewRepository viewRepository;
    @Autowired
    private SaleHistoryRepository saleHistoryRepository;
    @Autowired
    private SkinRepository skinRepository;
    @Autowired
    private SoundtrackRepository soundtrackRepository;
    @Autowired
    private CrateRepository crateRepository;
    @Autowired
    private AgentRepository agentRepository;
    @Autowired
    private StickerRepository stickerRepository;

    @Transactional
    public ListingDto createListing(CreateListingRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        UserInventory item = inventoryRepository.findById(request.getInventoryItemId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));

        if (!item.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Item does not belong to user");
        }

        item.lock(); // Lock item to prevent double listing
        inventoryRepository.save(item);

        Listing listing = new Listing();
        listing.setId(UUID.randomUUID().toString());
        listing.setUser(user);
        listing.setInventoryItem(item);
        listing.setPrice(request.getPrice());
        listing.setCurrency("USD");
        listing.setStatus("ACTIVE");

        Listing savedListing = listingRepository.save(listing);
        return mapToDetailedDto(savedListing);
    }

    public Page<ListingDto> getActiveListings(String search, String weapon, String rarity, String type, String team,
            Pageable pageable) {
        Specification<Listing> spec = Specification
                .<Listing>where((root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("status"), "ACTIVE"))
                .and(buildItemFilterSpecification(search, weapon, rarity, type, team));
        return listingRepository.findAll(spec, pageable).map(this::mapToDto);
    }

    public ListingDto getListingById(String listingId) {
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new RuntimeException("Listing not found"));
        return mapToDetailedDto(listing);
    }

    public Page<ListingDto> getUserListings(String userId, String status, Pageable pageable) {
        if (status != null && !status.isEmpty()) {
            return listingRepository.findByUserIdAndStatus(userId, status, pageable).map(this::mapToDto);
        }
        return listingRepository.findByUserIdAndStatus(userId, "ACTIVE", pageable).map(this::mapToDto);
    }

    private ListingDto mapToDto(Listing listing) {
        ListingDto dto = new ListingDto();
        dto.setId(listing.getId());
        dto.setSellerName(listing.getUser().getUsername());
        dto.setPrice(listing.getPrice());
        dto.setCreatedAt(listing.getCreatedAt());

        UserInventory item = listing.getInventoryItem();
        if (item.getSkin() != null) {
            dto.setItemName(item.getSkin().getName());
            dto.setItemImage(item.getSkin().getImage());
            dto.setRarityColor(item.getSkin().getRarity() != null ? item.getSkin().getRarity().getColor() : null);
            dto.setRarityName(item.getSkin().getRarity() != null ? item.getSkin().getRarity().getName() : null);
        } else if (item.getSoundtrack() != null) {
            dto.setItemName(item.getSoundtrack().getName());
            dto.setItemImage(item.getSoundtrack().getImage());
            dto.setRarityColor(null);
            dto.setRarityName(null);
        } else if (item.getCrateItem() != null) {
            dto.setItemName(item.getCrateItem().getName());
            dto.setItemImage(item.getCrateItem().getImage());
            dto.setRarityColor(
                    item.getCrateItem().getRarity() != null ? item.getCrateItem().getRarity().getColor() : null);
            dto.setRarityName(
                    item.getCrateItem().getRarity() != null ? item.getCrateItem().getRarity().getName() : null);
        } else if (item.getAgent() != null) {
            dto.setItemName(item.getAgent().getName());
            dto.setItemImage(item.getAgent().getImage());
            dto.setRarityColor(item.getAgent().getRarity() != null ? item.getAgent().getRarity().getColor() : null);
            dto.setRarityName(item.getAgent().getRarity() != null ? item.getAgent().getRarity().getName() : null);
        } else if (item.getSticker() != null) {
            dto.setItemName(item.getSticker().getName());
            dto.setItemImage(item.getSticker().getImage());
            dto.setRarityColor(item.getSticker().getRarity() != null ? item.getSticker().getRarity().getColor() : null);
            dto.setRarityName(item.getSticker().getRarity() != null ? item.getSticker().getRarity().getName() : null);
        }

        return dto;
    }

    private ListingDto mapToDetailedDto(Listing listing) {
        ListingDto dto = new ListingDto();
        dto.setId(listing.getId());
        dto.setSellerName(listing.getUser().getUsername());
        dto.setPrice(listing.getPrice());
        dto.setCreatedAt(listing.getCreatedAt());
        dto.setStatus(listing.getStatus());

        UserInventory item = listing.getInventoryItem();
        if (item.getSkin() != null) {
            dto.setItemName(item.getSkin().getName());
            dto.setItemImage(item.getSkin().getImage());
            dto.setMinFloat(item.getSkin().getMinFloat());
            dto.setMaxFloat(item.getSkin().getMaxFloat());
            dto.setWearValue(item.getWearValue());
            dto.setWearCategory(calculateWearCategory(item.getWearValue(), item.getSkin().getMinFloat(),
                    item.getSkin().getMaxFloat()));
            dto.setRarityColor(item.getSkin().getRarity() != null ? item.getSkin().getRarity().getColor() : null);
            dto.setRarityName(item.getSkin().getRarity() != null ? item.getSkin().getRarity().getName() : null);
        } else if (item.getSoundtrack() != null) {
            dto.setItemName(item.getSoundtrack().getName());
            dto.setItemImage(item.getSoundtrack().getImage());
            dto.setRarityColor(null);
            dto.setRarityName(null);
        } else if (item.getCrateItem() != null) {
            dto.setItemName(item.getCrateItem().getName());
            dto.setItemImage(item.getCrateItem().getImage());
            dto.setRarityColor(
                    item.getCrateItem().getRarity() != null ? item.getCrateItem().getRarity().getColor() : null);
            dto.setRarityName(
                    item.getCrateItem().getRarity() != null ? item.getCrateItem().getRarity().getName() : null);
        } else if (item.getAgent() != null) {
            dto.setItemName(item.getAgent().getName());
            dto.setItemImage(item.getAgent().getImage());
            dto.setRarityColor(item.getAgent().getRarity() != null ? item.getAgent().getRarity().getColor() : null);
            dto.setRarityName(item.getAgent().getRarity() != null ? item.getAgent().getRarity().getName() : null);
        } else if (item.getSticker() != null) {
            dto.setItemName(item.getSticker().getName());
            dto.setItemImage(item.getSticker().getImage());
            dto.setRarityColor(item.getSticker().getRarity() != null ? item.getSticker().getRarity().getColor() : null);
            dto.setRarityName(item.getSticker().getRarity() != null ? item.getSticker().getRarity().getName() : null);
        }

        return dto;
    }

    private String calculateWearCategory(BigDecimal wearValue, Float minFloat, Float maxFloat) {
        if (wearValue == null || minFloat == null || maxFloat == null) {
            return null;
        }
        float range = maxFloat - minFloat;
        float position = (wearValue.floatValue() - minFloat) / range;
        if (position <= 0.07)
            return "Factory New";
        if (position <= 0.15)
            return "Minimal Wear";
        if (position <= 0.38)
            return "Field-Tested";
        if (position <= 0.45)
            return "Well-Worn";
        return "Battle-Scarred";
    }

    @Transactional
    public void buyListing(String listingId, String buyerId) {
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing not found"));

        if (!"ACTIVE".equals(listing.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Listing is not active");
        }

        User buyer = userRepository.findById(buyerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Buyer not found"));

        if (listing.getUser().getId().equals(buyer.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot buy your own listing");
        }

        // Check if buyer has sufficient balance
        BigDecimal remainingBalance = buyer.getBalance().subtract(listing.getPrice());
        if (remainingBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient balance");
        }

        // Transfer Money
        User seller = listing.getUser();
        buyer.setBalance(buyer.getBalance().subtract(listing.getPrice()));
        seller.setBalance(seller.getBalance().add(listing.getPrice()));

        userRepository.save(buyer);
        userRepository.save(seller);

        // Transfer Item
        UserInventory item = listing.getInventoryItem();
        item.setUser(buyer);
        item.unlock();
        item.setTransferredAt(LocalDateTime.now());
        inventoryRepository.save(item);

        // Close Listing
        listing.setStatus("SOLD");
        listing.setBuyer(buyer);
        listing.setSoldAt(LocalDateTime.now());
        listingRepository.save(listing);

        // Log sale to history
        logSaleToHistory(item, listing.getPrice());
    }

    private void logSaleToHistory(UserInventory item, java.math.BigDecimal price) {
        SaleHistory sale = new SaleHistory();
        sale.setId(UUID.randomUUID().toString());
        sale.setPrice(price);

        if (item.getSkin() != null) {
            sale.setItemType("Skin");
            sale.setCatalogItemId(item.getSkin().getId());
            sale.setWearValue(item.getWearValue());
        } else if (item.getSoundtrack() != null) {
            sale.setItemType("Soundtrack");
            sale.setCatalogItemId(item.getSoundtrack().getId());
        } else if (item.getCrateItem() != null) {
            sale.setItemType("Crate");
            sale.setCatalogItemId(item.getCrateItem().getId());
        } else if (item.getAgent() != null) {
            sale.setItemType("Agent");
            sale.setCatalogItemId(item.getAgent().getId());
        } else if (item.getSticker() != null) {
            sale.setItemType("Sticker");
            sale.setCatalogItemId(item.getSticker().getId());
        }

        saleHistoryRepository.save(sale);
    }

    public String[] getItemTypeAndIdFromListing(String listingId) {
        Listing listing = listingRepository.findById(listingId).orElse(null);
        if (listing != null) {
            return getItemTypeAndId(listing.getInventoryItem());
        }
        return new String[] { null, null };
    }

    private String[] getItemTypeAndId(UserInventory item) {
        if (item.getSkin() != null) {
            return new String[] { "Skin", item.getSkin().getId() };
        } else if (item.getSoundtrack() != null) {
            return new String[] { "Soundtrack", item.getSoundtrack().getId() };
        } else if (item.getCrateItem() != null) {
            return new String[] { "Crate", item.getCrateItem().getId() };
        } else if (item.getAgent() != null) {
            return new String[] { "Agent", item.getAgent().getId() };
        } else if (item.getSticker() != null) {
            return new String[] { "Sticker", item.getSticker().getId() };
        }
        return new String[] { null, null };
    }

    @Transactional
    public void trackView(String itemType, String itemId, String userId, String ipAddress) {
        // Don't track views for own listings
        if ("listing".equals(itemType) && userId != null && itemId != null) {
            Listing listing = listingRepository.findById(itemId).orElse(null);
            if (listing != null && listing.getUser().getId().equals(userId)) {
                return; // Don't track view for own listing
            }
        }

        MarketplaceView view = new MarketplaceView();
        view.setId(UUID.randomUUID().toString());
        view.setItemType(itemType);
        view.setCatalogItemId(itemId);
        view.setIpAddress(ipAddress);

        if (userId != null) {
            userRepository.findById(userId).ifPresent(view::setUser);
        }

        viewRepository.save(view);
    }

    public java.util.List<com.skintrades.api.features.marketplace.dto.MostViewedItemDto> getMostViewed(int limit) {
        java.util.List<Object[]> results = viewRepository.findMostViewed();
        java.util.List<com.skintrades.api.features.marketplace.dto.MostViewedItemDto> dtos = new java.util.ArrayList<>();

        for (int i = 0; i < Math.min(limit, results.size()); i++) {
            Object[] row = results.get(i);
            String itemType = (String) row[0];
            String itemId = (String) row[1];
            Long viewCount = (Long) row[2];

            com.skintrades.api.features.marketplace.dto.MostViewedItemDto dto = new com.skintrades.api.features.marketplace.dto.MostViewedItemDto();
            dto.setItemType(itemType);
            dto.setItemId(itemId);
            dto.setViewCount(viewCount);

            // Fetch item details
            switch (itemType.toLowerCase()) {
                case "listing":
                    listingRepository.findById(itemId).ifPresent(listing -> {
                        UserInventory inv = listing.getInventoryItem();
                        if (inv.getSkin() != null) {
                            dto.setItemName(inv.getSkin().getName());
                            dto.setImage(inv.getSkin().getImage());
                            if (inv.getSkin().getRarity() != null) {
                                dto.setRarityName(inv.getSkin().getRarity().getName());
                                dto.setRarityColor(inv.getSkin().getRarity().getColor());
                            }
                        } else if (inv.getSoundtrack() != null) {
                            dto.setItemName(inv.getSoundtrack().getName());
                            dto.setImage(inv.getSoundtrack().getImage());
                        } else if (inv.getCrateItem() != null) {
                            dto.setItemName(inv.getCrateItem().getName());
                            dto.setImage(inv.getCrateItem().getImage());
                        } else if (inv.getAgent() != null) {
                            dto.setItemName(inv.getAgent().getName());
                            dto.setImage(inv.getAgent().getImage());
                        } else if (inv.getSticker() != null) {
                            dto.setItemName(inv.getSticker().getName());
                            dto.setImage(inv.getSticker().getImage());
                        }
                    });
                    break;
                case "skin":
                    skinRepository.findById(itemId).ifPresent(skin -> {
                        dto.setItemName(skin.getName());
                        dto.setImage(skin.getImage());
                        if (skin.getRarity() != null) {
                            dto.setRarityName(skin.getRarity().getName());
                            dto.setRarityColor(skin.getRarity().getColor());
                        }
                    });
                    break;
                case "soundtrack":
                    soundtrackRepository.findById(itemId).ifPresent(st -> {
                        dto.setItemName(st.getName());
                        dto.setImage(st.getImage());
                    });
                    break;
                case "crate":
                    crateRepository.findById(itemId).ifPresent(crate -> {
                        dto.setItemName(crate.getName());
                        dto.setImage(crate.getImage());
                    });
                    break;
                case "agent":
                    agentRepository.findById(itemId).ifPresent(agent -> {
                        dto.setItemName(agent.getName());
                        dto.setImage(agent.getImage());
                    });
                    break;
                case "sticker":
                    stickerRepository.findById(itemId).ifPresent(sticker -> {
                        dto.setItemName(sticker.getName());
                        dto.setImage(sticker.getImage());
                    });
                    break;
            }

            dtos.add(dto);
        }

        return dtos;
    }

    public java.util.List<com.skintrades.api.features.marketplace.dto.PriceHistoryDto> getPriceHistory(String itemType,
            String itemId, int limit) {
        org.springframework.data.domain.PageRequest pageRequest = org.springframework.data.domain.PageRequest.of(0,
                limit);
        java.util.List<SaleHistory> sales = saleHistoryRepository
                .findByItemTypeAndCatalogItemIdOrderBySoldAtDesc(itemType, itemId, pageRequest);

        return sales.stream().map(sale -> {
            com.skintrades.api.features.marketplace.dto.PriceHistoryDto dto = new com.skintrades.api.features.marketplace.dto.PriceHistoryDto();
            dto.setPrice(sale.getPrice());
            dto.setWearValue(sale.getWearValue());
            dto.setSoldAt(sale.getSoldAt());
            return dto;
        }).collect(java.util.stream.Collectors.toList());
    }

    public java.math.BigDecimal getSuggestedPrice(String itemType, String itemId) {
        java.math.BigDecimal avgPrice = saleHistoryRepository.findAveragePriceByItemTypeAndCatalogItemId(itemType,
                itemId);
        return avgPrice != null ? avgPrice : java.math.BigDecimal.ZERO;
    }

    @Transactional
    public void cancelListing(String listingId, String userId) {
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        boolean isAdmin = user.getRole() != null && "ADMINISTRATOR".equals(user.getRole().getName());

        if (!isAdmin && !listing.getUser().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not authorized to cancel this listing");
        }

        if (!"ACTIVE".equals(listing.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Listing is not active");
        }

        // Unlock Item
        UserInventory item = listing.getInventoryItem();
        item.unlock();
        inventoryRepository.save(item);

        // Cancel Listing
        listing.setStatus("CANCELLED");
        listingRepository.save(listing);
    }

    private Specification<Listing> buildItemFilterSpecification(String search, String weapon, String rarity,
            String type, String team) {
        return (root, query, criteriaBuilder) -> {
            var predicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();

            // Only active listings
            predicates.add(criteriaBuilder.equal(root.get("status"), "ACTIVE"));

            // Join with inventoryItem
            var inventoryItem = root.join("inventoryItem");

            // Left joins for item types
            var skinJoin = inventoryItem.join("skin", JoinType.LEFT);
            var crateJoin = inventoryItem.join("crateItem", JoinType.LEFT);
            var agentJoin = inventoryItem.join("agent", JoinType.LEFT);
            var stickerJoin = inventoryItem.join("sticker", JoinType.LEFT);
            var soundtrackJoin = inventoryItem.join("soundtrack", JoinType.LEFT);

            // Determine which item types to include based on type parameter
            var allowedTypes = new java.util.HashSet<String>();
            if (type == null || type.isEmpty()) {
                allowedTypes.add("skins");
                allowedTypes.add("crates");
                allowedTypes.add("agents");
                allowedTypes.add("stickers");
                allowedTypes.add("soundtracks");
            } else {
                switch (type.toLowerCase()) {
                    case "skins" -> allowedTypes.add("skins");
                    case "crates" -> allowedTypes.add("crates");
                    case "agents" -> allowedTypes.add("agents");
                    case "stickers" -> allowedTypes.add("stickers");
                    case "soundtracks" -> allowedTypes.add("soundtracks");
                    default -> {
                        // If unknown type, include all
                        allowedTypes.add("skins");
                        allowedTypes.add("crates");
                        allowedTypes.add("agents");
                        allowedTypes.add("stickers");
                        allowedTypes.add("soundtracks");
                    }
                }
            }

            // Build search predicate
            if (search != null && !search.trim().isEmpty()) {
                if (type == null) {
                    // When no type is specified, use COALESCE-like logic with CASE to search across
                    // all item types
                    @SuppressWarnings("unchecked")
                    var nameExpr = (Expression<String>) criteriaBuilder.<String>selectCase()
                            .when(criteriaBuilder.isNotNull(skinJoin.get("name")), skinJoin.get("name"))
                            .when(criteriaBuilder.isNotNull(crateJoin.get("name")), crateJoin.get("name"))
                            .when(criteriaBuilder.isNotNull(agentJoin.get("name")), agentJoin.get("name"))
                            .when(criteriaBuilder.isNotNull(stickerJoin.get("name")), stickerJoin.get("name"))
                            .when(criteriaBuilder.isNotNull(soundtrackJoin.get("name")), soundtrackJoin.get("name"))
                            .otherwise((String) null);
                    predicates.add(
                            criteriaBuilder.like(criteriaBuilder.lower(nameExpr), "%" + search.toLowerCase() + "%"));
                } else {
                    // When type is specified, search only within allowed types using OR
                    var searchPredicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();

                    if (allowedTypes.contains("skins")) {
                        searchPredicates.add(criteriaBuilder.and(
                                criteriaBuilder.isNotNull(inventoryItem.get("skin")),
                                criteriaBuilder.like(criteriaBuilder.lower(inventoryItem.get("skin").get("name")),
                                        "%" + search.toLowerCase() + "%")));
                    }
                    if (allowedTypes.contains("crates")) {
                        searchPredicates.add(criteriaBuilder.and(
                                criteriaBuilder.isNotNull(inventoryItem.get("crateItem")),
                                criteriaBuilder.like(criteriaBuilder.lower(inventoryItem.get("crateItem").get("name")),
                                        "%" + search.toLowerCase() + "%")));
                    }
                    if (allowedTypes.contains("agents")) {
                        searchPredicates.add(criteriaBuilder.and(
                                criteriaBuilder.isNotNull(inventoryItem.get("agent")),
                                criteriaBuilder.like(criteriaBuilder.lower(inventoryItem.get("agent").get("name")),
                                        "%" + search.toLowerCase() + "%")));
                    }
                    if (allowedTypes.contains("stickers")) {
                        searchPredicates.add(criteriaBuilder.and(
                                criteriaBuilder.isNotNull(inventoryItem.get("sticker")),
                                criteriaBuilder.like(criteriaBuilder.lower(inventoryItem.get("sticker").get("name")),
                                        "%" + search.toLowerCase() + "%")));
                    }
                    if (allowedTypes.contains("soundtracks")) {
                        searchPredicates.add(criteriaBuilder.and(
                                criteriaBuilder.isNotNull(inventoryItem.get("soundtrack")),
                                criteriaBuilder.like(criteriaBuilder.lower(inventoryItem.get("soundtrack").get("name")),
                                        "%" + search.toLowerCase() + "%")));
                    }

                    if (!searchPredicates.isEmpty()) {
                        predicates.add(criteriaBuilder
                                .or(searchPredicates.toArray(new jakarta.persistence.criteria.Predicate[0])));
                    }
                }
            }

            // Build filter predicates for allowed types
            var itemTypePredicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();

            if (allowedTypes.contains("skins")) {
                var skinPredicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();
                skinPredicates.add(criteriaBuilder.isNotNull(inventoryItem.get("skin")));

                if (rarity != null && !rarity.isEmpty()) {
                    skinPredicates
                            .add(criteriaBuilder.equal(inventoryItem.get("skin").get("rarity").get("id"), rarity));
                }
                if (weapon != null && !weapon.isEmpty()) {
                    skinPredicates
                            .add(criteriaBuilder.equal(inventoryItem.get("skin").get("weapon").get("id"), weapon));
                }
                if (team != null && !team.isEmpty()) {
                    skinPredicates.add(criteriaBuilder.equal(inventoryItem.get("skin").get("team").get("id"), team));
                }

                itemTypePredicates.add(
                        criteriaBuilder.and(skinPredicates.toArray(new jakarta.persistence.criteria.Predicate[0])));
            }

            if (allowedTypes.contains("crates")) {
                var cratePredicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();
                cratePredicates.add(criteriaBuilder.isNotNull(inventoryItem.get("crateItem")));

                if (rarity != null && !rarity.isEmpty()) {
                    cratePredicates
                            .add(criteriaBuilder.equal(inventoryItem.get("crateItem").get("rarity").get("id"), rarity));
                }

                itemTypePredicates.add(
                        criteriaBuilder.and(cratePredicates.toArray(new jakarta.persistence.criteria.Predicate[0])));
            }

            if (allowedTypes.contains("agents")) {
                var agentPredicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();
                agentPredicates.add(criteriaBuilder.isNotNull(inventoryItem.get("agent")));

                if (rarity != null && !rarity.isEmpty()) {
                    agentPredicates
                            .add(criteriaBuilder.equal(inventoryItem.get("agent").get("rarity").get("id"), rarity));
                }
                if (team != null && !team.isEmpty()) {
                    agentPredicates.add(criteriaBuilder.equal(inventoryItem.get("agent").get("team").get("id"), team));
                }

                itemTypePredicates.add(
                        criteriaBuilder.and(agentPredicates.toArray(new jakarta.persistence.criteria.Predicate[0])));
            }

            if (allowedTypes.contains("stickers")) {
                var stickerPredicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();
                stickerPredicates.add(criteriaBuilder.isNotNull(inventoryItem.get("sticker")));

                if (rarity != null && !rarity.isEmpty()) {
                    stickerPredicates
                            .add(criteriaBuilder.equal(inventoryItem.get("sticker").get("rarity").get("id"), rarity));
                }

                itemTypePredicates.add(
                        criteriaBuilder.and(stickerPredicates.toArray(new jakarta.persistence.criteria.Predicate[0])));
            }

            if (allowedTypes.contains("soundtracks")) {
                var soundtrackPredicates = new java.util.ArrayList<jakarta.persistence.criteria.Predicate>();
                soundtrackPredicates.add(criteriaBuilder.isNotNull(inventoryItem.get("soundtrack")));

                itemTypePredicates.add(criteriaBuilder
                        .and(soundtrackPredicates.toArray(new jakarta.persistence.criteria.Predicate[0])));
            }

            // If we have item type predicates, add them
            if (!itemTypePredicates.isEmpty()) {
                predicates.add(
                        criteriaBuilder.or(itemTypePredicates.toArray(new jakarta.persistence.criteria.Predicate[0])));
            }

            return criteriaBuilder.and(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
        };
    }
}
