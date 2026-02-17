package com.inventra.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Global Exception Handler
 * Converts all exceptions into clean JSON responses
 * NO MORE 500 errors for business logic issues!
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles ResponseStatusException (409 Conflict, 401 Unauthorized, etc.)
     * These are thrown intentionally by AuthService
     */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handleResponseStatusException(ResponseStatusException ex) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", ex.getStatusCode().value());
        body.put("error", ex.getReason() != null ? ex.getReason() : ex.getMessage());
        body.put("message", ex.getReason() != null ? ex.getReason() : ex.getMessage());
        return new ResponseEntity<>(body, ex.getStatusCode());
    }

    /**
     * Handles @Valid validation failures (400 Bad Request)
     * Example: password too short, email invalid format, etc.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(MethodArgumentNotValidException ex) {
        List<String> details = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(err -> err.getDefaultMessage())
                .collect(Collectors.toList());

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", 400);
        body.put("error", "Validation Failed");
        body.put("message", "Input validation failed");
        body.put("details", details);
        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }

    /**
     * Catches old-style RuntimeExceptions from AuthService
     * Maps them to proper HTTP status codes instead of 500
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeException(RuntimeException ex) {
        String message = ex.getMessage() != null ? ex.getMessage() : "An error occurred";

        // Map known messages to correct HTTP status codes
        HttpStatus status;
        if (message.contains("already taken") || message.contains("already registered") || message.contains("already exists")) {
            status = HttpStatus.CONFLICT; // 409
        } else if (message.contains("Invalid username or password") || message.contains("Invalid credentials")) {
            status = HttpStatus.UNAUTHORIZED; // 401
        } else if (message.contains("Invalid") && message.contains("token")) {
            status = HttpStatus.BAD_REQUEST; // 400
        } else if (message.contains("expired")) {
            status = HttpStatus.BAD_REQUEST; // 400
        } else if (message.contains("deactivated") || message.contains("disabled")) {
            status = HttpStatus.FORBIDDEN; // 403
        } else if (message.contains("not found") || message.contains("No user")) {
            status = HttpStatus.NOT_FOUND; // 404
        } else {
            status = HttpStatus.INTERNAL_SERVER_ERROR; // 500 only for truly unexpected errors
        }

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        return new ResponseEntity<>(body, status);
    }

    /**
     * Catch-all for any other unexpected exceptions
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", 500);
        body.put("error", "Internal Server Error");
        body.put("message", "Something went wrong. Please try again.");
        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}