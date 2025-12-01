package com.skintrades.api.features.filters.service;

import com.skintrades.api.domain.repository.*;
import com.skintrades.api.features.filters.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FilterService {

    private final WeaponRepository weaponRepository;
    private final CrateRepository crateRepository;
    private final StickerRepository stickerRepository;
    private final AgentRepository agentRepository;
    private final SkinRepository skinRepository;

    public FilterOptionsDto getFilterOptions() {
        FilterOptionsDto dto = new FilterOptionsDto();

        // Skins
        SkinFilters skinFilters = new SkinFilters();
        skinFilters.setWeapons(weaponRepository.findAll().stream()
                .map(weapon -> new OptionDto(weapon.getId(), weapon.getName())).collect(Collectors.toList()));
        skinFilters.setRarities(skinRepository.findAll().stream()
                .map(skin -> skin.getRarity())
                .filter(java.util.Objects::nonNull)
                .distinct()
                .map(rarity -> new OptionDto(rarity.getId(), rarity.getName())).collect(Collectors.toList()));
        dto.setSkins(skinFilters);

        // Crates
        CrateFilters crateFilters = new CrateFilters();
        crateFilters.setTypes(crateRepository.findAll().stream()
                .map(crate -> crate.getType()).distinct().map(type -> new OptionDto(type, type))
                .collect(Collectors.toList()));
        crateFilters.setRarities(crateRepository.findAll().stream()
                .map(crate -> crate.getRarity())
                .filter(java.util.Objects::nonNull)
                .distinct()
                .map(rarity -> new OptionDto(rarity.getId(), rarity.getName())).collect(Collectors.toList()));
        dto.setCrates(crateFilters);

        // Soundtracks - null por ahora
        dto.setSoundtracks(null);

        // Stickers
        StickerFilters stickerFilters = new StickerFilters();
        stickerFilters.setRarities(stickerRepository.findAll().stream()
                .map(sticker -> sticker.getRarity())
                .filter(java.util.Objects::nonNull)
                .distinct()
                .map(rarity -> new OptionDto(rarity.getId(), rarity.getName())).collect(Collectors.toList()));
        stickerFilters.setTypes(stickerRepository.findAll().stream()
                .map(sticker -> sticker.getType()).distinct().map(type -> new OptionDto(type, type))
                .collect(Collectors.toList()));
        dto.setStickers(stickerFilters);

        // Agents
        AgentFilters agentFilters = new AgentFilters();
        agentFilters.setTeams(agentRepository.findAll().stream()
                .map(agent -> agent.getTeam()).distinct().map(team -> new OptionDto(team.getId(), team.getName()))
                .collect(Collectors.toList()));
        agentFilters.setRarities(agentRepository.findAll().stream()
                .map(agent -> agent.getRarity())
                .filter(java.util.Objects::nonNull)
                .distinct()
                .map(rarity -> new OptionDto(rarity.getId(), rarity.getName())).collect(Collectors.toList()));
        dto.setAgents(agentFilters);

        return dto;
    }
}