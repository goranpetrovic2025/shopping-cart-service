package com.example.cartservice.api.dto;

import com.example.cartservice.persistence.model.ActionType;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AddItemRequest(
	@NotBlank(message = "Offer ID is mandatory") 
	String offerId,
	@NotNull(message = "Action is mandatory") 
	ActionType action,
	@NotNull(message = "Price is mandatory") 
	@Valid 
	PriceDto price
) {}
