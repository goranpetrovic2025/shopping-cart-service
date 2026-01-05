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

@WebMvcTest(CartController.class)
@DisplayName("CartController Integration Tests")
class CartControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CartServiceImpl cartService;

    private String customerId;
    private UUID cartId;
    private CartDto cartDto;

    @BeforeEach
    void setUp() {
        customerId = "customer1";
        cartId = UUID.randomUUID();
        cartDto = new CartDto(cartId, customerId, CartStatus.OPEN, new ArrayList<>(), null);
    }

    //GET CART TESTS
    @Nested
    @DisplayName("GET /api/v1/carts/{customerId}")
    class GetCartTests {

        @Test
        @DisplayName("return cart with 200 OK")
        void testGetCart_ReturnsCart_200OK() throws Exception {
            when(cartService.getCart(customerId)).thenReturn(cartDto);

            mockMvc.perform(get("/api/v1/carts/{customerId}", customerId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id", is(cartId.toString())))
                    .andExpect(jsonPath("$.customerId", is(customerId)))
                    .andExpect(jsonPath("$.status", is("OPEN")))
                    .andExpect(jsonPath("$.items", hasSize(0)));
        }

        @Test
        @DisplayName("create new cart when cart does not exist")
        void testGetCart_WithInvalidCustomerId_CreatesNewCart() throws Exception {
            when(cartService.getCart("newCustomer")).thenReturn(cartDto);

            mockMvc.perform(get("/api/v1/carts/{customerId}", "newCustomer"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id", notNullValue()));
        }
    }

    //ADD ITEM TESTS
    @Nested
    @DisplayName("POST /api/v1/carts/{customerId}/items")
    class AddItemTests {

        @Test
        @DisplayName("add item and return 201 Created")
        void testAddItem_WithValidRequest_ReturnsCreatedCart_201Created() throws Exception {
            String requestBody = """
                    {
                        "offerId": "offerTv",
                        "action": "ADD",
                        "price": {
                            "type": "ONE_TIME",
                            "amount": 99.99
                        }
                    }
                    """;

            UUID itemId = UUID.randomUUID();
            OneTimePriceDto priceDto = new OneTimePriceDto(BigDecimal.valueOf(99.99));
            CartItemDto itemDto = new CartItemDto(itemId, "offerTv", ActionType.ADD, priceDto);
            CartDto cartWithItem = new CartDto(cartId, customerId, CartStatus.OPEN, List.of(itemDto), null);

            when(cartService.addItem(eq(customerId), any())).thenReturn(cartWithItem);

            mockMvc.perform(post("/api/v1/carts/{customerId}/items", customerId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.items", hasSize(1)))
                    .andExpect(jsonPath("$.items[0].offerId", is("offerTv")));
        }

        @Test
        @DisplayName("return 400 when offerId is missing")
        void testAddItem_WithMissingOfferId_Returns400BadRequest() throws Exception {
            String requestBody = """
                    {
                        "action": "ADD",
                        "price": {
                            "type": "ONE_TIME",
                            "amount": 99.99
                        }
                    }
                    """;

            mockMvc.perform(post("/api/v1/carts/{customerId}/items", customerId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("return 400 when action is null")
        void testAddItem_WithNullAction_Returns400BadRequest() throws Exception {
            String requestBody = """
                    {
                        "offerId": "offerTv",
                        "price": {
                            "type": "ONE_TIME",
                            "amount": 99.99
                        }
                    }
                    """;

            mockMvc.perform(post("/api/v1/carts/{customerId}/items", customerId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("return 400 when price is null")
        void testAddItem_WithNullPrice_Returns400BadRequest() throws Exception {
            String requestBody = """
                    {
                        "offerId": "offerTv",
                        "action": "ADD"
                    }
                    """;

            mockMvc.perform(post("/api/v1/carts/{customerId}/items", customerId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("return 400 when JSON is malformed")
        void testAddItem_WithMalformedJSON_Returns400BadRequest() throws Exception {
            String malformedJson = "{ invalid json }";

            mockMvc.perform(post("/api/v1/carts/{customerId}/items", customerId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(malformedJson))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("return 409 when adding to evicted cart")
        void testAddItem_ToEvictedCart_Returns409Conflict() throws Exception {
            String requestBody = """
                    {
                        "offerId": "offerTv",
                        "action": "ADD",
                        "price": {
                            "type": "ONE_TIME",
                            "amount": 99.99
                        }
                    }
                    """;

            when(cartService.addItem(eq(customerId), any()))
                    .thenThrow(new InvalidCartStatusException(CartStatus.EVICTED, "modify cart"));

            mockMvc.perform(post("/api/v1/carts/{customerId}/items", customerId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.error", is("Invalid Cart Status")));
        }
    }

    //REMOVE ITEM TESTS
    @Nested
    @DisplayName("DELETE /api/v1/carts/{customerId}/items/{itemId}")
    class RemoveItemTests {

        @Test
        @DisplayName("remove item and return 200 OK")
        void testRemoveItem_WithValidItemId_ReturnsUpdatedCart_200OK() throws Exception {
            UUID itemId = UUID.randomUUID();
            when(cartService.removeItem(customerId, itemId)).thenReturn(cartDto);

            mockMvc.perform(delete("/api/v1/carts/{customerId}/items/{itemId}", customerId, itemId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id", is(cartId.toString())));
        }

        @Test
        @DisplayName("return 404 when item not found")
        void testRemoveItem_WithNonExistentItem_Returns404NotFound() throws Exception {
            UUID itemId = UUID.randomUUID();
            when(cartService.removeItem(customerId, itemId))
                    .thenThrow(new ItemNotFoundException(itemId));

            mockMvc.perform(delete("/api/v1/carts/{customerId}/items/{itemId}", customerId, itemId))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.error", is("Item Not Found")))
                    .andExpect(jsonPath("$.message", notNullValue()));
        }

        @Test
        @DisplayName("return 404 when cart not found")
        void testRemoveItem_WithNonExistentCart_Returns404NotFound() throws Exception {
            UUID itemId = UUID.randomUUID();
            when(cartService.removeItem(customerId, itemId))
                    .thenThrow(new CartNotFoundException("No active cart found for customer: " + customerId));

            mockMvc.perform(delete("/api/v1/carts/{customerId}/items/{itemId}", customerId, itemId))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.error", is("Cart Not Found")));
        }
    }

    //EVICT CART TESTS
    @Nested
    @DisplayName("PUT /api/v1/carts/{customerId}/evict")
    class EvictCartTests {

        @Test
        @DisplayName("evict cart and return 204 No Content")
        void testEvictCart_ReturnsNoContent_204NoContent() throws Exception {
            mockMvc.perform(put("/api/v1/carts/{customerId}/evict", customerId))
                    .andExpect(status().isNoContent());
        }
    }

    //CHECKOUT TESTS
    @Nested
    @DisplayName("POST /api/v1/carts/{customerId}/checkout")
    class CheckoutTests {

        @Test
        @DisplayName("checkout cart and return 200 OK")
        void testCheckout_WithItemsInCart_ReturnsCheckoutResponse_200OK() throws Exception {
            CheckoutResponse response = new CheckoutResponse(
                    cartId,
                    "SUCCESS",
                    "Cart checked out successfully. 2 items purchased.");

            when(cartService.checkout(customerId)).thenReturn(response);

            mockMvc.perform(post("/api/v1/carts/{customerId}/checkout", customerId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.cartId", is(cartId.toString())))
                    .andExpect(jsonPath("$.status", is("SUCCESS")))
                    .andExpect(jsonPath("$.message", notNullValue()));
        }

        @Test
        @DisplayName("return 400 when cart is empty")
        void testCheckout_WithEmptyCart_Returns400BadRequest() throws Exception {
            when(cartService.checkout(customerId))
                    .thenThrow(new EmptyCartException("Cannot checkout an empty cart"));

            mockMvc.perform(post("/api/v1/carts/{customerId}/checkout", customerId))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message", is("Cannot checkout an empty cart")));
        }

        @Test
        @DisplayName("return 404 when cart not found")
        void testCheckout_WithNonExistentCart_Returns404NotFound() throws Exception {
            when(cartService.checkout(customerId))
                    .thenThrow(new CartNotFoundException("Active cart not found for customer: " + customerId));

            mockMvc.perform(post("/api/v1/carts/{customerId}/checkout", customerId))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.error", is("Cart Not Found")));
        }
    }
}
