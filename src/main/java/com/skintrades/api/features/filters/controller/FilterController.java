package com.skintrades.api.features.filters.controller;

import com.skintrades.api.features.filters.dto.FilterOptionsDto;
import com.skintrades.api.features.filters.service.FilterService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/filters")
@RequiredArgsConstructor
@io.swagger.v3.oas.annotations.tags.Tag(name = "Filters", description = "Endpoints for retrieving filter options")
public class FilterController {

    private final FilterService filterService;

    @GetMapping
    @io.swagger.v3.oas.annotations.Operation(summary = "Get Filter Options", description = "Returns filter options for different item types to enable dynamic filtering in the frontend.")
    public ResponseEntity<FilterOptionsDto> getFilterOptions() {
        return ResponseEntity.ok(filterService.getFilterOptions());
    }
}