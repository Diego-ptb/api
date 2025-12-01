package com.skintrades.api.features.trade.controller;

import com.skintrades.api.features.trade.dto.TradeRequestDto;
import com.skintrades.api.features.trade.service.TradeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import com.skintrades.api.domain.Trade;

@RestController
@RequestMapping("/api/trades")
@io.swagger.v3.oas.annotations.tags.Tag(name = "Trades", description = "Endpoints for P2P trading operations")
public class TradeController {

    @Autowired
    private TradeService tradeService;

    @PostMapping
    @io.swagger.v3.oas.annotations.Operation(summary = "Create Trade", description = "Initiates a new trade request between two users.")
    public ResponseEntity<Trade> createTrade(@RequestBody TradeRequestDto request) {
        return ResponseEntity.ok(tradeService.createTrade(request));
    }

    @GetMapping("/users/{userId}")
    @io.swagger.v3.oas.annotations.Operation(summary = "Get User Trades", description = "Returns a paginated list of trades for a specific user.")
    public ResponseEntity<Page<Trade>> getUserTrades(
            @PathVariable String userId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(tradeService.getUserTrades(userId, status, pageable));
    }

    @PostMapping("/{tradeId}/accept")
    @io.swagger.v3.oas.annotations.Operation(summary = "Accept Trade", description = "Accepts a pending trade, transferring items between users.")
    public ResponseEntity<Trade> acceptTrade(@PathVariable String tradeId, @RequestParam String userId) {
        return ResponseEntity.ok(tradeService.acceptTrade(tradeId, userId));
    }

    @PostMapping("/{tradeId}/decline")
    @io.swagger.v3.oas.annotations.Operation(summary = "Decline Trade", description = "Declines or cancels a pending trade.")
    public ResponseEntity<Trade> declineTrade(@PathVariable String tradeId, @RequestParam String userId) {
        return ResponseEntity.ok(tradeService.declineTrade(tradeId, userId));
    }
}
