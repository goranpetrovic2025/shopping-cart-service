package com.example.cartservice.api.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.example.cartservice.persistence.model.CartStatus;

public record CartDto(
	    UUID id,
	    String customerId,
	    CartStatus status,
	    List<CartItemDto> items,
	    LocalDateTime updatedAt
	) {}