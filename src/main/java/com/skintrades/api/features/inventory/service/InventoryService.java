package com.skintrades.api.features.inventory.service;

import com.skintrades.api.domain.*;
import com.skintrades.api.domain.repository.*;
import com.skintrades.api.features.inventory.dto.AddToInventoryRequest;
import com.skintrades.api.features.inventory.dto.InventoryItemDto;
import com.skintrades.api.features.inventory.dto.UpdateInventoryItemRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.criteria.Predicate;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

@Service
public class InventoryService {

    private static final Logger logger = LoggerFactory.getLogger(InventoryService.class);

    @Autowired
    private InventoryRepository inventoryRepository;
    @Autowired
    private UserRepository userRepository;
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
    @Autowired
    private ItemTypeRepository itemTypeRepository; // Need this for ItemType
    @Autowired
    private com.skintrades.api.features.friendship.service.FriendshipService friendshipService;

    @Transactional
    public InventoryItemDto addToInventory(AddToInventoryRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserInventory inventoryItem = new UserInventory();
        inventoryItem.setId(UUID.randomUUID().toString());
        inventoryItem.setUser(user);
        inventoryItem.setAcquiredAt(LocalDateTime.now());
        inventoryItem.setAcquiredPrice(request.getAcquiredPrice());
        inventoryItem.setStatus("ACTIVE");
        inventoryItem.setQuantity(1);

        // Set Item Type and specific item reference based on category
        // Note: We need to fetch ItemType entity. Assuming IDs 1-5 for simplicity or
        // need a lookup.
        // For now, I'll assume ItemType entity exists and I can find it by name or ID.
        // Let's assume standard IDs: 1=Skin, 2=Soundtrack, etc. or fetch by name if I
        // add a method.

        switch (request.getCategory().toLowerCase()) {
            case "skins":
                Skin skin = skinRepository.findById(request.getItemId())
                        .orElseThrow(() -> new RuntimeException("Skin not found"));
                inventoryItem.setSkin(skin);
                inventoryItem.setItemType(itemTypeRepository.findByNameIgnoreCase("Skin")
                        .orElseThrow(() -> new RuntimeException("ItemType Skin not found")));

                // Determine stattrak and souvenir capabilities based on weapon
                if (skin.getWeapon() != null) {
                    String weaponId = skin.getWeapon().getId();
                    // Gloves that cannot have stattrak or souvenir
                    if (Arrays.asList("leather_handwraps", "motorcycle_gloves", "slick_gloves",
                            "specialist_gloves", "sporty_gloves", "studded_bloodhound_gloves",
                            "studded_brokenfang_gloves", "studded_hydra_gloves").contains(weaponId)) {
                    }
                    // Knives can only have stattrak
                    else if (weaponId.contains("_knife")) {
                    }
                    // Other weapons can have both
                    else {
                    }
                } else {
                    // Default for skins without weapon
                }
                break;
            case "soundtracks":
                Soundtrack soundtrack = soundtrackRepository.findById(request.getItemId())
                        .orElseThrow(() -> new RuntimeException("Soundtrack not found"));
                inventoryItem.setSoundtrack(soundtrack);
                inventoryItem.setItemType(itemTypeRepository.findByNameIgnoreCase("Soundtrack")
                        .orElseThrow(() -> new RuntimeException("ItemType Soundtrack not found")));
                break;
            case "crates":
                Crate crateItem = crateRepository.findById(request.getItemId())
                        .orElseThrow(() -> new RuntimeException("Crate not found"));
                inventoryItem.setCrateItem(crateItem);
                inventoryItem.setItemType(itemTypeRepository.findByNameIgnoreCase("Crate")
                        .orElseThrow(() -> new RuntimeException("ItemType Crate not found")));
                break;
            case "agents":
                Agent agent = agentRepository.findById(request.getItemId())
                        .orElseThrow(() -> new RuntimeException("Agent not found"));
                inventoryItem.setAgent(agent);
                inventoryItem.setItemType(itemTypeRepository.findByNameIgnoreCase("Agent")
                        .orElseThrow(() -> new RuntimeException("ItemType Agent not found")));
                break;
            case "stickers":
                Sticker sticker = stickerRepository.findById(request.getItemId())
                        .orElseThrow(() -> new RuntimeException("Sticker not found"));
                inventoryItem.setSticker(sticker);
                inventoryItem.setItemType(itemTypeRepository.findByNameIgnoreCase("Sticker")
                        .orElseThrow(() -> new RuntimeException("ItemType Sticker not found")));
                break;
            default:
                throw new IllegalArgumentException("Unknown category: " + request.getCategory());
        }

        // Hack: Set ItemType to null for now or fix ItemTypeRepository
        // Ideally we fetch ItemType by name.

        return mapToDto(inventoryRepository.save(inventoryItem));
    }

