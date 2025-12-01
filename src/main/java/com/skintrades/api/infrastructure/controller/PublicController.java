package com.skintrades.api.infrastructure.controller;

import com.skintrades.api.domain.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/")
@RequiredArgsConstructor
public class PublicController {

    private final UserRepository userRepository;
    private final ListingRepository listingRepository;
    private final SkinRepository skinRepository;
    private final CrateRepository crateRepository;
    private final AgentRepository agentRepository;
    private final StickerRepository stickerRepository;
    private final SoundtrackRepository soundtrackRepository;

    @GetMapping
    public ResponseEntity<Map<String, Object>> hello() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Hello World from SkinTrades API!");
        response.put("version", "1.0.0");
        response.put("status", "running");

        // Database stats
        Map<String, Long> stats = new HashMap<>();
        stats.put("users", userRepository.count());
        stats.put("listings", listingRepository.count());
        stats.put("skins", skinRepository.count());
        stats.put("crates", crateRepository.count());
        stats.put("agents", agentRepository.count());
        stats.put("stickers", stickerRepository.count());
        stats.put("soundtracks", soundtrackRepository.count());

        response.put("databaseStats", stats);

        return ResponseEntity.ok(response);
    }
}