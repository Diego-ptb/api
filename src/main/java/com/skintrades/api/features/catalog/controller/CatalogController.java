package com.skintrades.api.features.catalog.controller;

import com.skintrades.api.domain.Agent;
import com.skintrades.api.domain.Crate;
import com.skintrades.api.domain.Skin;
import com.skintrades.api.domain.Soundtrack;
import com.skintrades.api.domain.Sticker;
import com.skintrades.api.features.catalog.dto.CatalogCategoryDto;
import com.skintrades.api.features.catalog.dto.CatalogItemSummaryDto;
import com.skintrades.api.features.catalog.service.CatalogService;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/catalog")
@io.swagger.v3.oas.annotations.tags.Tag(name = "Catalog", description = "Public endpoints for browsing game items")
public class CatalogController {

    @Autowired
    private CatalogService catalogService;

    @GetMapping
    @io.swagger.v3.oas.annotations.Operation(summary = "Get Categories", description = "Returns a list of available item categories.")
    public ResponseEntity<List<CatalogCategoryDto>> getCategories() {
        return ResponseEntity.ok(catalogService.getCategories());
    }

    @GetMapping("/{category}")
    @io.swagger.v3.oas.annotations.Operation(summary = "Browse Category", description = "Returns a paginated list of items for a specific category. Supports filtering by various criteria.")
    public ResponseEntity<Page<CatalogItemSummaryDto>> getItemsByCategory(
            @PathVariable String category,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String weapon,
            @RequestParam(required = false) String rarity,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String effect,
            @RequestParam(required = false) String team,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity
                .ok(catalogService.getItemsByCategory(category, search, weapon, rarity, type, effect, team, pageable));
    }

    @GetMapping("/{category}/{id}")
    @io.swagger.v3.oas.annotations.Operation(summary = "Get Item Detail", description = "Returns detailed information about a specific item.")
    @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(oneOf = { Skin.class, Soundtrack.class,
            Crate.class, Agent.class, Sticker.class })))
    public ResponseEntity<Object> getItemDetail(
            @PathVariable String category,
            @PathVariable String id) {
        return ResponseEntity.ok(catalogService.getItemDetail(category, id));
    }
}
