package com.chatapp.models;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Message model representing a chat message
 * Demonstrates encapsulation and immutability principles
 */
public class Message {
    private final String senderUsername;
    private final String content;
    private final LocalDateTime timestamp;
    private final String messageId;
    private final MessageType type;
    
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static int messageCounter = 0;
    
    /**
     * Enum representing message types
     */
    public enum MessageType {
        PUBLIC, PRIVATE, SYSTEM, JOIN, LEAVE
    }
    
    /**
     * Constructor for regular chat messages
     * @param senderUsername The username of the sender
     * @param content The message content
     * @param timestamp The message timestamp
     */
    public Message(String senderUsername, String content, LocalDateTime timestamp) {
        this(senderUsername, content, timestamp, MessageType.PUBLIC);
    }
    
    /**
     * Constructor with message type specification
     * @param senderUsername The username of the sender
     * @param content The message content
     * @param timestamp The message timestamp
     * @param type The message type
     */
    public Message(String senderUsername, String content, LocalDateTime timestamp, MessageType type) {
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Message content cannot be null or empty");
        }
        if (timestamp == null) {
            throw new IllegalArgumentException("Message timestamp cannot be null");
        }
        
        this.senderUsername = senderUsername;
        this.content = content.trim();
        this.timestamp = timestamp;
        this.type = type != null ? type : MessageType.PUBLIC;
        this.messageId = generateMessageId();
    }
    
    /**
     * Static factory method to create system messages
     * @param content The system message content
     * @return A new system message
     */
    public static Message systemMessage(String content) {
        return new Message("SYSTEM", content, LocalDateTime.now(), MessageType.SYSTEM);
    }
    
    /**
     * Static factory method to create join messages
     * @param username The username of the user who joined
     * @return A new join message
     */
    public static Message joinMessage(String username) {
        return new Message("SYSTEM", username + " joined the room", LocalDateTime.now(), MessageType.JOIN);
    }
    
    /**
     * Static factory method to create leave messages
     * @param username The username of the user who left
     * @return A new leave message
     */
    public static Message leaveMessage(String username) {
        return new Message("SYSTEM", username + " left the room", LocalDateTime.now(), MessageType.LEAVE);
    }
    
    /**
     * Generate a unique message ID
     * @return A unique message ID
     */
    private synchronized String generateMessageId() {
        return "MSG-" + System.currentTimeMillis() + "-" + (++messageCounter);
    }
    
    /**
     * Get the sender username
     * @return The sender username
     */
    public String getSenderUsername() {
        return senderUsername;
    }
    
    /**
     * Get the message content
     * @return The message content
     */
    public String getContent() {
        return content;
    }
    
    /**
     * Get the message timestamp
     * @return The message timestamp
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    /**
     * Get the message ID
     * @return The unique message ID
     */
    public String getMessageId() {
        return messageId;
    }
    
    /**
     * Get the message type
     * @return The message type
     */
    public MessageType getType() {
        return type;
    }
    
    /**
     * Get formatted timestamp as string
     * @return Formatted timestamp
     */
    public String getFormattedTime() {
        return timestamp.format(TIME_FORMATTER);
    }
    
    /**
     * Check if this is a system message
     * @return true if system message, false otherwise
     */
    public boolean isSystemMessage() {
        return type == MessageType.SYSTEM || type == MessageType.JOIN || type == MessageType.LEAVE;
    }
    
    /**
     * Check if this is a private message
     * @return true if private message, false otherwise
     */
    public boolean isPrivateMessage() {
        return type == MessageType.PRIVATE;
    }
    
    /**
     * Get display format for console output
     * @return Formatted message for display
     */
    public String getDisplayFormat() {
        switch (type) {
            case SYSTEM:
            case JOIN:
            case LEAVE:
                return String.format("[%s] *** %s", getFormattedTime(), content);
            case PRIVATE:
                return String.format("[%s] (Private) %s: %s", getFormattedTime(), senderUsername, content);
            case PUBLIC:
            default:
                return String.format("[%s] %s: %s", getFormattedTime(), senderUsername, content);
        }
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Message message = (Message) obj;
        return Objects.equals(messageId, message.messageId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(messageId);
    }
    
    @Override
    public String toString() {
        return String.format("Message{id='%s', sender='%s', type=%s, content='%s', timestamp=%s}", 
                           messageId, senderUsername, type, content, timestamp);
    }
}