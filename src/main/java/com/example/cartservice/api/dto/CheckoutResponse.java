package com.example.cartservice.api.dto;

import java.util.UUID;

public record CheckoutResponse(
	    UUID cartId,
	    String status,
	    String message
) {}
