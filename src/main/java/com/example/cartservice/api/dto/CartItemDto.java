package com.example.cartservice.api.dto;

import java.util.UUID;

import com.example.cartservice.persistence.model.ActionType;

public record CartItemDto(
	    UUID id,
	    String offerId,
	    ActionType action,
	    PriceDto price
) {}
