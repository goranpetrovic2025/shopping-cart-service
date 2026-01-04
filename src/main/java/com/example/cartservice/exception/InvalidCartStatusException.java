package com.example.cartservice.exception;

import com.example.cartservice.persistence.model.CartStatus;

public class InvalidCartStatusException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public InvalidCartStatusException(String message) {
        super(message);
    }

    public InvalidCartStatusException(CartStatus currentStatus, String operation) {
        super(String.format("Cannot perform '%s' on cart with status: %s",
                operation, currentStatus));
    }

}
