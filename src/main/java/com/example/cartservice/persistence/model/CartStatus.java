package com.example.cartservice.persistence.model;

/**
 * CartStatus is a state tracking mechanism that I introduced to help you fulfill two specific requirements from your assignment: "Checkout" and "Evict a cart."
In a real-world system, you rarely "delete" rows physically when a user finishes shopping or cancels. 
Instead, you change their status. 
This provides an audit trail and keeps the data available for the "statistics" requirement.
If you just delete items when a cart is done, you lose the history. By marking a cart as CHECKED_OUT, you can write a simple query to count sold items:

Without CartStatus, you wouldn't know which items in your database were actually "sold" versus just sitting in someone's open cart

 */
public enum CartStatus {

	OPEN,
	EVICTED,
	CHECKED_OUT
}
