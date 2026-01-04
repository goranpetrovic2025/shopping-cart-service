package com.example.cartservice.persistence.repository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.cartservice.persistence.model.ActionType;
import com.example.cartservice.persistence.model.Cart;
import com.example.cartservice.persistence.model.CartStatus;

@Repository
public interface CartRepository extends JpaRepository<Cart, UUID> {

	// -------------------------------------------------------------------------
    // 1. Core Business Logic Methods
    // -------------------------------------------------------------------------

    /**
     * Finds the single active (OPEN) cart for a specific customer.
     * Used heavily by getCart(), addItem(), removeItem(), checkout().
     *
     * @param customerId The unique ID of the customer
     * @param status     The status we are looking for (usually OPEN)
     * @return An Optional containing the cart if found
     */
    Optional<Cart> findByCustomerIdAndStatus(String customerId, CartStatus status);
    
    /**
     * Optional: Helper to check if a customer already has an active cart
     * without fetching the entire object (useful for validation).
     */
    boolean existsByCustomerIdAndStatus(String customerId, CartStatus status);
    
    // -------------------------------------------------------------------------
    // 2. Statistics & Reporting (The Assignment Requirement)
    // -------------------------------------------------------------------------

    /**
     * Fulfills the requirement: "Provide statistics on how many offers of a 
     * particular id and action were sold in a particular period"
     *
     * Logic:
     * - "Sold" means the Cart is in 'CHECKED_OUT' status.
     * - We join CartItem (i) with Cart (c).
     * - We filter by the specific offerId and ActionType.
     * - We filter by the checkout timestamp (c.updatedAt) within the given range.
     *
     * @param offerId Identifier of the offer (e.g., "PHILLIPS-TV-55")
     * @param action  The action performed (ADD, MODIFY, DELETE)
     * @param start   Start date-time of the period (inclusive)
     * @param end     End date-time of the period (inclusive)
     * @return Count of items matching the criteria
     */
    @Query("""
        SELECT COUNT(i) 
        FROM CartItem i 
        JOIN i.cart c 
        WHERE i.offerId = :offerId 
          AND i.action = :action 
          AND c.status = 'CHECKED_OUT' 
          AND c.updatedAt BETWEEN :start AND :end
    """)
    Long countSoldItemsByOfferAndAction(
        @Param("offerId") String offerId, 
        @Param("action") ActionType action, 
        @Param("start") LocalDateTime start, 
        @Param("end") LocalDateTime end
    );
}
