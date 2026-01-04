package com.example.cartservice.exception;

import java.util.UUID;

public class ItemNotFoundException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public ItemNotFoundException(String message) {
        super(message);
    }

    public ItemNotFoundException(UUID itemId) {
        super("Item not found with ID: " + itemId);
    }

}
