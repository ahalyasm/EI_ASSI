package com.chatapp.models;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ChatRoom model representing a chat room
 * Demonstrates encapsulation, composition, and proper OOP design
 * Thread-safe implementation for concurrent access
 */
public class ChatRoom {
    private final String roomId;
    private final String creatorUsername;
    private final LocalDateTime createdAt;
    private final Map<String, User> activeUsers;
    private final List<Message> recentMessages;
    private final int maxRecentMessages;
    private RoomStatus status;
    
    /**
     * Enum representing room status
     */
    public enum RoomStatus {
        ACTIVE, INACTIVE, ARCHIVED
    }
    
    /**
     * Constructor to create a new chat room
     * @param roomId The unique room identifier
     * @param creatorUsername The username of the room creator
     */
    public ChatRoom(String roomId, String creatorUsername) {
        this(roomId, creatorUsername, 50); // Default max recent messages
    }
    
    /**
     * Constructor with custom message history size
     * @param roomId The unique room identifier
     * @param creatorUsername The username of the room creator
     * @param maxRecentMessages Maximum number of recent messages to keep
     */
    public ChatRoom(String roomId, String creatorUsername, int maxRecentMessages) {
        if (roomId == null || roomId.trim().isEmpty()) {
            throw new IllegalArgumentException("Room ID cannot be null or empty");
        }
        if (creatorUsername == null || creatorUsername.trim().isEmpty()) {
            throw new IllegalArgumentException("Creator username cannot be null or empty");
        }
        if (maxRecentMessages <= 0) {
            throw new IllegalArgumentException("Max recent messages must be positive");
        }
        
        this.roomId = roomId.trim();
        this.creatorUsername = creatorUsername.trim();
        this.createdAt = LocalDateTime.now();
        this.activeUsers = new ConcurrentHashMap<>();
        this.recentMessages = Collections.synchronizedList(new ArrayList<>());
        this.maxRecentMessages = maxRecentMessages;
        this.status = RoomStatus.ACTIVE;
    }
    
    /**
     * Add a user to the chat room
     * @param user The user to add
     * @return true if user was added, false if already present
     */
    public synchronized boolean addUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }
        
        if (activeUsers.containsKey(user.getUsername())) {
            return false; // User already in room
        }
        
        activeUsers.put(user.getUsername(), user);
        user.setCurrentRoomId(roomId);
        
        // Add join message to recent messages
        addMessage(Message.joinMessage(user.getUsername()));
        
        return true;
    }
    
    /**
     * Remove a user from the chat room
     * @param username The username of the user to remove
     * @return The removed User object, or null if not found
     */
    public synchronized User removeUser(String username) {
        if (username == null) {
            return null;
        }
        
        User removedUser = activeUsers.remove(username);
        if (removedUser != null) {
            removedUser.setCurrentRoomId(null);
            
            // Add leave message to recent messages
            addMessage(Message.leaveMessage(username));
            
            // Update room status if empty
            if (activeUsers.isEmpty()) {
                status = RoomStatus.INACTIVE;
            }
        }
        
        return removedUser;
    }
    
    /**
     * Add a message to the room's recent messages
     * @param message The message to add
     */
    public synchronized void addMessage(Message message) {
        if (message == null) {
            return;
        }
        
        recentMessages.add(message);
        
        // Keep only recent messages (FIFO queue behavior)
        while (recentMessages.size() > maxRecentMessages) {
            recentMessages.remove(0);
        }
    }
    
    /**
     * Get room ID (immutable)
     * @return The room ID
     */
    public String getRoomId() {
        return roomId;
    }
    
    /**
     * Get creator username (immutable)
     * @return The creator username
     */
    public String getCreatorUsername() {
        return creatorUsername;
    }
    
    /**
     * Get creation timestamp (immutable)
     * @return The creation timestamp
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    /**
     * Get current room status
     * @return The room status
     */
    public RoomStatus getStatus() {
        return status;
    }
    
    /**
     * Set room status
     * @param status The new status
     */
    public void setStatus(RoomStatus status) {
        this.status = status != null ? status : RoomStatus.ACTIVE;
    }
    
    /**
     * Get all active users (defensive copy)
     * @return Collection of active users
     */
    public Collection<User> getActiveUsers() {
        return new ArrayList<>(activeUsers.values());
    }
    
    /**
     * Get active user by username
     * @param username The username to search for
     * @return The User object or null if not found
     */
    public User getUser(String username) {
        return activeUsers.get(username);
    }
    
    /**
     * Get list of active usernames
     * @return List of usernames
     */
    public List<String> getActiveUsernames() {
        return new ArrayList<>(activeUsers.keySet());
    }
    
    /**
     * Get recent messages (defensive copy)
     * @return List of recent messages
     */
    public List<Message> getRecentMessages() {
        synchronized (recentMessages) {
            return new ArrayList<>(recentMessages);
        }
    }
    
    /**
     * Get the number of active users
     * @return User count
     */
    public int getUserCount() {
        return activeUsers.size();
    }
    
    /**
     * Check if user is in this room
     * @param username The username to check
     * @return true if user is in room, false otherwise
     */
    public boolean hasUser(String username) {
        return activeUsers.containsKey(username);
    }
    
    /**
     * Check if room is empty
     * @return true if no active users, false otherwise
     */
    public boolean isEmpty() {
        return activeUsers.isEmpty();
    }
    
    /**
     * Check if room is active
     * @return true if room status is active, false otherwise
     */
    public boolean isActive() {
        return status == RoomStatus.ACTIVE;
    }
    
    /**
     * Get room info summary for display
     * @return Formatted room information
     */
    public String getRoomInfo() {
        return String.format("Room: %s | Users: %d | Status: %s | Created by: %s", 
                           roomId, getUserCount(), status, creatorUsername);
    }
    
    /**
     * Get formatted user list for display
     * @return Formatted list of active users
     */
    public String getFormattedUserList() {
        if (activeUsers.isEmpty()) {
            return "No active users";
        }
        
        StringBuilder sb = new StringBuilder("Active users: ");
        List<String> usernames = new ArrayList<>(activeUsers.keySet());
        Collections.sort(usernames);
        
        for (int i = 0; i < usernames.size(); i++) {
            sb.append(usernames.get(i));
            if (i < usernames.size() - 1) {
                sb.append(", ");
            }
        }
        
        return sb.toString();
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ChatRoom chatRoom = (ChatRoom) obj;
        return Objects.equals(roomId, chatRoom.roomId);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(roomId);
    }
    
    @Override
    public String toString() {
        return String.format("ChatRoom{roomId='%s', creator='%s', users=%d, status=%s}", 
                           roomId, creatorUsername, getUserCount(), status);
    }
}