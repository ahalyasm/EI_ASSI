package com.chatapp.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Centralized error handling utility
 * Provides consistent error handling, logging, and reporting throughout the application
 * Demonstrates best practices for exception management
 */
public class ErrorHandler {
    private static final Logger logger = LoggerFactory.getLogger(ErrorHandler.class);
    
    // Error statistics tracking
    private static final Map<ChatApplicationException.ErrorCode, Integer> errorCounts = 
        new ConcurrentHashMap<>();
    
    /**
     * Handle a ChatApplicationException with appropriate logging and user feedback
     * @param exception The exception to handle
     * @return User-friendly error message
     */
    public static String handleException(ChatApplicationException exception) {
        if (exception == null) {
            return "An unknown error occurred";
        }
        
        // Track error statistics
        trackError(exception.getErrorCode());
        
        // Log the exception at appropriate level
        if (exception.shouldLogAsError()) {
            logger.error("ChatApplication Error: {}", exception.getFormattedMessage(), exception);
        } else {
            logger.warn("ChatApplication Warning: {}", exception.getFormattedMessage());
        }
        
        // Return user-friendly message
        return generateUserFriendlyMessage(exception);
    }
    
    /**
     * Handle a generic exception by wrapping it in ChatApplicationException
     * @param exception The generic exception
     * @param context Additional context information
     * @return User-friendly error message
     */
    public static String handleGenericException(Exception exception, String context) {
        if (exception == null) {
            return "An unknown error occurred";
        }
        
        ChatApplicationException chatException = new ChatApplicationException(
            ChatApplicationException.ErrorCode.SYSTEM_ERROR,
            "An unexpected error occurred: " + exception.getMessage(),
            context,
            exception
        );
        
        return handleException(chatException);
    }
    
    /**
     * Handle input validation errors
     * @param validationResult The validation result
     * @param inputType The type of input being validated
     * @return User-friendly error message or null if validation passed
     */
    public static String handleValidationError(InputValidator.ValidationResult validationResult, String inputType) {
        if (validationResult.isValid()) {
            return null;
        }
        
        ChatApplicationException exception = new ChatApplicationException(
            ChatApplicationException.ErrorCode.VALIDATION_ERROR,
            validationResult.getMessage(),
            "Input type: " + inputType
        );
        
        return handleException(exception);
    }
    
    /**
     * Create a user error for common scenarios
     * @param username The username context
     * @param action The action being performed
     * @return ChatApplicationException for user-related errors
     */
    public static ChatApplicationException createUserError(String username, String action) {
        return new ChatApplicationException(
            ChatApplicationException.ErrorCode.USER_NOT_FOUND,
            String.format("User '%s' not found while performing: %s", username, action),
            "Username: " + username
        );
    }
    
    /**
     * Create a room error for common scenarios
     * @param roomId The room ID context
     * @param action The action being performed
     * @return ChatApplicationException for room-related errors
     */
    public static ChatApplicationException createRoomError(String roomId, String action) {
        return new ChatApplicationException(
            ChatApplicationException.ErrorCode.ROOM_NOT_FOUND,
            String.format("Room '%s' not found while performing: %s", roomId, action),
            "Room ID: " + roomId
        );
    }
    
