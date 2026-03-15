package com.reffersync.config;

import com.reffersync.dto.Dto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Validation errors (@Valid failures)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationErrors(
            MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String field = ((FieldError) error).getField();
            String message = error.getDefaultMessage();
            errors.put(field, message);
        });
        return ResponseEntity.badRequest().body(errors);
    }

    // Wrong credentials
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Dto.MessageResponse> handleBadCredentials(BadCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                Dto.MessageResponse.builder().success(false).message("Invalid email or password").build());
    }

    // Unauthorized role access
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Dto.MessageResponse> handleAccessDenied(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                Dto.MessageResponse.builder().success(false).message("Access denied: insufficient permissions").build());
    }

    // Resource not found / business logic errors
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Dto.MessageResponse> handleRuntime(RuntimeException ex) {
        return ResponseEntity.badRequest().body(
                Dto.MessageResponse.builder().success(false).message(ex.getMessage()).build());
    }

    // Catch-all
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Dto.MessageResponse> handleGeneral(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                Dto.MessageResponse.builder().success(false).message("Something went wrong. Please try again.").build());
    }
}
