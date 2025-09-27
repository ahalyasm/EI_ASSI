package com.chatapp.utils;

/**
 * Custom exception for chat application errors
 * Provides structured error handling with error codes and context
 */
public class ChatApplicationException extends Exception {
    private static final long serialVersionUID = 1L;
    
    private final ErrorCode errorCode;
    private final String context;
    
    /**
     * Error codes for different types of chat application errors
     */
    public enum ErrorCode {
        // User-related errors
        USER_NOT_FOUND("USER_001", "User not found"),
        USER_ALREADY_EXISTS("USER_002", "User already exists"),
        INVALID_USERNAME("USER_003", "Invalid username format"),
        USER_NOT_LOGGED_IN("USER_004", "User is not logged in"),
        
        // Room-related errors
        ROOM_NOT_FOUND("ROOM_001", "Chat room not found"),
        ROOM_ALREADY_EXISTS("ROOM_002", "Chat room already exists"),
        INVALID_ROOM_ID("ROOM_003", "Invalid room ID format"),
        ROOM_ACCESS_DENIED("ROOM_004", "Access denied to chat room"),
        ROOM_FULL("ROOM_005", "Chat room is full"),
        
        // Message-related errors
        INVALID_MESSAGE("MSG_001", "Invalid message content"),
        MESSAGE_TOO_LONG("MSG_002", "Message exceeds maximum length"),
        MESSAGE_SEND_FAILED("MSG_003", "Failed to send message"),
        MESSAGE_HISTORY_ERROR("MSG_004", "Error accessing message history"),
        
        // System errors
        SYSTEM_ERROR("SYS_001", "Internal system error"),
        CONFIGURATION_ERROR("SYS_002", "System configuration error"),
        NETWORK_ERROR("SYS_003", "Network communication error"),
        STORAGE_ERROR("SYS_004", "Data storage error"),
        
        // Validation errors
        VALIDATION_ERROR("VAL_001", "Input validation failed"),
        AUTHENTICATION_ERROR("AUTH_001", "Authentication failed"),
        AUTHORIZATION_ERROR("AUTH_002", "Authorization failed"),
        
        // Protocol errors
        PROTOCOL_ERROR("PROT_001", "Communication protocol error"),
        PROTOCOL_NOT_AVAILABLE("PROT_002", "Communication protocol not available");
        
        private final String code;
        private final String description;
        
        ErrorCode(String code, String description) {
            this.code = code;
            this.description = description;
        }
        
        public String getCode() {
            return code;
        }
        
        public String getDescription() {
            return description;
        }
        
        @Override
        public String toString() {
            return String.format("%s: %s", code, description);
        }
    }
    
    /**
     * Constructor with error code and message
     * @param errorCode The error code
     * @param message The error message
     */
    public ChatApplicationException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
        this.context = null;
    }
    
    /**
     * Constructor with error code, message, and context
     * @param errorCode The error code
     * @param message The error message
     * @param context Additional context information
     */
    public ChatApplicationException(ErrorCode errorCode, String message, String context) {
        super(message);
        this.errorCode = errorCode;
        this.context = context;
    }
    
    /**
     * Constructor with error code, message, and cause
     * @param errorCode The error code
     * @param message The error message
     * @param cause The underlying cause
     */
    public ChatApplicationException(ErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.context = null;
    }
    
    /**
     * Constructor with error code, message, context, and cause
     * @param errorCode The error code
     * @param message The error message
     * @param context Additional context information
     * @param cause The underlying cause
     */
    public ChatApplicationException(ErrorCode errorCode, String message, String context, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.context = context;
    }
    
    /**
     * Get the error code
     * @return The error code
     */
    public ErrorCode getErrorCode() {
        return errorCode;
    }
    
    /**
     * Get the context information
     * @return The context string or null if not provided
     */
    public String getContext() {
        return context;
    }
    
    /**
     * Get a formatted error message including code and context
     * @return Formatted error message
     */
    public String getFormattedMessage() {
        StringBuilder sb = new StringBuilder();
        sb.append("[").append(errorCode.getCode()).append("] ");
        sb.append(getMessage());
        
        if (context != null && !context.trim().isEmpty()) {
            sb.append(" (Context: ").append(context).append(")");
        }
        
        return sb.toString();
    }
    
    /**
     * Check if this is a user-related error
     * @return true if user-related error, false otherwise
     */
    public boolean isUserError() {
        return errorCode.getCode().startsWith("USER_");
    }
    
    /**
     * Check if this is a room-related error
     * @return true if room-related error, false otherwise
     */
    public boolean isRoomError() {
        return errorCode.getCode().startsWith("ROOM_");
    }
    
    /**
     * Check if this is a message-related error
     * @return true if message-related error, false otherwise
     */
    public boolean isMessageError() {
        return errorCode.getCode().startsWith("MSG_");
    }
    
    /**
     * Check if this is a system error
     * @return true if system error, false otherwise
     */
    public boolean isSystemError() {
        return errorCode.getCode().startsWith("SYS_");
    }
    
    /**
     * Check if this error should be logged at ERROR level
     * @return true if should be logged as ERROR, false for WARN
     */
    public boolean shouldLogAsError() {
        return isSystemError() || errorCode == ErrorCode.MESSAGE_SEND_FAILED;
    }
    
    @Override
    public String toString() {
        return String.format("ChatApplicationException{errorCode=%s, message='%s', context='%s'}", 
                           errorCode, getMessage(), context);
    }
}