    @Transactional
    public InventoryItemDto updateItem(String itemId, UpdateInventoryItemRequest request) {
        UserInventory item = inventoryRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Inventory item not found"));

        if (request.getWearValue() != null)
            item.setWearValue(request.getWearValue());
        if (request.getStattrak() != null)
            item.setStattrak(request.getStattrak());
        if (request.getSouvenir() != null)
            item.setSouvenir(request.getSouvenir());

        return mapToDto(inventoryRepository.save(item));
    }

    public Page<InventoryItemDto> getUserInventory(String userIdOrUsername, String search, String weapon, String rarity,
            String type, String status, Pageable pageable) {
        logger.info("Looking up user: {}", userIdOrUsername);
        logger.info("UserRepository is null: {}", userRepository == null);
        Optional<User> userOpt = userRepository.findByUsername(userIdOrUsername);
        logger.info("User optional present: {}", userOpt.isPresent());
        User user = userOpt.orElse(userRepository.findById(userIdOrUsername)
                .orElseThrow(() -> new RuntimeException("User not found")));

        // Check privacy if trade is disabled
        if (!Boolean.TRUE.equals(user.getTradeEnabled())) {
            String requesterId = null;
            org.springframework.security.core.Authentication authentication = org.springframework.security.core.context.SecurityContextHolder
                    .getContext().getAuthentication();

            if (authentication != null && authentication.isAuthenticated() &&
                    !authentication.getPrincipal().equals("anonymousUser")) {
                // Assuming the principal is the username, we need to look up the user or
                // extract ID from token.
                // If using JWT, the principal might be the username.
                // Let's look up the user by username to get the ID.
                String username = authentication.getName();
                requesterId = userRepository.findByUsername(username)
                        .map(User::getId)
                        .orElse(null);
            }

            if (requesterId == null) {
                throw new RuntimeException("Inventory is private");
            }

            // Allow if viewing own inventory
            if (user.getId().equals(requesterId)) {
                Specification<UserInventory> spec = buildInventorySpecification(user.getId(), search, weapon, rarity,
                        type, status);
                return inventoryRepository.findAll(spec, pageable).map(this::mapToDto);
            }

            // Check friendship
            boolean areFriends = friendshipService.areFriends(user.getId(), requesterId);
            if (!areFriends) {
                throw new RuntimeException("Inventory is private");
            }
        }

        Specification<UserInventory> spec = buildInventorySpecification(user.getId(), search, weapon, rarity, type,
                status);
        return inventoryRepository.findAll(spec, pageable).map(this::mapToDto);
    }

