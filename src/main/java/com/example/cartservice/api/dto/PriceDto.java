package com.example.cartservice.api.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@JsonTypeInfo(
		use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({
		@JsonSubTypes.Type(value = RecurringPriceDto.class, name = "RECURRING"),
		@JsonSubTypes.Type(value = OneTimePriceDto.class, name = "ONE_TIME")
})
public sealed interface PriceDto permits RecurringPriceDto, OneTimePriceDto {
	@NotNull(message = "Amount is required")
	@DecimalMin(value = "0.00")
	BigDecimal amount();
}
