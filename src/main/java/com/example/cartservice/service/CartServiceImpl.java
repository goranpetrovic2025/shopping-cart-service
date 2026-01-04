package com.example.cartservice.service;

import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.cartservice.api.dto.AddItemRequest;
import com.example.cartservice.api.dto.CartDto;
import com.example.cartservice.api.dto.CheckoutResponse;
import com.example.cartservice.api.dto.OneTimePriceDto;
import com.example.cartservice.api.dto.PriceDto;
import com.example.cartservice.api.dto.RecurringPriceDto;
import com.example.cartservice.exception.CartNotFoundException;
import com.example.cartservice.exception.EmptyCartException;
import com.example.cartservice.exception.InvalidCartStatusException;
import com.example.cartservice.exception.InvalidPriceException;
import com.example.cartservice.exception.ItemNotFoundException;
import com.example.cartservice.persistence.model.Cart;
import com.example.cartservice.persistence.model.CartItem;
import com.example.cartservice.persistence.model.CartStatus;
import com.example.cartservice.persistence.model.OneTimePrice;
import com.example.cartservice.persistence.model.Price;
import com.example.cartservice.persistence.model.RecurringPrice;
import com.example.cartservice.persistence.repository.CartRepository;
import com.example.cartservice.service.mapper.CartMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

//Transactional Consistency: Uses @Transactional to ensure cart state changes (like checkout) are atomic.
//Defensive Coding: Throws clear exceptions (CartNotFoundException) instead of returning nulls.
//Encapsulated Logic: The service handles the complex business rules (like Price factory logic and Cart item management), keeping the Controller "dumb."
@Service
@RequiredArgsConstructor
@Slf4j
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartMapper cartMapper;

    @Override
    @Transactional(readOnly = true)
    public CartDto getCart(String customerId) {
        Cart cart = getOrCreateCart(customerId);
        return cartMapper.toCartDto(cart);
    }

    @Override
    @Transactional
    public CartDto addItem(String customerId, AddItemRequest request) {
        log.info("Adding item to cart for customer: {}, offerId: {}", customerId, request.offerId());
        Cart cart = getOrCreateCart(customerId);
        validateCartStatus(cart);

        // 1. Convert DTO price to Domain price
        Price price = createPriceFromDto(request.price());

        // 2. Create Item
        CartItem item = CartItem.builder()
                .offerId(request.offerId())
                .action(request.action())
                .price(price)
                .build();

        // 3. Add to Cart (uses the helper method in domain to set relationships)
        cart.addItem(item);

        // 4. Save & Return
        Cart savedCart = cartRepository.save(cart);
        log.debug("Item added successfully to cart: {}", cart.getId());
        return cartMapper.toCartDto(savedCart);
    }

    @Override
    @Transactional
    public CartDto removeItem(String customerId, UUID itemId) {
        Cart cart = cartRepository.findByCustomerIdAndStatus(customerId, CartStatus.OPEN)
                .orElseThrow(() -> new CartNotFoundException("No active cart found for customer: " + customerId));

        // Find the item within the cart
        Optional<CartItem> itemToRemove = cart.getItems().stream()
                .filter(item -> item.getId().equals(itemId))
                .findFirst();

        if (itemToRemove.isPresent()) {
            cart.removeItem(itemToRemove.get());
            cartRepository.save(cart);
        } else {
            throw new ItemNotFoundException(itemId);
        }

        return cartMapper.toCartDto(cart);
    }

    // clear items if "evict" means delete data,
    // but keeping them with EVICTED status is better for analytics.
    @Override
    @Transactional
    public void evictCart(String customerId) {
        cartRepository.findByCustomerIdAndStatus(customerId, CartStatus.OPEN)
                .ifPresent(cart -> {
                    cart.setStatus(CartStatus.EVICTED);
                    cartRepository.save(cart);
                });
    }

    @Override
    @Transactional
    public CheckoutResponse checkout(String customerId) {
        Cart cart = cartRepository.findByCustomerIdAndStatus(customerId, CartStatus.OPEN)
                .orElseThrow(() -> new CartNotFoundException("Active cart not found for customer: " + customerId));

        if (cart.getItems().isEmpty()) {
            throw new EmptyCartException("Cannot checkout an empty cart");
        }

        // 1. Transition State
        cart.setStatus(CartStatus.CHECKED_OUT);
        cartRepository.save(cart);

        // 2. (Real World) Here you would publish an event like "OrderPlacedEvent"
        // or call an Order Service.

        return new CheckoutResponse(
                cart.getId(),
                "SUCCESS",
                "Cart checked out successfully. " + cart.getItems().size() + " items purchased.");
    }

    private Cart getOrCreateCart(String customerId) {
        return cartRepository.findByCustomerIdAndStatus(customerId, CartStatus.OPEN)
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setCustomerId(customerId);
                    return cartRepository.save(newCart);
                });
    }

    private void validateCartStatus(Cart cart) {
        if (cart.getStatus() != CartStatus.OPEN) {
            throw new InvalidCartStatusException(cart.getStatus(), "modify cart");
        }
    }

    private Price createPriceFromDto(PriceDto priceDto) {
        if (priceDto instanceof RecurringPriceDto recurringPriceDto) {
            return new RecurringPrice(recurringPriceDto.amount(), recurringPriceDto.recurrencePeriod(),
                    recurringPriceDto.recurrenceUnit());
        } else if (priceDto instanceof OneTimePriceDto oneTimePriceDto) {
            return new OneTimePrice(oneTimePriceDto.amount());
        }
        throw new InvalidPriceException("Unknown price type: " + priceDto.getClass().getName());
    }

}