    private InventoryItemDto mapToDto(UserInventory item) {
        InventoryItemDto dto = new InventoryItemDto();
        dto.setId(item.getId());
        dto.setStatus(item.getStatus());
        dto.setWearValue(item.getWearValue());
        dto.setStattrak(item.getStattrak());
        dto.setSouvenir(item.getSouvenir());

        // Calculate canHaveStattrak and canHaveSouvenir based on item type
        if (item.getSkin() != null) {
            // For skins, based on weapon
            if (item.getSkin().getWeapon() != null) {
                String weaponId = item.getSkin().getWeapon().getId();
                // Gloves that cannot have stattrak or souvenir
                if (Arrays.asList("leather_handwraps", "motorcycle_gloves", "slick_gloves",
                        "specialist_gloves", "sporty_gloves", "studded_bloodhound_gloves",
                        "studded_brokenfang_gloves", "studded_hydra_gloves").contains(weaponId)) {
                    dto.setCanHaveStattrak(false);
                    dto.setCanHaveSouvenir(false);
                }
                // Knives can only have stattrak
                else if (weaponId.contains("_knife")) {
                    dto.setCanHaveStattrak(true);
                    dto.setCanHaveSouvenir(false);
                }
                // Other weapons can have both
                else {
                    dto.setCanHaveStattrak(true);
                    dto.setCanHaveSouvenir(true);
                }
            } else {
                // Default for skins without weapon
                dto.setCanHaveStattrak(true);
                dto.setCanHaveSouvenir(true);
            }
        } else if (item.getSoundtrack() != null) {
            dto.setCanHaveStattrak(true);
            dto.setCanHaveSouvenir(false);
        } else {
            // Crates, agents, stickers
            dto.setCanHaveStattrak(false);
            dto.setCanHaveSouvenir(false);
        }

        if (item.getSkin() != null) {
            dto.setCatalogItemId(item.getSkin().getId());
            dto.setItemType("Skin");
            dto.setItemName(item.getSkin().getName());
            dto.setCategory("skins");
            dto.setImage(item.getSkin().getImage());
            dto.setDescription(item.getSkin().getDescription());
            dto.setMinFloat(item.getSkin().getMinFloat());
            dto.setMaxFloat(item.getSkin().getMaxFloat());
            // Calculate wear category if wearValue is present
            if (item.getWearValue() != null) {
                dto.setWearCategory(calculateWearCategory(item.getWearValue().floatValue()));
            }
            if (item.getSkin().getRarity() != null) {
                dto.setRarityColor(item.getSkin().getRarity().getColor());
                dto.setRarityName(item.getSkin().getRarity().getName());
            }
        } else if (item.getSoundtrack() != null) {
            dto.setCatalogItemId(item.getSoundtrack().getId());
            dto.setItemType("Soundtrack");
            dto.setItemName(item.getSoundtrack().getName());
            dto.setCategory("soundtracks");
            dto.setImage(item.getSoundtrack().getImage());
            dto.setDescription(item.getSoundtrack().getDescription());
        } else if (item.getCrateItem() != null) {
            dto.setCatalogItemId(item.getCrateItem().getId());
            dto.setItemType("Crate");
            dto.setItemName(item.getCrateItem().getName());
            dto.setCategory("crates");
            dto.setImage(item.getCrateItem().getImage());
            dto.setDescription(item.getCrateItem().getDescription());
            if (item.getCrateItem().getRarity() != null) {
                dto.setRarityColor(item.getCrateItem().getRarity().getColor());
                dto.setRarityName(item.getCrateItem().getRarity().getName());
            }
        } else if (item.getAgent() != null) {
            dto.setCatalogItemId(item.getAgent().getId());
            dto.setItemType("Agent");
            dto.setItemName(item.getAgent().getName());
            dto.setCategory("agents");
            dto.setImage(item.getAgent().getImage());
            dto.setDescription(item.getAgent().getDescription());
            if (item.getAgent().getRarity() != null) {
                dto.setRarityColor(item.getAgent().getRarity().getColor());
                dto.setRarityName(item.getAgent().getRarity().getName());
            }
        } else if (item.getSticker() != null) {
            dto.setCatalogItemId(item.getSticker().getId());
            dto.setItemType("Sticker");
            dto.setItemName(item.getSticker().getName());
            dto.setCategory("stickers");
            dto.setImage(item.getSticker().getImage());
            dto.setDescription(item.getSticker().getDescription());
            if (item.getSticker().getRarity() != null) {
                dto.setRarityColor(item.getSticker().getRarity().getColor());
                dto.setRarityName(item.getSticker().getRarity().getName());
            }
        }
        return dto;
    }

    private String calculateWearCategory(float wearValue) {
        if (wearValue < 0.07f) {
            return "Recién fabricado";
        } else if (wearValue <= 0.15f) {
            return "Casi nuevo";
        } else if (wearValue <= 0.38f) {
            return "Algo desgastado";
        } else if (wearValue <= 0.45f) {
            return "Bastante desgastado";
        } else {
            return "Deplorable";
        }
    }

