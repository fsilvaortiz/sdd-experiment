package com.taskmanagement.exception;

import com.taskmanagement.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

/**
 * Global exception handler for the Task Management API.
 * 
 * This class handles all exceptions thrown by the application and converts them
 * into appropriate HTTP responses with ErrorResponse bodies.
 * 
 * Validates Requirements:
 * - 5.1: Include descriptive error messages
 * - 5.2: Include appropriate HTTP status codes
 * - 5.3: Handle invalid JSON format
 * - 5.4: Return 500 for internal errors without exposing implementation details
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    /**
     * Handles TaskNotFoundException and returns 404 Not Found.
     * 
     * @param ex the TaskNotFoundException
     * @return ResponseEntity with ErrorResponse and 404 status
     */
    @ExceptionHandler(TaskNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleTaskNotFound(TaskNotFoundException ex) {
        ErrorResponse error = new ErrorResponse(
            HttpStatus.NOT_FOUND.value(),
            ex.getMessage(),
            LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }
    
    /**
     * Handles validation errors from @Valid annotations and returns 400 Bad Request.
     * 
     * @param ex the MethodArgumentNotValidException
     * @return ResponseEntity with ErrorResponse and 400 status
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(FieldError::getDefaultMessage)
            .collect(Collectors.joining(", "));
        
        ErrorResponse error = new ErrorResponse(
            HttpStatus.BAD_REQUEST.value(),
            message,
            LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
    
    /**
     * Handles JSON parsing errors and returns 400 Bad Request.
     * 
     * @param ex the HttpMessageNotReadableException
     * @return ResponseEntity with ErrorResponse and 400 status
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleJsonParseError(HttpMessageNotReadableException ex) {
        ErrorResponse error = new ErrorResponse(
            HttpStatus.BAD_REQUEST.value(),
            "Invalid JSON format",
            LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
    
    /**
     * Handles all other exceptions and returns 500 Internal Server Error.
     * 
     * This handler catches any unexpected exceptions and returns a generic error message
     * without exposing implementation details to the client.
     * 
     * @param ex the Exception
     * @return ResponseEntity with ErrorResponse and 500 status
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleInternalError(Exception ex) {
        // Log the actual exception for debugging
        // but don't expose details to client
        ErrorResponse error = new ErrorResponse(
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            "An internal error occurred",
            LocalDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
