package com.example.cartservice.api.controller;

import com.example.cartservice.api.dto.AddItemRequest;
import com.example.cartservice.api.dto.CartDto;
import com.example.cartservice.api.dto.CheckoutResponse;
import com.example.cartservice.service.CartServiceImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/carts")
@RequiredArgsConstructor
@Tag(name = "Shopping Cart", description = "Operations for managing customer carts")
public class CartController {

    private final CartServiceImpl cartService;

    @Operation(summary = "Get current cart content")
    @GetMapping("/{customerId}")
    public ResponseEntity<CartDto> getCart(@PathVariable String customerId) {
        CartDto cart = cartService.getCart(customerId);
        return ResponseEntity.ok(cart);
    }

    @Operation(summary = "Add an item to the cart")
    @PostMapping("/{customerId}/items")
    public ResponseEntity<CartDto> addItem(
            @PathVariable String customerId,
            @Valid @RequestBody AddItemRequest request) {
        CartDto updatedCart = cartService.addItem(customerId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(updatedCart);
    }

    @Operation(summary = "Remove an item from the cart")
    @DeleteMapping("/{customerId}/items/{itemId}")
    public ResponseEntity<CartDto> removeItem(
            @PathVariable String customerId,
            @PathVariable UUID itemId) {
        CartDto updatedCart = cartService.removeItem(customerId, itemId);
        return ResponseEntity.ok(updatedCart);
    }

    @Operation(summary = "Evict (clear) the cart")
    @PutMapping("/{customerId}/evict")
    public ResponseEntity<Void> evictCart(@PathVariable String customerId) {
        cartService.evictCart(customerId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Checkout the cart")
    @PostMapping("/{customerId}/checkout")
    public ResponseEntity<CheckoutResponse> checkout(@PathVariable String customerId) {
    	CheckoutResponse response = cartService.checkout(customerId);
    	return ResponseEntity.ok(response);
    }
}
