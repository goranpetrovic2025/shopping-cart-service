package com.example.cartservice.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

import com.example.cartservice.persistence.model.RecurrenceUnit;

public record RecurringPriceDto(
	    @NotNull @DecimalMin("0.00") 
	    BigDecimal amount,
	    @NotNull 
	    Integer recurrencePeriod,
	    @NotNull 
	    RecurrenceUnit recurrenceUnit
) implements PriceDto {}