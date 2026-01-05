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

	// Finds the single active (OPEN) cart for a specific customer
    Optional<Cart> findByCustomerIdAndStatus(String customerId, CartStatus status);
    
    // Helper to check if a customer already has an active cart
    boolean existsByCustomerIdAndStatus(String customerId, CartStatus status);

    // statistics on how many offers of a particular id and action were sold in a particular period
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
