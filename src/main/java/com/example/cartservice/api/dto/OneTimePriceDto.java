package com.example.cartservice.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record OneTimePriceDto(
	    @NotNull 
	    @DecimalMin("0.00") 
	    BigDecimal amount
) implements PriceDto {}
