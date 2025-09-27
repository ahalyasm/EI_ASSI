package com.chatapp.models;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * User model representing a chat application user
 * Demonstrates encapsulation and proper OOP design
 */
public class User {
    private final String username;
    private final String userId;
    private final LocalDateTime joinedAt;
    private UserStatus status;
    private String currentRoomId;
    
    /**
     * Enum representing user status
     */
    public enum UserStatus {
        ONLINE, OFFLINE, AWAY, BUSY
    }
    
    /**
     * Constructor to create a new user
     * @param username The unique username for the user
     * @param userId The unique user ID
     */
    public User(String username, String userId) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be null or empty");
        }
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }
        
        this.username = username.trim();
        this.userId = userId.trim();
        this.joinedAt = LocalDateTime.now();
        this.status = UserStatus.ONLINE;
        this.currentRoomId = null;
    }
    
    /**
     * Get the username (immutable)
     * @return The username
     */
    public String getUsername() {
        return username;
    }
    
    /**
     * Get the user ID (immutable)
     * @return The user ID
     */
    public String getUserId() {
        return userId;
    }
    
    /**
     * Get the time when user joined (immutable)
     * @return The join timestamp
     */
    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }
    
    /**
     * Get current user status
     * @return The current status
     */
    public UserStatus getStatus() {
        return status;
    }
    
    /**
     * Set user status
     * @param status The new status to set
     */
    public void setStatus(UserStatus status) {
        this.status = status != null ? status : UserStatus.ONLINE;
    }
    
    /**
     * Get current room ID
     * @return The current room ID or null if not in any room
     */
    public String getCurrentRoomId() {
        return currentRoomId;
    }
    
    /**
     * Set current room ID
     * @param roomId The room ID to set
     */
    public void setCurrentRoomId(String roomId) {
        this.currentRoomId = roomId;
    }
    
    /**
     * Check if user is currently in a room
     * @return true if user is in a room, false otherwise
     */
    public boolean isInRoom() {
        return currentRoomId != null;
    }
    
    /**
     * Check if user is online
     * @return true if user is online, false otherwise
     */
    public boolean isOnline() {
        return status == UserStatus.ONLINE;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        User user = (User) obj;
        return Objects.equals(userId, user.userId) && Objects.equals(username, user.username);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(username, userId);
    }
    
    @Override
    public String toString() {
        return String.format("User{username='%s', userId='%s', status=%s, currentRoom='%s'}", 
                           username, userId, status, currentRoomId);
    }
}