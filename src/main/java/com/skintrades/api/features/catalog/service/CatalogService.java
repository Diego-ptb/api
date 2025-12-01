package com.skintrades.api.features.catalog.service;

import com.skintrades.api.domain.*;
import com.skintrades.api.domain.repository.*;
import com.skintrades.api.features.catalog.dto.CatalogCategoryDto;
import com.skintrades.api.features.catalog.dto.CatalogItemSummaryDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import jakarta.persistence.criteria.Predicate;
import java.util.List;
import java.util.Map;

@Service
public class CatalogService {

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

    public List<CatalogCategoryDto> getCategories() {
        return List.of(
                new CatalogCategoryDto("skins", "Skins", "/api/catalog/skins"),
                new CatalogCategoryDto("soundtracks", "Soundtracks", "/api/catalog/soundtracks"),
                new CatalogCategoryDto("crates", "Crates", "/api/catalog/crates"),
                new CatalogCategoryDto("agents", "Agents", "/api/catalog/agents"),
                new CatalogCategoryDto("stickers", "Stickers", "/api/catalog/stickers"));
    }

    public Page<CatalogItemSummaryDto> getItemsByCategory(String category, String search, String weapon, String rarity,
            String type, String effect, String team, Pageable pageable) {
        switch (category.toLowerCase()) {
            case "skins":
                Specification<Skin> skinSpec = buildSkinSpecification(search, weapon, rarity);
                return skinRepository.findAll(skinSpec, pageable).map(this::mapSkinToSummary);
            case "soundtracks":
                Specification<Soundtrack> soundtrackSpec = buildSoundtrackSpecification(search);
                return soundtrackRepository.findAll(soundtrackSpec, pageable).map(this::mapSoundtrackToSummary);
            case "crates":
                Specification<Crate> crateSpec = buildCrateSpecification(search, type, rarity);
                return crateRepository.findAll(crateSpec, pageable).map(this::mapCrateToSummary);
            case "agents":
                Specification<Agent> agentSpec = buildAgentSpecification(search, team, rarity);
                return agentRepository.findAll(agentSpec, pageable).map(this::mapAgentToSummary);
            case "stickers":
                Specification<Sticker> stickerSpec = buildStickerSpecification(search, rarity, effect, type);
                return stickerRepository.findAll(stickerSpec, pageable).map(this::mapStickerToSummary);
            default:
                throw new IllegalArgumentException("Unknown category: " + category);
        }
    }

    public Object getItemDetail(String category, String id) {
        switch (category.toLowerCase()) {
            case "skins":
                return skinRepository.findById(id).orElseThrow(() -> new RuntimeException("Item not found"));
            case "soundtracks":
                return soundtrackRepository.findById(id).orElseThrow(() -> new RuntimeException("Item not found"));
            case "crates":
                return crateRepository.findById(id).orElseThrow(() -> new RuntimeException("Item not found"));
            case "agents":
                return agentRepository.findById(id).orElseThrow(() -> new RuntimeException("Item not found"));
            case "stickers":
                return stickerRepository.findById(id).orElseThrow(() -> new RuntimeException("Item not found"));
            default:
                throw new IllegalArgumentException("Unknown category: " + category);
        }
    }

    private Specification<Skin> buildSkinSpecification(String search, String weapon, String rarity) {
        return (root, query, criteriaBuilder) -> {
            var predicates = new java.util.ArrayList<Predicate>();

            if (search != null && !search.isEmpty()) {
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("name")),
                        "%" + search.toLowerCase() + "%"));
            }
            if (weapon != null && !weapon.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("weapon").get("id"), weapon));
            }
            if (rarity != null && !rarity.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("rarity").get("id"), rarity));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Specification<Soundtrack> buildSoundtrackSpecification(String search) {
        return (root, query, criteriaBuilder) -> {
            if (search == null || search.isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), "%" + search.toLowerCase() + "%");
        };
    }

    private Specification<Crate> buildCrateSpecification(String search, String type, String rarity) {
        return (root, query, criteriaBuilder) -> {
            var predicates = new java.util.ArrayList<Predicate>();

            if (search != null && !search.isEmpty()) {
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("name")),
                        "%" + search.toLowerCase() + "%"));
            }
            if (type != null && !type.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("type"), type));
            }
            if (rarity != null && !rarity.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("rarity").get("id"), rarity));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Specification<Agent> buildAgentSpecification(String search, String team, String rarity) {
        return (root, query, criteriaBuilder) -> {
            var predicates = new java.util.ArrayList<Predicate>();

            if (search != null && !search.isEmpty()) {
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("name")),
                        "%" + search.toLowerCase() + "%"));
            }
            if (team != null && !team.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("team").get("id"), team));
            }
            if (rarity != null && !rarity.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("rarity").get("id"), rarity));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Specification<Sticker> buildStickerSpecification(String search, String rarity, String effect, String type) {
        return (root, query, criteriaBuilder) -> {
            var predicates = new java.util.ArrayList<Predicate>();

            if (search != null && !search.isEmpty()) {
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("name")),
                        "%" + search.toLowerCase() + "%"));
            }
            if (rarity != null && !rarity.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("rarity").get("id"), rarity));
            }
            // Effect filter removed as graffitis are not used
            if (type != null && !type.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("type"), type));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private CatalogItemSummaryDto mapSkinToSummary(Skin skin) {
        Map<String, Object> meta = new java.util.HashMap<>();
        if (skin.getWeapon() != null)
            meta.put("weapon", skin.getWeapon().getName());
        if (skin.getTeam() != null)
            meta.put("team", skin.getTeam().getName());
        return new CatalogItemSummaryDto(skin.getId(), skin.getName(), skin.getImage(), skin.getPrice(),
                skin.getRarity() != null ? skin.getRarity().getColor() : null,
                skin.getRarity() != null ? skin.getRarity().getName() : null, meta);
    }

    private CatalogItemSummaryDto mapSoundtrackToSummary(Soundtrack item) {
        Map<String, Object> meta = new java.util.HashMap<>();
        meta.put("artist", item.getArtist());
        return new CatalogItemSummaryDto(item.getId(), item.getName(), item.getImage(), item.getPrice(), null, null,
                meta);
    }

    private CatalogItemSummaryDto mapCrateToSummary(Crate item) {
        Map<String, Object> meta = new java.util.HashMap<>();
        meta.put("type", item.getType());
        return new CatalogItemSummaryDto(item.getId(), item.getName(), item.getImage(), null,
                item.getRarity() != null ? item.getRarity().getColor() : null,
                item.getRarity() != null ? item.getRarity().getName() : null, meta);
    }

    private CatalogItemSummaryDto mapAgentToSummary(Agent item) {
        Map<String, Object> meta = new java.util.HashMap<>();
        meta.put("role", item.getRole());
        if (item.getTeam() != null)
            meta.put("team", item.getTeam().getName());
        return new CatalogItemSummaryDto(item.getId(), item.getName(), item.getImage(), item.getPrice(),
                item.getRarity() != null ? item.getRarity().getColor() : null,
                item.getRarity() != null ? item.getRarity().getName() : null, meta);
    }

    private CatalogItemSummaryDto mapStickerToSummary(Sticker item) {
        Map<String, Object> meta = new java.util.HashMap<>();
        meta.put("tournament", item.getTournament());
        meta.put("event", item.getCollection());
        return new CatalogItemSummaryDto(item.getId(), item.getName(), item.getImage(), item.getPrice(),
                item.getRarity() != null ? item.getRarity().getColor() : null,
                item.getRarity() != null ? item.getRarity().getName() : null, meta);
    }
}
