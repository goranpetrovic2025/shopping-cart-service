package com.example.cartservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestControllerAdvice
public class GlobalExceptionHandler {

        private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

        // Handle custom business exceptions
        @ExceptionHandler(CartNotFoundException.class)
        public ResponseEntity<ErrorResponse> handleCartNotFound(CartNotFoundException ex) {
                log.warn("Cart not found: {}", ex.getMessage());
                return ResponseEntity
                                .status(HttpStatus.NOT_FOUND)
                                .body(new ErrorResponse(
                                                HttpStatus.NOT_FOUND.value(),
                                                "Cart Not Found",
                                                ex.getMessage(),
                                                LocalDateTime.now()));
        }

        @ExceptionHandler(EmptyCartException.class)
        public ResponseEntity<ErrorResponse> handleEmptyCartException(EmptyCartException ex) {
        	log.warn("Cart cannot be checkedout if empty : {}", ex.getMessage());
        	return ResponseEntity
        			.status(HttpStatus.BAD_REQUEST)
        			.body(new ErrorResponse(
        					HttpStatus.BAD_REQUEST.value(),
        					"Cart is empty",
        					ex.getMessage(),
        					LocalDateTime.now()));
        }

        @ExceptionHandler(ItemNotFoundException.class)
        public ResponseEntity<ErrorResponse> handleItemNotFound(ItemNotFoundException ex) {
                log.warn("Item not found: {}", ex.getMessage());
                return ResponseEntity
                                .status(HttpStatus.NOT_FOUND)
                                .body(new ErrorResponse(
                                                HttpStatus.NOT_FOUND.value(),
                                                "Item Not Found",
                                                ex.getMessage(),
                                                LocalDateTime.now()));
        }

        @ExceptionHandler(InvalidCartStatusException.class)
        public ResponseEntity<ErrorResponse> handleInvalidCartStatus(InvalidCartStatusException ex) {
                log.warn("Invalid cart state: {}", ex.getMessage());
                return ResponseEntity
                                .status(HttpStatus.CONFLICT)
                                .body(new ErrorResponse(
                                                HttpStatus.CONFLICT.value(),
                                                "Invalid Cart Status",
                                                ex.getMessage(),
                                                LocalDateTime.now()));
        }

        // Handle validation errors
        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ValidationErrorResponse> handleValidationErrors(
                        MethodArgumentNotValidException ex) {
                log.warn("Validation failed: {}", ex.getMessage());

                Map<String, String> errors = new HashMap<>();
                ex.getBindingResult().getFieldErrors()
                                .forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));

                return ResponseEntity
                                .status(HttpStatus.BAD_REQUEST)
                                .body(new ValidationErrorResponse(
                                                HttpStatus.BAD_REQUEST.value(),
                                                "Validation Failed",
                                                errors,
                                                LocalDateTime.now()));
        }

        // Handle constraint violations (e.g., @NotNull, @Min)
        @ExceptionHandler(ConstraintViolationException.class)
        public ResponseEntity<ErrorResponse> handleConstraintViolation(
                        ConstraintViolationException ex) {
                log.warn("Constraint violation: {}", ex.getMessage());

                String message = ex.getConstraintViolations().stream()
                                .map(ConstraintViolation::getMessage)
                                .collect(Collectors.joining(", "));

                return ResponseEntity
                                .status(HttpStatus.BAD_REQUEST)
                                .body(new ErrorResponse(
                                                HttpStatus.BAD_REQUEST.value(),
                                                "Constraint Violation",
                                                message,
                                                LocalDateTime.now()));
        }

        // Handle illegal arguments
        @ExceptionHandler(IllegalArgumentException.class)
        public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
                log.warn("Illegal argument: {}", ex.getMessage());
                return ResponseEntity
                                .status(HttpStatus.BAD_REQUEST)
                                .body(new ErrorResponse(
                                                HttpStatus.BAD_REQUEST.value(),
                                                "Invalid Request",
                                                ex.getMessage(),
                                                LocalDateTime.now()));
        }

        // Handle illegal state
        @ExceptionHandler(IllegalStateException.class)
        public ResponseEntity<ErrorResponse> handleIllegalState(IllegalStateException ex) {
                log.warn("Illegal state: {}", ex.getMessage());
                return ResponseEntity
                                .status(HttpStatus.CONFLICT)
                                .body(new ErrorResponse(
                                                HttpStatus.CONFLICT.value(),
                                                "Operation Not Allowed",
                                                ex.getMessage(),
                                                LocalDateTime.now()));
        }

        // Handle HTTP method not supported (e.g., POST when only GET is allowed)
        @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
        public ResponseEntity<ErrorResponse> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
                log.warn("Method not supported: {}", ex.getMessage());
                return ResponseEntity
                                .status(HttpStatus.METHOD_NOT_ALLOWED)
                                .body(new ErrorResponse(
                                                HttpStatus.METHOD_NOT_ALLOWED.value(),
                                                "Method Not Allowed",
                                                ex.getMessage(),
                                                LocalDateTime.now()));
        }

        // Handle malformed JSON or invalid request body
        @ExceptionHandler(HttpMessageNotReadableException.class)
        public ResponseEntity<ErrorResponse> handleMessageNotReadable(HttpMessageNotReadableException ex) {
                log.warn("Malformed request: {}", ex.getMessage());
                return ResponseEntity
                                .status(HttpStatus.BAD_REQUEST)
                                .body(new ErrorResponse(
                                                HttpStatus.BAD_REQUEST.value(),
                                                "Malformed Request",
                                                ex.getMessage(),
                                                LocalDateTime.now()));
        }

        // Handle missing required request parameters
        @ExceptionHandler(MissingServletRequestParameterException.class)
        public ResponseEntity<ErrorResponse> handleMissingParameter(MissingServletRequestParameterException ex) {
                log.warn("Missing parameter: {}", ex.getMessage());
                return ResponseEntity
                                .status(HttpStatus.BAD_REQUEST)
                                .body(new ErrorResponse(
                                                HttpStatus.BAD_REQUEST.value(),
                                                "Missing Parameter",
                                                "Required parameter '" + ex.getParameterName() + "' is missing",
                                                LocalDateTime.now()));
        }

        // Handle generic runtime exceptions
        @ExceptionHandler(RuntimeException.class)
        public ResponseEntity<ErrorResponse> handleRuntimeException(RuntimeException ex) {
                log.error("Unexpected runtime exception", ex);
                return ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(new ErrorResponse(
                                                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                                                "Internal Server Error",
                                                "An unexpected error occurred. Please try again later.",
                                                LocalDateTime.now()));
        }

        // Catch-all for any other exceptions
        @ExceptionHandler(Exception.class)
        public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
                log.error("Unexpected exception", ex);
                return ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(new ErrorResponse(
                                                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                                                "Internal Server Error",
                                                "An unexpected error occurred. Please contact support.",
                                                LocalDateTime.now()));
        }

}
