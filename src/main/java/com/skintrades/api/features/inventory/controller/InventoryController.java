package com.skintrades.api.features.inventory.controller;

import com.skintrades.api.features.inventory.dto.AddToInventoryRequest;
import com.skintrades.api.features.inventory.dto.InventoryItemDto;
import com.skintrades.api.features.inventory.dto.UpdateInventoryItemRequest;
import com.skintrades.api.features.inventory.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventory")
@io.swagger.v3.oas.annotations.tags.Tag(name = "Inventory", description = "Endpoints for managing user inventory")
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    @PostMapping
    @io.swagger.v3.oas.annotations.Operation(summary = "Add Item", description = "Manually adds an item to the user's inventory (Simulation).")
    public ResponseEntity<InventoryItemDto> addToInventory(@RequestBody AddToInventoryRequest request) {
        return ResponseEntity.ok(inventoryService.addToInventory(request));
    }

    @PutMapping("/{itemId}")
    @io.swagger.v3.oas.annotations.Operation(summary = "Edit Item", description = "Updates properties of an inventory item (e.g., wear, stattrak).")
    public ResponseEntity<InventoryItemDto> updateItem(@PathVariable String itemId,
            @RequestBody UpdateInventoryItemRequest request) {
        return ResponseEntity.ok(inventoryService.updateItem(itemId, request));
    }

    @GetMapping("/{userId}")
    @io.swagger.v3.oas.annotations.Operation(summary = "Get User Inventory", description = "Returns a paginated list of items in a user's inventory with optional filtering.")
    public ResponseEntity<Page<InventoryItemDto>> getUserInventory(
            @PathVariable String userId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String weapon,
            @RequestParam(required = false) String rarity,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity
                .ok(inventoryService.getUserInventory(userId, search, weapon, rarity, type, status, pageable));
    }
}
