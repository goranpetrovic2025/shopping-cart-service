package com.example.cartservice.service.mapper;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.example.cartservice.api.dto.CartDto;
import com.example.cartservice.api.dto.CartItemDto;
import com.example.cartservice.api.dto.OneTimePriceDto;
import com.example.cartservice.api.dto.PriceDto;
import com.example.cartservice.api.dto.RecurringPriceDto;
import com.example.cartservice.persistence.model.Cart;
import com.example.cartservice.persistence.model.CartItem;
import com.example.cartservice.persistence.model.OneTimePrice;
import com.example.cartservice.persistence.model.Price;
import com.example.cartservice.persistence.model.RecurringPrice;

//Don't clutter your service with DTO conversion logic. 
// Use a dedicated mapper component. Ideally, use MapStruct, but here is a simple manual one for clarity.
@Component
public class CartMapper {

	public CartDto toCartDto(Cart cart) {
        if (cart == null) return null;
        
        List<CartItemDto> itemDtos = cart.getItems().stream()
                .map(this::toCartItemDto)
                .collect(Collectors.toList());

        return new CartDto(
                cart.getId(),
                cart.getCustomerId(),
                cart.getStatus(),
                itemDtos,
                cart.getUpdatedAt()
        );
    }

    private CartItemDto toCartItemDto(CartItem item) {
        return new CartItemDto(
                item.getId(),
                item.getOfferId(),
                item.getAction(),
                toPriceDto(item.getPrice())
        );
    }

    private PriceDto toPriceDto(Price price) {
        if (price instanceof RecurringPrice r) {
            return new RecurringPriceDto(r.getAmount(), r.getRecurrencePeriod(), r.getRecurrenceUnit());
        } else if (price instanceof OneTimePrice o) {
            return new OneTimePriceDto(o.getAmount());
        }
        return null; 
    }
}
