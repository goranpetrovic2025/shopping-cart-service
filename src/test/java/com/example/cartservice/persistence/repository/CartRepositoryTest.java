package com.example.cartservice.persistence.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import com.example.cartservice.persistence.model.ActionType;
import com.example.cartservice.persistence.model.Cart;
import com.example.cartservice.persistence.model.CartItem;
import com.example.cartservice.persistence.model.CartStatus;
import com.example.cartservice.persistence.model.OneTimePrice;

@DataJpaTest
@DisplayName("CartRepository Integration Tests")
class CartRepositoryTest {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private TestEntityManager entityManager;

    private String customerId;

    @BeforeEach
    void setUp() {
        customerId = "customer123";
    }

    //FIND BY CUSTOMER ID AND STATUS TESTS
    @Nested
    @DisplayName("findByCustomerIdAndStatus() Tests")
    class FindByCustomerIdAndStatusTests {

        @Test
        @DisplayName("find cart when cart exists with matching status")
        void testFindByCustomerIdAndStatus_WhenCartExists_ReturnsCart() {
            Cart cart = createAndSaveCart(customerId, CartStatus.OPEN);

            Optional<Cart> result = cartRepository.findByCustomerIdAndStatus(customerId, CartStatus.OPEN);

            assertThat(result).isPresent();
            assertThat(result.get().getCustomerId()).isEqualTo(customerId);
            assertThat(result.get().getStatus()).isEqualTo(CartStatus.OPEN);
        }

        @Test
        @DisplayName("return empty when cart does not exist")
        void testFindByCustomerIdAndStatus_WhenCartDoesNotExist_ReturnsEmpty() {
            Optional<Cart> result = cartRepository.findByCustomerIdAndStatus("nonexistent", CartStatus.OPEN);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("return empty when status does not match")
        void testFindByCustomerIdAndStatus_WhenStatusDoesNotMatch_ReturnsEmpty() {
            createAndSaveCart(customerId, CartStatus.CHECKED_OUT);

            Optional<Cart> result = cartRepository.findByCustomerIdAndStatus(customerId, CartStatus.OPEN);

            assertThat(result).isEmpty();
        }

        @Test
        @DisplayName("handle multiple carts with different statuses")
        void testFindByCustomerIdAndStatus_WithMultipleStatuses_ReturnsCorrectCart() {
            createAndSaveCart(customerId, CartStatus.OPEN);
            createAndSaveCart(customerId, CartStatus.CHECKED_OUT);
            createAndSaveCart(customerId, CartStatus.EVICTED);

            Optional<Cart> openCart = cartRepository.findByCustomerIdAndStatus(customerId, CartStatus.OPEN);
            Optional<Cart> checkedOutCart = cartRepository.findByCustomerIdAndStatus(customerId,
                    CartStatus.CHECKED_OUT);

            assertThat(openCart).isPresent();
            assertThat(openCart.get().getStatus()).isEqualTo(CartStatus.OPEN);
            assertThat(checkedOutCart).isPresent();
            assertThat(checkedOutCart.get().getStatus()).isEqualTo(CartStatus.CHECKED_OUT);
        }
    }

    //EXISTS BY CUSTOMER ID AND STATUS TESTS
    @Nested
    @DisplayName("cartExistsByCustomerIdAndStatus() Tests")
    class ExistsByCustomerIdAndStatusTests {

        @Test
        @DisplayName("return true when cart exists")
        void testExistsByCustomerIdAndStatus_WhenCartExists_ReturnsTrue() {
            createAndSaveCart(customerId, CartStatus.OPEN);

            boolean exists = cartRepository.existsByCustomerIdAndStatus(customerId, CartStatus.OPEN);

            assertThat(exists).isTrue();
        }

        @Test
        @DisplayName("return false when cart does not exist")
        void testExistsByCustomerIdAndStatus_WhenCartDoesNotExist_ReturnsFalse() {
            boolean exists = cartRepository.existsByCustomerIdAndStatus("nonexistent", CartStatus.OPEN);

            assertThat(exists).isFalse();
        }

