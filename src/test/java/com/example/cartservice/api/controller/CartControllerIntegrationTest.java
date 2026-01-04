package com.example.cartservice.api.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.example.cartservice.api.dto.CartDto;
import com.example.cartservice.api.dto.CartItemDto;
import com.example.cartservice.api.dto.CheckoutResponse;
import com.example.cartservice.api.dto.OneTimePriceDto;
import com.example.cartservice.exception.CartNotFoundException;
import com.example.cartservice.exception.EmptyCartException;
import com.example.cartservice.exception.InvalidCartStatusException;
import com.example.cartservice.exception.ItemNotFoundException;
import com.example.cartservice.persistence.model.ActionType;
import com.example.cartservice.persistence.model.CartStatus;
import com.example.cartservice.service.CartServiceImpl;
//import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(CartController.class)
@DisplayName("CartController Integration Tests")
class CartControllerIntegrationTest {

//	MockMvc is a Spring Test framework class that allows you to test Spring MVC controllers without starting a full HTTP server. 
//	It's the primary tool for integration testing controllers.
//	MockMvc simulates HTTP requests and validates responses by:
//
//	Mocking the servlet container (no Tomcat/Jetty needed)
//	Invoking your controllers directly
//	Processing the full Spring MVC stack (validation, exception handling, serialization)
//	Returning results you can assert against
	
    @Autowired
    private MockMvc mockMvc;

//    @Autowired
//    private ObjectMapper objectMapper;

    @MockBean
    private CartServiceImpl cartService;

    private String customerId;
    private UUID cartId;
    private CartDto cartDto;

    @BeforeEach
    void setUp() {
        customerId = "customer123";
        cartId = UUID.randomUUID();
        cartDto = new CartDto(cartId, customerId, CartStatus.OPEN, new ArrayList<>(), null);
    }

    // ==================== GET CART TESTS ====================

    @Nested
    @DisplayName("GET /api/v1/carts/{customerId}")
    class GetCartTests {

