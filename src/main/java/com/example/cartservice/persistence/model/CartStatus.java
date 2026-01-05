package com.example.cartservice.persistence.model;

/**
CartStatus is a state tracking mechanism that I introduced to help fulfill two specific requirements from your assignment: "Checkout" and "Evict a cart."
In a real-world system, you rarely "delete" rows physically when a user finishes shopping or cancels. Instead, you change their status. 
By marking a cart as CHECKED_OUT, you can write a simple query to count sold items.
This provides an audit trail and keeps the data available for the "statistics" requirement.
If you just delete items when a cart is done, you lose the history. 
 */
public enum CartStatus {

	OPEN,
	EVICTED,
	CHECKED_OUT
}