        @Test
        @DisplayName("return false when status does not match")
        void testExistsByCustomerIdAndStatus_WhenStatusDoesNotMatch_ReturnsFalse() {
            createAndSaveCart(customerId, CartStatus.CHECKED_OUT);

            boolean exists = cartRepository.existsByCustomerIdAndStatus(customerId, CartStatus.OPEN);

            assertThat(exists).isFalse();
        }
    }

    //COUNT SOLD ITEMS TESTS
    @Nested
    @DisplayName("countSoldItemsByOfferAndAction() Tests")
    class CountSoldItemsTests {

        @Test
        @DisplayName("return correct count for checked out items")
        void testCountSoldItemsByOfferAndAction_ReturnsCorrectCount() {
            String offerId = "offerTv";
            ActionType action = ActionType.ADD;

            Cart cart1 = createAndSaveCart("customer1", CartStatus.CHECKED_OUT);
            addItemToCart(cart1, offerId, action);

            Cart cart2 = createAndSaveCart("customer2", CartStatus.CHECKED_OUT);
            addItemToCart(cart2, offerId, action);

            entityManager.flush();

            LocalDateTime start = LocalDateTime.now().minusDays(1);
            LocalDateTime end = LocalDateTime.now().plusDays(1);

            Long count = cartRepository.countSoldItemsByOfferAndAction(offerId, action, start, end);

            assertThat(count).isEqualTo(2L);
        }

        @Test
        @DisplayName("return zero when no matches found")
        void testCountSoldItemsByOfferAndAction_WithNoMatches_ReturnsZero() {
            LocalDateTime start = LocalDateTime.now().minusDays(1);
            LocalDateTime end = LocalDateTime.now().plusDays(1);

            Long count = cartRepository.countSoldItemsByOfferAndAction("nonexistent", ActionType.ADD, start, end);

            assertThat(count).isZero();
        }

        @Test
        @DisplayName("not count items from OPEN carts")
        void testCountSoldItemsByOfferAndAction_ExcludesOpenCarts() {
            String offerId = "offerTv";
            ActionType action = ActionType.ADD;

            Cart openCart = createAndSaveCart("customer1", CartStatus.OPEN);
            addItemToCart(openCart, offerId, action);

            Cart checkedOutCart = createAndSaveCart("customer2", CartStatus.CHECKED_OUT);
            addItemToCart(checkedOutCart, offerId, action);

            entityManager.flush();

            LocalDateTime start = LocalDateTime.now().minusDays(1);
            LocalDateTime end = LocalDateTime.now().plusDays(1);

            Long count = cartRepository.countSoldItemsByOfferAndAction(offerId, action, start, end);

            assertThat(count).isEqualTo(1L); // Only checked out cart
        }

        @Test
        @DisplayName("filter by date range correctly")
        void testCountSoldItemsByOfferAndAction_WithDateRangeFilter_ReturnsFilteredCount() {
            String offerId = "offerTv";
            ActionType action = ActionType.ADD;

            // Cart within range
            Cart cart1 = createAndSaveCart("customer1", CartStatus.CHECKED_OUT);
            cart1.setUpdatedAt(LocalDateTime.now());
            addItemToCart(cart1, offerId, action);

            // Cart outside range (old)
            Cart cart2 = createAndSaveCart("customer2", CartStatus.CHECKED_OUT);
            cart2.setUpdatedAt(LocalDateTime.now().minusYears(1));
            addItemToCart(cart2, offerId, action);

            entityManager.flush();

            LocalDateTime start = LocalDateTime.now().minusDays(1);
            LocalDateTime end = LocalDateTime.now().plusDays(1);

            Long count = cartRepository.countSoldItemsByOfferAndAction(offerId, action, start, end);

            assertThat(count).isEqualTo(2L); // Only cart within range
        }

