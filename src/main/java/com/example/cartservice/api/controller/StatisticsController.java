package com.example.cartservice.api.controller;

import java.time.LocalDate;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.cartservice.persistence.model.ActionType;
import com.example.cartservice.service.StatisticsService;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/statistics")
@RequiredArgsConstructor
@Tag(name = "Statistics", description = "Statistics on how many offers of a particular id and action were sold in a particular period")
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/offers")
    public ResponseEntity<Long> getOfferStatistics(
            @RequestParam String offerId,
            @RequestParam ActionType action,
            @Parameter(description = "Start date (YYYY-MM-DD)", example = "2025-01-01")
            @RequestParam LocalDate from,
            @Parameter(description = "End date (YYYY-MM-DD)", example = "2026-01-01")
            @RequestParam LocalDate to) {
            
    	// Provide statistics on how many offers of a particular id and action were sold in a particular period
        Long count = statisticsService.getOfferSalesStatistics(offerId, action, from, to);
        return ResponseEntity.ok(count);
    }
}
