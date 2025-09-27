package com.chatapp.utils;

import java.util.regex.Pattern;

/**
 * Input validation utility class
 * Provides comprehensive input validation for the chat application
 * Demonstrates robust error handling and security best practices
 */
public class InputValidator {
    
    // Validation patterns
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_-]{3,20}$");
    private static final Pattern ROOM_ID_PATTERN = Pattern.compile("^[a-zA-Z0-9_-]{1,30}$");
    private static final Pattern MESSAGE_PATTERN = Pattern.compile("^.{1,1000}$", Pattern.DOTALL);
    
    // Constants
    public static final int MIN_USERNAME_LENGTH = 3;
    public static final int MAX_USERNAME_LENGTH = 20;
    public static final int MIN_ROOM_ID_LENGTH = 1;
    public static final int MAX_ROOM_ID_LENGTH = 30;
    public static final int MIN_MESSAGE_LENGTH = 1;
    public static final int MAX_MESSAGE_LENGTH = 1000;
    
    /**
     * Validate username format and constraints
     * @param username The username to validate
     * @return ValidationResult containing validation outcome
     */
    public static ValidationResult validateUsername(String username) {
        if (username == null) {
            return ValidationResult.failure("Username cannot be null");
        }
        
        String trimmed = username.trim();
        
        if (trimmed.isEmpty()) {
            return ValidationResult.failure("Username cannot be empty");
        }
        
        if (trimmed.length() < MIN_USERNAME_LENGTH) {
            return ValidationResult.failure(
                String.format("Username must be at least %d characters long", MIN_USERNAME_LENGTH)
            );
        }
        
        if (trimmed.length() > MAX_USERNAME_LENGTH) {
            return ValidationResult.failure(
                String.format("Username cannot be longer than %d characters", MAX_USERNAME_LENGTH)
            );
        }
        
        if (!USERNAME_PATTERN.matcher(trimmed).matches()) {
            return ValidationResult.failure(
                "Username can only contain letters, numbers, underscores, and hyphens"
            );
        }
        
        // Check for reserved words
        if (isReservedUsername(trimmed)) {
            return ValidationResult.failure("Username is reserved and cannot be used");
        }
        
        return ValidationResult.success("Valid username");
    }
    
    /**
     * Validate room ID format and constraints
     * @param roomId The room ID to validate
     * @return ValidationResult containing validation outcome
     */
    public static ValidationResult validateRoomId(String roomId) {
        if (roomId == null) {
            return ValidationResult.failure("Room ID cannot be null");
        }
        
        String trimmed = roomId.trim();
        
        if (trimmed.isEmpty()) {
            return ValidationResult.failure("Room ID cannot be empty");
        }
        
        if (trimmed.length() < MIN_ROOM_ID_LENGTH) {
            return ValidationResult.failure(
                String.format("Room ID must be at least %d character long", MIN_ROOM_ID_LENGTH)
            );
        }
        
        if (trimmed.length() > MAX_ROOM_ID_LENGTH) {
            return ValidationResult.failure(
                String.format("Room ID cannot be longer than %d characters", MAX_ROOM_ID_LENGTH)
            );
        }
        
        if (!ROOM_ID_PATTERN.matcher(trimmed).matches()) {
            return ValidationResult.failure(
                "Room ID can only contain letters, numbers, underscores, and hyphens"
            );
        }
        
        // Check for reserved room IDs
        if (isReservedRoomId(trimmed)) {
            return ValidationResult.failure("Room ID is reserved and cannot be used");
        }
        
        return ValidationResult.success("Valid room ID");
    }
    
    /**
     * Validate message content
     * @param message The message content to validate
     * @return ValidationResult containing validation outcome
     */
    public static ValidationResult validateMessage(String message) {
        if (message == null) {
            return ValidationResult.failure("Message cannot be null");
        }
        
        String trimmed = message.trim();
        
        if (trimmed.isEmpty()) {
            return ValidationResult.failure("Message cannot be empty");
        }
        
        if (trimmed.length() < MIN_MESSAGE_LENGTH) {
            return ValidationResult.failure("Message cannot be empty");
        }
        
        if (trimmed.length() > MAX_MESSAGE_LENGTH) {
            return ValidationResult.failure(
                String.format("Message cannot be longer than %d characters", MAX_MESSAGE_LENGTH)
            );
        }
        
        if (!MESSAGE_PATTERN.matcher(trimmed).matches()) {
            return ValidationResult.failure("Message contains invalid characters");
        }
        
        // Check for potentially harmful content
        if (containsHarmfulContent(trimmed)) {
            return ValidationResult.failure("Message contains prohibited content");
        }
        
        return ValidationResult.success("Valid message");
    }
    
    /**
     * Validate command input
     * @param command The command to validate
     * @return ValidationResult containing validation outcome
     */
    public static ValidationResult validateCommand(String command) {
        if (command == null) {
            return ValidationResult.failure("Command cannot be null");
        }
        
        String trimmed = command.trim();
        
        if (trimmed.isEmpty()) {
            return ValidationResult.failure("Command cannot be empty");
        }
        
        if (trimmed.length() > 100) {
            return ValidationResult.failure("Command is too long");
        }
        
        // Basic command structure validation
        if (!trimmed.matches("^[a-zA-Z0-9_/\\s-]+$")) {
            return ValidationResult.failure("Command contains invalid characters");
        }
        
        return ValidationResult.success("Valid command");
    }
    
    /**
     * Sanitize input string by removing potentially harmful characters
     * @param input The input string to sanitize
     * @return Sanitized string
     */
    public static String sanitizeInput(String input) {
        if (input == null) {
            return "";
        }
        
        String sanitized = input.trim();
        
        // Remove control characters except newline and tab
        sanitized = sanitized.replaceAll("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F\\x7F]", "");
        
        // Limit consecutive whitespace
        sanitized = sanitized.replaceAll("\\s{3,}", "  ");
        
        return sanitized;
    }
    
    /**
     * Check if username is reserved
     * @param username The username to check
     * @return true if reserved, false otherwise
     */
    private static boolean isReservedUsername(String username) {
        String[] reserved = {
            "admin", "system", "bot", "server", "null", "undefined",
            "root", "guest", "anonymous", "user", "test", "demo"
        };
        
        String lower = username.toLowerCase();
        for (String reservedWord : reserved) {
            if (lower.equals(reservedWord)) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Check if room ID is reserved
     * @param roomId The room ID to check
     * @return true if reserved, false otherwise
     */
    private static boolean isReservedRoomId(String roomId) {
        String[] reserved = {
            "system", "admin", "global", "public", "private", "temp",
            "test", "demo", "null", "undefined"
        };
        
        String lower = roomId.toLowerCase();
        for (String reservedWord : reserved) {
            if (lower.equals(reservedWord)) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Check if message contains harmful content
     * @param message The message to check
     * @return true if contains harmful content, false otherwise
     */
    private static boolean containsHarmfulContent(String message) {
        // Basic content filtering - in a real application, this would be more sophisticated
        String lower = message.toLowerCase();
        
        // Check for script injection patterns
        if (lower.contains("<script") || lower.contains("javascript:") || 
            lower.contains("onload=") || lower.contains("onerror=")) {
            return true;
        }
        
        // Check for SQL injection patterns
        if (lower.contains("drop table") || lower.contains("delete from") ||
            lower.contains("insert into") || lower.contains("update set")) {
            return true;
        }
        
        return false;
    }
    
    /**
     * Validation result class
     */
    public static class ValidationResult {
        private final boolean valid;
        private final String message;
        private final String errorCode;
        
        private ValidationResult(boolean valid, String message, String errorCode) {
            this.valid = valid;
            this.message = message;
            this.errorCode = errorCode;
        }
        
        public static ValidationResult success(String message) {
            return new ValidationResult(true, message, null);
        }
        
        public static ValidationResult failure(String message) {
            return new ValidationResult(false, message, "VALIDATION_ERROR");
        }
        
        public static ValidationResult failure(String message, String errorCode) {
            return new ValidationResult(false, message, errorCode);
        }
        
        public boolean isValid() {
            return valid;
        }
        
        public String getMessage() {
            return message;
        }
        
        public String getErrorCode() {
            return errorCode;
        }
        
        @Override
        public String toString() {
            return String.format("ValidationResult{valid=%s, message='%s', errorCode='%s'}", 
                               valid, message, errorCode);
        }
    }
}