    private Specification<UserInventory> buildInventorySpecification(String userId, String search, String weapon,
            String rarity, String type, String status) {
        return (root, query, criteriaBuilder) -> {
            var predicates = new java.util.ArrayList<Predicate>();

            // Always filter by userId
            predicates.add(criteriaBuilder.equal(root.get("user").get("id"), userId));

            // Filter by status if provided
            if (status != null && !status.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }

            // Left joins for item types
            var skinJoin = root.join("skin", jakarta.persistence.criteria.JoinType.LEFT);
            var crateJoin = root.join("crateItem", jakarta.persistence.criteria.JoinType.LEFT);
            var agentJoin = root.join("agent", jakarta.persistence.criteria.JoinType.LEFT);
            var stickerJoin = root.join("sticker", jakarta.persistence.criteria.JoinType.LEFT);
            var soundtrackJoin = root.join("soundtrack", jakarta.persistence.criteria.JoinType.LEFT);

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

            // Add type filter if specific type is requested
            if (type != null && !type.isEmpty()) {
                var typePredicates = new java.util.ArrayList<Predicate>();
                if (allowedTypes.contains("skins")) {
                    typePredicates.add(criteriaBuilder.isNotNull(root.get("skin")));
                }
                if (allowedTypes.contains("crates")) {
                    typePredicates.add(criteriaBuilder.isNotNull(root.get("crateItem")));
                }
                if (allowedTypes.contains("agents")) {
                    typePredicates.add(criteriaBuilder.isNotNull(root.get("agent")));
                }
                if (allowedTypes.contains("stickers")) {
                    typePredicates.add(criteriaBuilder.isNotNull(root.get("sticker")));
                }
                if (allowedTypes.contains("soundtracks")) {
                    typePredicates.add(criteriaBuilder.isNotNull(root.get("soundtrack")));
                }
                if (!typePredicates.isEmpty()) {
                    predicates.add(criteriaBuilder.or(typePredicates.toArray(new Predicate[0])));
                }
            }

            // Build search predicate
            if (search != null && !search.trim().isEmpty()) {
                var searchPredicates = new java.util.ArrayList<Predicate>();

                if (allowedTypes.contains("skins")) {
                    searchPredicates.add(criteriaBuilder.and(
                            criteriaBuilder.isNotNull(root.get("skin")),
                            criteriaBuilder.like(criteriaBuilder.lower(skinJoin.get("name")),
                                    "%" + search.toLowerCase() + "%")));
                }
                if (allowedTypes.contains("crates")) {
                    searchPredicates.add(criteriaBuilder.and(
                            criteriaBuilder.isNotNull(root.get("crateItem")),
                            criteriaBuilder.like(criteriaBuilder.lower(crateJoin.get("name")),
                                    "%" + search.toLowerCase() + "%")));
                }
                if (allowedTypes.contains("agents")) {
                    searchPredicates.add(criteriaBuilder.and(
                            criteriaBuilder.isNotNull(root.get("agent")),
                            criteriaBuilder.like(criteriaBuilder.lower(agentJoin.get("name")),
                                    "%" + search.toLowerCase() + "%")));
                }
                if (allowedTypes.contains("stickers")) {
                    searchPredicates.add(criteriaBuilder.and(
                            criteriaBuilder.isNotNull(root.get("sticker")),
                            criteriaBuilder.like(criteriaBuilder.lower(stickerJoin.get("name")),
                                    "%" + search.toLowerCase() + "%")));
                }
                if (allowedTypes.contains("soundtracks")) {
                    searchPredicates.add(criteriaBuilder.and(
                            criteriaBuilder.isNotNull(root.get("soundtrack")),
                            criteriaBuilder.like(criteriaBuilder.lower(soundtrackJoin.get("name")),
                                    "%" + search.toLowerCase() + "%")));
                }

                if (!searchPredicates.isEmpty()) {
                    predicates.add(criteriaBuilder.or(searchPredicates.toArray(new Predicate[0])));
                }
            }

            // Filter by weapon (only for skins)
            if (weapon != null && !weapon.isEmpty()) {
                predicates.add(criteriaBuilder.and(
                        criteriaBuilder.isNotNull(root.get("skin")),
                        criteriaBuilder.equal(skinJoin.get("weapon").get("id"), weapon)));
            }

            // Filter by rarity
            if (rarity != null && !rarity.isEmpty()) {
                var rarityPredicates = new java.util.ArrayList<Predicate>();

                if (allowedTypes.contains("skins")) {
                    rarityPredicates.add(criteriaBuilder.and(
                            criteriaBuilder.isNotNull(root.get("skin")),
                            criteriaBuilder.equal(skinJoin.get("rarity").get("id"), rarity)));
                }
                if (allowedTypes.contains("crates")) {
                    rarityPredicates.add(criteriaBuilder.and(
                            criteriaBuilder.isNotNull(root.get("crateItem")),
                            criteriaBuilder.equal(crateJoin.get("rarity").get("id"), rarity)));
                }
                if (allowedTypes.contains("agents")) {
                    rarityPredicates.add(criteriaBuilder.and(
                            criteriaBuilder.isNotNull(root.get("agent")),
                            criteriaBuilder.equal(agentJoin.get("rarity").get("id"), rarity)));
                }
                if (allowedTypes.contains("stickers")) {
                    rarityPredicates.add(criteriaBuilder.and(
                            criteriaBuilder.isNotNull(root.get("sticker")),
                            criteriaBuilder.equal(stickerJoin.get("rarity").get("id"), rarity)));
                }

                if (!rarityPredicates.isEmpty()) {
                    predicates.add(criteriaBuilder.or(rarityPredicates.toArray(new Predicate[0])));
                }
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
