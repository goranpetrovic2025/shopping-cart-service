package com.example.cartservice.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.cartservice.api.dto.AddItemRequest;
import com.example.cartservice.api.dto.CartDto;
import com.example.cartservice.api.dto.CheckoutResponse;
import com.example.cartservice.api.dto.OneTimePriceDto;
import com.example.cartservice.api.dto.RecurringPriceDto;
import com.example.cartservice.exception.CartNotFoundException;
import com.example.cartservice.exception.EmptyCartException;
import com.example.cartservice.exception.InvalidCartStatusException;
import com.example.cartservice.exception.ItemNotFoundException;
import com.example.cartservice.persistence.model.ActionType;
import com.example.cartservice.persistence.model.Cart;
import com.example.cartservice.persistence.model.CartItem;
import com.example.cartservice.persistence.model.CartStatus;
import com.example.cartservice.persistence.model.OneTimePrice;
import com.example.cartservice.persistence.model.RecurrenceUnit;
import com.example.cartservice.persistence.repository.CartRepository;
import com.example.cartservice.service.mapper.CartMapper;

@ExtendWith(MockitoExtension.class)
@DisplayName("CartServiceImpl Unit Tests")
class CartServiceImplTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CartMapper cartMapper;

    @InjectMocks
    private CartServiceImpl cartService;

    private String customerId;
    private Cart cart;
    private CartDto cartDto;

    @BeforeEach
    void setUp() {
        customerId = "customer1";
        cart = createOpenCart(customerId);
        cartDto = new CartDto(cart.getId(), customerId, CartStatus.OPEN, new ArrayList<>(), null);
    }

    //GET CART TESTS
    @Nested
    @DisplayName("getCart() Tests")
    class GetCartTests {

        @Test
        @DisplayName("return existing cart when cart exists")
        void testGetCart_WhenCartExists_ReturnsCart() {
            when(cartRepository.findByCustomerIdAndStatus(customerId, CartStatus.OPEN))
                    .thenReturn(Optional.of(cart));
            when(cartMapper.toCartDto(cart)).thenReturn(cartDto);

            CartDto result = cartService.getCart(customerId);

            assertThat(result).isNotNull();
            assertThat(result.customerId()).isEqualTo(customerId);
            verify(cartRepository).findByCustomerIdAndStatus(customerId, CartStatus.OPEN);
            verify(cartMapper).toCartDto(cart);
        }

        @Test
        @DisplayName("create new cart when cart does not exist")
        void testGetCart_WhenCartDoesNotExist_CreatesNewCart() {
            when(cartRepository.findByCustomerIdAndStatus(customerId, CartStatus.OPEN))
                    .thenReturn(Optional.empty());
            when(cartRepository.save(any(Cart.class))).thenReturn(cart);
            when(cartMapper.toCartDto(cart)).thenReturn(cartDto);

            CartDto result = cartService.getCart(customerId);

            assertThat(result).isNotNull();
            verify(cartRepository).save(any(Cart.class));
            verify(cartMapper).toCartDto(cart);
        }
    }

    //ADD ITEM TESTS
    @Nested
    @DisplayName("addItem() Tests")
    class AddItemTests {

        @Test
        @DisplayName("add item with one-time price successfully")
        void testAddItem_WithOneTimePrice_AddsItemSuccessfully() {
            OneTimePriceDto priceDto = new OneTimePriceDto(BigDecimal.valueOf(99.99));
            AddItemRequest request = new AddItemRequest("offerTv", ActionType.ADD, priceDto);

            when(cartRepository.findByCustomerIdAndStatus(customerId, CartStatus.OPEN))
                    .thenReturn(Optional.of(cart));
            when(cartRepository.save(any(Cart.class))).thenReturn(cart);
            when(cartMapper.toCartDto(cart)).thenReturn(cartDto);

            CartDto result = cartService.addItem(customerId, request);

            assertThat(result).isNotNull();
            assertThat(cart.getItems()).hasSize(1);
            verify(cartRepository).save(cart);
        }

        @Test
        @DisplayName("add item with recurring price successfully")
        void testAddItem_WithRecurringPrice_AddsItemSuccessfully() {
            RecurringPriceDto priceDto = new RecurringPriceDto(
                    BigDecimal.valueOf(29.99), 12, RecurrenceUnit.MONTHS);
            AddItemRequest request = new AddItemRequest("offerRadio", ActionType.ADD, priceDto);

            when(cartRepository.findByCustomerIdAndStatus(customerId, CartStatus.OPEN))
                    .thenReturn(Optional.of(cart));
            when(cartRepository.save(any(Cart.class))).thenReturn(cart);
            when(cartMapper.toCartDto(cart)).thenReturn(cartDto);

            CartDto result = cartService.addItem(customerId, request);

            assertThat(result).isNotNull();
            assertThat(cart.getItems()).hasSize(1);
            verify(cartRepository).save(cart);
        }

        @Test
        @DisplayName("throw exception when adding item to checked out cart")
        void testAddItem_WhenCartIsCheckedOut_ThrowsInvalidCartStatusException() {
            cart.setStatus(CartStatus.CHECKED_OUT);
            OneTimePriceDto priceDto = new OneTimePriceDto(BigDecimal.valueOf(99.99));
            AddItemRequest request = new AddItemRequest("offerTv", ActionType.ADD, priceDto);

            when(cartRepository.findByCustomerIdAndStatus(customerId, CartStatus.OPEN))
                    .thenReturn(Optional.of(cart));

            assertThatThrownBy(() -> cartService.addItem(customerId, request))
                    .isInstanceOf(InvalidCartStatusException.class)
                    .hasMessageContaining("modify cart");

            verify(cartRepository, never()).save(any(Cart.class));
        }

        @Test
        @DisplayName("throw exception when adding item to evicted cart")
        void testAddItem_WhenCartIsEvicted_ThrowsInvalidCartStatusException() {
            cart.setStatus(CartStatus.EVICTED);
            OneTimePriceDto priceDto = new OneTimePriceDto(BigDecimal.valueOf(99.99));
            AddItemRequest request = new AddItemRequest("offerTv", ActionType.ADD, priceDto);

            when(cartRepository.findByCustomerIdAndStatus(customerId, CartStatus.OPEN))
                    .thenReturn(Optional.of(cart));

            assertThatThrownBy(() -> cartService.addItem(customerId, request))
                    .isInstanceOf(InvalidCartStatusException.class);

            verify(cartRepository, never()).save(any(Cart.class));
        }

    }

    //REMOVE ITEM TESTS
    @Nested
    @DisplayName("removeItem() Tests")
    class RemoveItemTests {

        @Test
        @DisplayName("remove item when item exists")
        void testRemoveItem_WhenItemExists_RemovesItemSuccessfully() {
            UUID itemId = UUID.randomUUID();
            CartItem item = createCartItem(itemId, "offerTv");
            cart.addItem(item);

            when(cartRepository.findByCustomerIdAndStatus(customerId, CartStatus.OPEN))
                    .thenReturn(Optional.of(cart));
            when(cartRepository.save(cart)).thenReturn(cart);
            when(cartMapper.toCartDto(cart)).thenReturn(cartDto);

            CartDto result = cartService.removeItem(customerId, itemId);

            assertThat(result).isNotNull();
            assertThat(cart.getItems()).isEmpty();
            verify(cartRepository).save(cart);
        }

        @Test
        @DisplayName("throw exception when item not found")
        void testRemoveItem_WhenItemNotFound_ThrowsItemNotFoundException() {
            UUID itemId = UUID.randomUUID();

            when(cartRepository.findByCustomerIdAndStatus(customerId, CartStatus.OPEN))
                    .thenReturn(Optional.of(cart));

            assertThatThrownBy(() -> cartService.removeItem(customerId, itemId))
                    .isInstanceOf(ItemNotFoundException.class)
                    .hasMessageContaining(itemId.toString());

            verify(cartRepository, never()).save(any(Cart.class));
        }

        @Test
        @DisplayName("throw exception when cart not found")
        void testRemoveItem_WhenCartNotFound_ThrowsCartNotFoundException() {
            UUID itemId = UUID.randomUUID();

            when(cartRepository.findByCustomerIdAndStatus(customerId, CartStatus.OPEN))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> cartService.removeItem(customerId, itemId))
                    .isInstanceOf(CartNotFoundException.class)
                    .hasMessageContaining(customerId);
        }

        @Test
        @DisplayName("handle removing last item in cart")
        void testRemoveItem_LastItemInCart_CartBecomesEmpty() {
            UUID itemId = UUID.randomUUID();
            CartItem item = createCartItem(itemId, "offerTv");
            cart.addItem(item);

            when(cartRepository.findByCustomerIdAndStatus(customerId, CartStatus.OPEN))
                    .thenReturn(Optional.of(cart));
            when(cartRepository.save(cart)).thenReturn(cart);
            when(cartMapper.toCartDto(cart)).thenReturn(cartDto);

            cartService.removeItem(customerId, itemId);

            assertThat(cart.getItems()).isEmpty();
        }
    }

    //EVICT CART TESTS
    @Nested
    @DisplayName("evictCart() Tests")
    class EvictCartTests {

        @Test
        @DisplayName("evict cart when cart exists")
        void testEvictCart_WhenCartExists_SetsStatusToEvicted() {
            when(cartRepository.findByCustomerIdAndStatus(customerId, CartStatus.OPEN))
                    .thenReturn(Optional.of(cart));
            when(cartRepository.save(cart)).thenReturn(cart);

            cartService.evictCart(customerId);

            assertThat(cart.getStatus()).isEqualTo(CartStatus.EVICTED);
            verify(cartRepository).save(cart);
        }

        @Test
        @DisplayName("do nothing when cart not found")
        void testEvictCart_WhenCartNotFound_DoesNothing() {
            when(cartRepository.findByCustomerIdAndStatus(customerId, CartStatus.OPEN))
                    .thenReturn(Optional.empty());

            cartService.evictCart(customerId);

            verify(cartRepository, never()).save(any(Cart.class));
        }
    }

    //CHECKOUT TESTS
    @Nested
    @DisplayName("checkout() Tests")
    class CheckoutTests {

        @Test
        @DisplayName("checkout cart with items successfully")
        void testCheckout_WithItemsInCart_ChecksOutSuccessfully() {
            CartItem item = createCartItem(UUID.randomUUID(), "offerTv");
            cart.addItem(item);

            when(cartRepository.findByCustomerIdAndStatus(customerId, CartStatus.OPEN))
                    .thenReturn(Optional.of(cart));
            when(cartRepository.save(cart)).thenReturn(cart);

            CheckoutResponse response = cartService.checkout(customerId);

            assertThat(response).isNotNull();
            assertThat(response.status()).isEqualTo("SUCCESS");
            assertThat(response.message()).contains("1 items purchased");
            assertThat(cart.getStatus()).isEqualTo(CartStatus.CHECKED_OUT);
            verify(cartRepository).save(cart);
        }

        @Test
        @DisplayName("throw exception when cart is empty")
        void testCheckout_WithEmptyCart_ThrowsEmptyCartException() {
            when(cartRepository.findByCustomerIdAndStatus(customerId, CartStatus.OPEN))
                    .thenReturn(Optional.of(cart));

            assertThatThrownBy(() -> cartService.checkout(customerId))
                    .isInstanceOf(EmptyCartException.class)
                    .hasMessageContaining("empty cart");

            verify(cartRepository, never()).save(any(Cart.class));
        }

        @Test
        @DisplayName("throw exception when cart not found")
        void testCheckout_WhenCartNotFound_ThrowsCartNotFoundException() {
            when(cartRepository.findByCustomerIdAndStatus(customerId, CartStatus.OPEN))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> cartService.checkout(customerId))
                    .isInstanceOf(CartNotFoundException.class)
                    .hasMessageContaining(customerId);
        }
    }

    //HELPER METHODS
    private Cart createOpenCart(String customerId) {
        Cart cart = new Cart();
        cart.setId(UUID.randomUUID());
        cart.setCustomerId(customerId);
        cart.setStatus(CartStatus.OPEN);
        cart.setItems(new ArrayList<>());
        return cart;
    }

    private CartItem createCartItem(UUID itemId, String offerId) {
        CartItem item = new CartItem();
        item.setId(itemId);
        item.setOfferId(offerId);
        item.setAction(ActionType.ADD);
        item.setPrice(new OneTimePrice(BigDecimal.valueOf(99.99)));
        return item;
    }
}