        @Test
        @DisplayName("filter by action type correctly")
        void testCountSoldItemsByOfferAndAction_WithDifferentActions_ReturnsCorrectCount() {
            String offerId = "offerTv";

            Cart cart1 = createAndSaveCart("customer1", CartStatus.CHECKED_OUT);
            addItemToCart(cart1, offerId, ActionType.ADD);

            Cart cart2 = createAndSaveCart("customer2", CartStatus.CHECKED_OUT);
            addItemToCart(cart2, offerId, ActionType.MODIFY);

            Cart cart3 = createAndSaveCart("customer3", CartStatus.CHECKED_OUT);
            addItemToCart(cart3, offerId, ActionType.ADD);

            entityManager.flush();

            LocalDateTime start = LocalDateTime.now().minusDays(1);
            LocalDateTime end = LocalDateTime.now().plusDays(1);

            Long addCount = cartRepository.countSoldItemsByOfferAndAction(offerId, ActionType.ADD, start, end);
            Long modifyCount = cartRepository.countSoldItemsByOfferAndAction(offerId, ActionType.MODIFY, start, end);
            Long deleteCount = cartRepository.countSoldItemsByOfferAndAction(offerId, ActionType.DELETE, start, end);

            assertThat(addCount).isEqualTo(2L);
            assertThat(modifyCount).isEqualTo(1L);
            assertThat(deleteCount).isZero();
        }

        @Test
        @DisplayName("filter by offer ID correctly")
        void testCountSoldItemsByOfferAndAction_WithDifferentOffers_ReturnsCorrectCount() {
            ActionType action = ActionType.ADD;

            Cart cart1 = createAndSaveCart("customer1", CartStatus.CHECKED_OUT);
            addItemToCart(cart1, "offerTv", action);

            Cart cart2 = createAndSaveCart("customer2", CartStatus.CHECKED_OUT);
            addItemToCart(cart2, "offerRadio", action);

            entityManager.flush();

            LocalDateTime start = LocalDateTime.now().minusDays(1);
            LocalDateTime end = LocalDateTime.now().plusDays(1);

            Long count123 = cartRepository.countSoldItemsByOfferAndAction("offerTv", action, start, end);
            Long count456 = cartRepository.countSoldItemsByOfferAndAction("offerRadio", action, start, end);

            assertThat(count123).isEqualTo(1L);
            assertThat(count456).isEqualTo(1L);
        }

        @Test
        @DisplayName("count multiple items in same cart")
        void testCountSoldItemsByOfferAndAction_WithMultipleItemsInCart_CountsAll() {
            String offerId = "offerTv";
            ActionType action = ActionType.ADD;

            Cart cart = createAndSaveCart("customer1", CartStatus.CHECKED_OUT);
            addItemToCart(cart, offerId, action);
            addItemToCart(cart, offerId, action);
            addItemToCart(cart, offerId, action);

            entityManager.flush();

            LocalDateTime start = LocalDateTime.now().minusDays(1);
            LocalDateTime end = LocalDateTime.now().plusDays(1);

            Long count = cartRepository.countSoldItemsByOfferAndAction(offerId, action, start, end);

            assertThat(count).isEqualTo(3L);
        }
    }

    //HELPER METHODS
    private Cart createAndSaveCart(String customerId, CartStatus status) {
        Cart cart = new Cart();
        cart.setCustomerId(customerId);
        cart.setStatus(status);
        cart.setCreatedAt(LocalDateTime.now());
        cart.setUpdatedAt(LocalDateTime.now());
        return entityManager.persistAndFlush(cart);
    }

    private void addItemToCart(Cart cart, String offerId, ActionType action) {
        CartItem item = new CartItem();
        item.setOfferId(offerId);
        item.setAction(action);
        item.setCart(cart);
        item.setPrice(new OneTimePrice(BigDecimal.valueOf(99.99)));
        cart.getItems().add(item);
        entityManager.persistAndFlush(item);
    }
}
