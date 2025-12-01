package com.skintrades.api.features.marketplace.controller;

import com.skintrades.api.domain.ApiResponse;
import com.skintrades.api.domain.User;
import com.skintrades.api.domain.repository.UserRepository;
import com.skintrades.api.features.marketplace.dto.CreateListingRequest;
import com.skintrades.api.features.marketplace.dto.ListingDto;
import com.skintrades.api.features.marketplace.service.MarketplaceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/marketplace")
@io.swagger.v3.oas.annotations.tags.Tag(name = "Marketplace", description = "Endpoints for buying and selling items")
public class MarketplaceController {

    @Autowired
    private MarketplaceService marketplaceService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/listings")
    @io.swagger.v3.oas.annotations.Operation(summary = "Create Listing", description = "Creates a new sell listing for an inventory item.")
    public ResponseEntity<ListingDto> createListing(@RequestBody CreateListingRequest request) {
        return ResponseEntity.ok(marketplaceService.createListing(request));
    }

    @GetMapping("/listings")
    @io.swagger.v3.oas.annotations.Operation(summary = "Browse Listings", description = "Returns a paginated list of active marketplace listings with optional filtering.")
    public ResponseEntity<Page<ListingDto>> getListings(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String weapon,
            @RequestParam(required = false) String rarity,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String team,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(marketplaceService.getActiveListings(search, weapon, rarity, type, team, pageable));
    }

    @GetMapping("/users/{userId}/listings")
    @io.swagger.v3.oas.annotations.Operation(summary = "Get User Listings", description = "Returns a paginated list of listings for a specific user.")
    public ResponseEntity<Page<ListingDto>> getUserListings(
            @PathVariable String userId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(marketplaceService.getUserListings(userId, status, pageable));
    }

    @GetMapping("/listings/{listingId}")
    @io.swagger.v3.oas.annotations.Operation(summary = "Get Listing Details", description = "Returns detailed information about a specific listing, including item details.")
    public ResponseEntity<ListingDto> getListingDetails(@PathVariable String listingId,
            jakarta.servlet.http.HttpServletRequest request) {
        ListingDto listing = marketplaceService.getListingById(listingId);

        // Track view of the catalog item if user is authenticated
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()
                && !authentication.getName().equals("anonymousUser")) {
            String username = authentication.getName();
            User currentUser = userRepository.findByUsername(username).orElse(null);
            if (currentUser != null) {
                String ipAddress = request.getRemoteAddr();
                // Get the catalog item type and ID from the listing
                String[] itemInfo = marketplaceService.getItemTypeAndIdFromListing(listingId);
                if (itemInfo[0] != null && itemInfo[1] != null) {
                    marketplaceService.trackView(itemInfo[0], itemInfo[1], currentUser.getId(), ipAddress);
                }
            }
        }

        return ResponseEntity.ok(listing);
    }

    @PostMapping("/listings/{listingId}/buy")
    @io.swagger.v3.oas.annotations.Operation(summary = "Buy Listing", description = "Purchases an active listing, transferring money and item ownership.")
    public ResponseEntity<ApiResponse> buyListing(@PathVariable String listingId, @RequestParam String buyerId) {
        marketplaceService.buyListing(listingId, buyerId);
        return ResponseEntity.ok(new ApiResponse("Listing purchased successfully"));
    }

    @PostMapping("/listings/{listingId}/cancel")
    @io.swagger.v3.oas.annotations.Operation(summary = "Cancel Listing", description = "Cancels an active listing and unlocks the item.")
    public ResponseEntity<ApiResponse> cancelListing(@PathVariable String listingId, @RequestParam String userId) {
        marketplaceService.cancelListing(listingId, userId);
        return ResponseEntity.ok(new ApiResponse("Listing cancelled successfully"));
    }

    @PostMapping("/views")
    @io.swagger.v3.oas.annotations.Operation(summary = "Track Item View", description = "Records that a user viewed an item in the marketplace.")
    public ResponseEntity<ApiResponse> trackView(
            @RequestBody com.skintrades.api.features.marketplace.dto.TrackViewRequest request,
            jakarta.servlet.http.HttpServletRequest httpRequest) {
        String ipAddress = httpRequest.getRemoteAddr();
        marketplaceService.trackView(request.getItemType(), request.getItemId(), request.getUserId(), ipAddress);
        return ResponseEntity.ok(new ApiResponse("View tracked successfully"));
    }

    @GetMapping("/most-viewed")
    @io.swagger.v3.oas.annotations.Operation(summary = "Get Most Viewed Items", description = "Returns the most viewed items in the marketplace.")
    public ResponseEntity<java.util.List<com.skintrades.api.features.marketplace.dto.MostViewedItemDto>> getMostViewed(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(marketplaceService.getMostViewed(limit));
    }

    @GetMapping("/price-history/{itemType}/{itemId}")
    @io.swagger.v3.oas.annotations.Operation(summary = "Get Price History", description = "Returns the sales price history for a specific item.")
    public ResponseEntity<java.util.List<com.skintrades.api.features.marketplace.dto.PriceHistoryDto>> getPriceHistory(
            @PathVariable String itemType,
            @PathVariable String itemId,
            @RequestParam(defaultValue = "30") int limit) {
        return ResponseEntity.ok(marketplaceService.getPriceHistory(itemType, itemId, limit));
    }

    @GetMapping("/suggested-price/{itemType}/{itemId}")
    @io.swagger.v3.oas.annotations.Operation(summary = "Get Suggested Price", description = "Returns a suggested selling price based on historical sales.")
    public ResponseEntity<java.math.BigDecimal> getSuggestedPrice(@PathVariable String itemType,
            @PathVariable String itemId) {
        return ResponseEntity.ok(marketplaceService.getSuggestedPrice(itemType, itemId));
    }
}