    /**
     * Generate user-friendly error messages
     * @param exception The exception to convert
     * @return User-friendly message
     */
    private static String generateUserFriendlyMessage(ChatApplicationException exception) {
        switch (exception.getErrorCode()) {
            case USER_NOT_FOUND:
                return "User not found. Please check the username and try again.";
            case USER_ALREADY_EXISTS:
                return "Username is already taken. Please choose a different username.";
            case INVALID_USERNAME:
                return "Invalid username. Use only letters, numbers, underscores, and hyphens (3-20 characters).";
            case USER_NOT_LOGGED_IN:
                return "You must be logged in to perform this action.";
                
            case ROOM_NOT_FOUND:
                return "Chat room not found. Please check the room ID and try again.";
            case ROOM_ALREADY_EXISTS:
                return "A room with this ID already exists. Please choose a different room ID.";
            case INVALID_ROOM_ID:
                return "Invalid room ID. Use only letters, numbers, underscores, and hyphens (1-30 characters).";
            case ROOM_ACCESS_DENIED:
                return "Access denied to this chat room.";
            case ROOM_FULL:
                return "The chat room is full. Please try again later.";
                
            case INVALID_MESSAGE:
                return "Invalid message content. Please check your message and try again.";
            case MESSAGE_TOO_LONG:
                return "Message is too long. Please shorten your message and try again.";
            case MESSAGE_SEND_FAILED:
                return "Failed to send message. Please check your connection and try again.";
            case MESSAGE_HISTORY_ERROR:
                return "Unable to retrieve message history at this time.";
                
            case VALIDATION_ERROR:
                return exception.getMessage(); // Validation messages are already user-friendly
                
            case NETWORK_ERROR:
                return "Network connection error. Please check your connection and try again.";
            case STORAGE_ERROR:
                return "Data storage error. Please try again later.";
            case PROTOCOL_ERROR:
                return "Communication error. Please try again.";
            case PROTOCOL_NOT_AVAILABLE:
                return "Communication service is temporarily unavailable.";
                
            case SYSTEM_ERROR:
            case CONFIGURATION_ERROR:
            default:
                return "A system error occurred. Please try again later or contact support.";
        }
    }
    
    /**
     * Track error occurrences for statistics
     * @param errorCode The error code to track
     */
    private static void trackError(ChatApplicationException.ErrorCode errorCode) {
        errorCounts.merge(errorCode, 1, Integer::sum);
        
        // Log error statistics periodically
        int totalErrors = errorCounts.values().stream().mapToInt(Integer::intValue).sum();
        if (totalErrors % 50 == 0) { // Log every 50 errors
            logger.info("Error statistics - Total errors: {}", totalErrors);
            errorCounts.forEach((code, count) -> 
                logger.debug("  {}: {} occurrences", code.getCode(), count)
            );
        }
    }
    
    /**
     * Get error statistics
     * @return Map of error codes to occurrence counts
     */
    public static Map<String, Integer> getErrorStatistics() {
        Map<String, Integer> stats = new HashMap<>();
        errorCounts.forEach((errorCode, count) -> 
            stats.put(errorCode.getCode(), count)
        );
        return stats;
    }
    
    /**
     * Get the total number of errors handled
     * @return Total error count
     */
    public static int getTotalErrorCount() {
        return errorCounts.values().stream().mapToInt(Integer::intValue).sum();
    }
    
    /**
     * Get the most common error type
     * @return Most frequent error code or null if no errors
     */
    public static ChatApplicationException.ErrorCode getMostCommonError() {
        return errorCounts.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey)
            .orElse(null);
    }
    
    /**
     * Reset error statistics
     */
    public static void resetStatistics() {
        errorCounts.clear();
        logger.info("Error statistics reset");
    }
    
    /**
     * Safe execution wrapper that handles exceptions
     * @param operation The operation to execute safely
     * @param operationName Name of the operation for logging
     * @return true if operation succeeded, false if exception occurred
     */
    public static boolean safeExecute(Runnable operation, String operationName) {
        try {
            operation.run();
            return true;
        } catch (Exception e) {
            handleGenericException(e, operationName);
            return false;
        }
    }
    
    /**
     * Safe execution wrapper with return value
     * @param operation The operation to execute safely
     * @param defaultValue The default value to return on error
     * @param operationName Name of the operation for logging
     * @param <T> Return type
     * @return Operation result or default value on error
     */
    public static <T> T safeExecute(java.util.function.Supplier<T> operation, T defaultValue, String operationName) {
        try {
            return operation.get();
        } catch (Exception e) {
            handleGenericException(e, operationName);
            return defaultValue;
        }
    }
}