        @Test
        @DisplayName("Should return cart with 200 OK")
        void testGetCart_ReturnsCart_200OK() throws Exception {
            // Given
            when(cartService.getCart(customerId)).thenReturn(cartDto);

            // When & Then
            mockMvc.perform(get("/api/v1/carts/{customerId}", customerId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id", is(cartId.toString())))
                    .andExpect(jsonPath("$.customerId", is(customerId)))
                    .andExpect(jsonPath("$.status", is("OPEN")))
                    .andExpect(jsonPath("$.items", hasSize(0)));
        }

        @Test
        @DisplayName("Should create new cart when cart does not exist")
        void testGetCart_WithInvalidCustomerId_CreatesNewCart() throws Exception {
            // Given
            when(cartService.getCart("newCustomer")).thenReturn(cartDto);

            // When & Then
            mockMvc.perform(get("/api/v1/carts/{customerId}", "newCustomer"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id", notNullValue()));
        }
    }

    // ==================== ADD ITEM TESTS ====================

    @Nested
    @DisplayName("POST /api/v1/carts/{customerId}/items")
    class AddItemTests {

        @Test
        @DisplayName("Should add item and return 201 Created")
        void testAddItem_WithValidRequest_ReturnsCreatedCart_201Created() throws Exception {
            // Given
            String requestBody = """
                    {
                        "offerId": "offer123",
                        "action": "ADD",
                        "price": {
                            "type": "ONE_TIME",
                            "amount": 99.99
                        }
                    }
                    """;

            UUID itemId = UUID.randomUUID();
            OneTimePriceDto priceDto = new OneTimePriceDto(BigDecimal.valueOf(99.99));
            CartItemDto itemDto = new CartItemDto(itemId, "offer123", ActionType.ADD, priceDto);
            CartDto cartWithItem = new CartDto(cartId, customerId, CartStatus.OPEN, List.of(itemDto), null);

            when(cartService.addItem(eq(customerId), any())).thenReturn(cartWithItem);

            // When & Then
            mockMvc.perform(post("/api/v1/carts/{customerId}/items", customerId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.items", hasSize(1)))
                    .andExpect(jsonPath("$.items[0].offerId", is("offer123")));
        }

        @Test
        @DisplayName("Should return 400 when offerId is missing")
        void testAddItem_WithMissingOfferId_Returns400BadRequest() throws Exception {
            // Given
            String requestBody = """
                    {
                        "action": "ADD",
                        "price": {
                            "type": "ONE_TIME",
                            "amount": 99.99
                        }
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/api/v1/carts/{customerId}/items", customerId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Should return 400 when action is null")
        void testAddItem_WithNullAction_Returns400BadRequest() throws Exception {
            // Given
            String requestBody = """
                    {
                        "offerId": "offer123",
                        "price": {
                            "type": "ONE_TIME",
                            "amount": 99.99
                        }
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/api/v1/carts/{customerId}/items", customerId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Should return 400 when price is null")
        void testAddItem_WithNullPrice_Returns400BadRequest() throws Exception {
            // Given
            String requestBody = """
                    {
                        "offerId": "offer123",
                        "action": "ADD"
                    }
                    """;

            // When & Then
            mockMvc.perform(post("/api/v1/carts/{customerId}/items", customerId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Should return 400 when JSON is malformed")
        void testAddItem_WithMalformedJSON_Returns400BadRequest() throws Exception {
            // Given
            String malformedJson = "{ invalid json }";

            // When & Then
            mockMvc.perform(post("/api/v1/carts/{customerId}/items", customerId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(malformedJson))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Should return 409 when adding to evicted cart")
        void testAddItem_ToEvictedCart_Returns409Conflict() throws Exception {
            // Given
            String requestBody = """
                    {
                        "offerId": "offer123",
                        "action": "ADD",
                        "price": {
                            "type": "ONE_TIME",
                            "amount": 99.99
                        }
                    }
                    """;

            when(cartService.addItem(eq(customerId), any()))
                    .thenThrow(new InvalidCartStatusException(CartStatus.EVICTED, "modify cart"));

            // When & Then
            mockMvc.perform(post("/api/v1/carts/{customerId}/items", customerId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.error", is("Invalid Cart Status")));
        }
    }

    // ==================== REMOVE ITEM TESTS ====================

    @Nested
    @DisplayName("DELETE /api/v1/carts/{customerId}/items/{itemId}")
    class RemoveItemTests {

        @Test
        @DisplayName("Should remove item and return 200 OK")
        void testRemoveItem_WithValidItemId_ReturnsUpdatedCart_200OK() throws Exception {
            // Given
            UUID itemId = UUID.randomUUID();
            when(cartService.removeItem(customerId, itemId)).thenReturn(cartDto);

            // When & Then
            mockMvc.perform(delete("/api/v1/carts/{customerId}/items/{itemId}", customerId, itemId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id", is(cartId.toString())));
        }

        @Test
        @DisplayName("Should return 404 when item not found")
        void testRemoveItem_WithNonExistentItem_Returns404NotFound() throws Exception {
            // Given
            UUID itemId = UUID.randomUUID();
            when(cartService.removeItem(customerId, itemId))
                    .thenThrow(new ItemNotFoundException(itemId));

            // When & Then
            mockMvc.perform(delete("/api/v1/carts/{customerId}/items/{itemId}", customerId, itemId))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.error", is("Item Not Found")))
                    .andExpect(jsonPath("$.message", notNullValue()));
        }

        @Test
        @DisplayName("Should return 404 when cart not found")
        void testRemoveItem_WithNonExistentCart_Returns404NotFound() throws Exception {
            // Given
            UUID itemId = UUID.randomUUID();
            when(cartService.removeItem(customerId, itemId))
                    .thenThrow(new CartNotFoundException("No active cart found for customer: " + customerId));

            // When & Then
            mockMvc.perform(delete("/api/v1/carts/{customerId}/items/{itemId}", customerId, itemId))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.error", is("Cart Not Found")));
        }
    }

    // ==================== EVICT CART TESTS ====================

    @Nested
    @DisplayName("PUT /api/v1/carts/{customerId}/evict")
    class EvictCartTests {

        @Test
        @DisplayName("Should evict cart and return 204 No Content")
        void testEvictCart_ReturnsNoContent_204NoContent() throws Exception {
            // When & Then
            mockMvc.perform(put("/api/v1/carts/{customerId}/evict", customerId))
                    .andExpect(status().isNoContent());
        }
    }

    // ==================== CHECKOUT TESTS ====================

    @Nested
    @DisplayName("POST /api/v1/carts/{customerId}/checkout")
    class CheckoutTests {

        @Test
        @DisplayName("Should checkout cart and return 200 OK")
        void testCheckout_WithItemsInCart_ReturnsCheckoutResponse_200OK() throws Exception {
            // Given
            CheckoutResponse response = new CheckoutResponse(
                    cartId,
                    "SUCCESS",
                    "Cart checked out successfully. 2 items purchased.");

            when(cartService.checkout(customerId)).thenReturn(response);

            // When & Then
            mockMvc.perform(post("/api/v1/carts/{customerId}/checkout", customerId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.cartId", is(cartId.toString())))
                    .andExpect(jsonPath("$.status", is("SUCCESS")))
                    .andExpect(jsonPath("$.message", notNullValue()));
        }

        @Test
        @DisplayName("Should return 400 when cart is empty")
        void testCheckout_WithEmptyCart_Returns400BadRequest() throws Exception {
            // Given
            when(cartService.checkout(customerId))
                    .thenThrow(new EmptyCartException("Cannot checkout an empty cart"));

            // When & Then
            mockMvc.perform(post("/api/v1/carts/{customerId}/checkout", customerId))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message", is("Cannot checkout an empty cart")));
        }

        @Test
        @DisplayName("Should return 404 when cart not found")
        void testCheckout_WithNonExistentCart_Returns404NotFound() throws Exception {
            // Given
            when(cartService.checkout(customerId))
                    .thenThrow(new CartNotFoundException("Active cart not found for customer: " + customerId));

            // When & Then
            mockMvc.perform(post("/api/v1/carts/{customerId}/checkout", customerId))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.error", is("Cart Not Found")));
        }
    }
}
