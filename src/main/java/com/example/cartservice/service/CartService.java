package com.example.cartservice.service;

import java.util.UUID;

import com.example.cartservice.api.dto.AddItemRequest;
import com.example.cartservice.api.dto.CartDto;
import com.example.cartservice.api.dto.CheckoutResponse;

public interface CartService  {
    CartDto getCart(String customerId);
    CartDto addItem(String customerId, AddItemRequest request);
    CartDto removeItem(String customerId, UUID itemId);
    void evictCart(String customerId);
    CheckoutResponse checkout(String customerId);
}