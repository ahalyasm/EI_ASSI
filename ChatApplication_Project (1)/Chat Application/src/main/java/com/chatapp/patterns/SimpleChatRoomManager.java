package com.chatapp.patterns;

import com.chatapp.models.ChatRoom;
import com.chatapp.models.Message;
import com.chatapp.models.User;
import com.chatapp.utils.SimpleMessageHistory;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Singleton SimpleChatRoomManager implementing Observer Pattern
 * Manages all chat rooms, users, and message broadcasting
 * Thread-safe implementation for concurrent access
 * Simplified version without external dependencies
 */
public class SimpleChatRoomManager implements ChatSubject {
    
    // Singleton instance - volatile ensures thread safety
    private static volatile SimpleChatRoomManager instance;
    
    // Thread-safe collections for concurrent access
    private final Map<String, ChatRoom> chatRooms;
    private final Map<String, User> activeUsers;
    private final List<ChatObserver> observers;
    private final Map<String, List<Message>> messageHistory;
    
    /**
     * Private constructor to prevent external instantiation
     */
    private SimpleChatRoomManager() {
        this.chatRooms = new ConcurrentHashMap<>();
        this.activeUsers = new ConcurrentHashMap<>();
        this.observers = new CopyOnWriteArrayList<>();
        this.messageHistory = new ConcurrentHashMap<>();
        System.out.println("SimpleChatRoomManager singleton instance created");
    }
    
    /**
     * Get the singleton instance using double-checked locking pattern
     * @return The singleton SimpleChatRoomManager instance
     */
    public static SimpleChatRoomManager getInstance() {
        if (instance == null) {
            synchronized (SimpleChatRoomManager.class) {
                if (instance == null) {
                    instance = new SimpleChatRoomManager();
                }
            }
        }
        return instance;
    }
    
    /**
     * Create a new chat room
     * @param roomId The unique identifier for the room
     * @param creatorUsername The username of the room creator
     * @return The created ChatRoom object
     */
    public synchronized ChatRoom createRoom(String roomId, String creatorUsername) {
        if (chatRooms.containsKey(roomId)) {
            System.out.println("WARNING: Attempted to create room that already exists: " + roomId);
            throw new IllegalArgumentException("Room with ID '" + roomId + "' already exists");
        }
        
        ChatRoom room = new ChatRoom(roomId, creatorUsername);
        chatRooms.put(roomId, room);
        messageHistory.put(roomId, new ArrayList<>());
        
        System.out.println("Created new chat room: " + roomId + " by user: " + creatorUsername);
        return room;
    }
    
    /**
     * Join an existing chat room
     * @param roomId The room ID to join
     * @param user The user joining the room
     * @return The ChatRoom object if successful, null otherwise
     */
    public synchronized ChatRoom joinRoom(String roomId, User user) {
        ChatRoom room = chatRooms.get(roomId);
        if (room == null) {
            System.out.println("WARNING: User " + user.getUsername() + " attempted to join non-existent room: " + roomId);
            return null;
        }
        
        room.addUser(user);
        activeUsers.put(user.getUsername(), user);
        
        // Notify observers about user joining
        notifyUserJoined(roomId, user.getUsername());
        
        System.out.println("User " + user.getUsername() + " joined room: " + roomId);
        return room;
    }
    
    /**
     * Remove user from a chat room
     * @param roomId The room ID to leave
     * @param username The username of the user leaving
     */
    public synchronized void leaveRoom(String roomId, String username) {
        ChatRoom room = chatRooms.get(roomId);
        if (room != null) {
            room.removeUser(username);
            
            // Notify observers about user leaving
            notifyUserLeft(roomId, username);
            
            System.out.println("User " + username + " left room: " + roomId);
            
            // Remove empty rooms (optional cleanup)
            if (room.getActiveUsers().isEmpty()) {
                chatRooms.remove(roomId);
                System.out.println("Removed empty room: " + roomId);
            }
        }
    }
    
    /**
     * Send a message to a chat room
     * @param roomId The target room ID
     * @param senderUsername The username of the sender
     * @param messageContent The message content
     */
    public void sendMessage(String roomId, String senderUsername, String messageContent) {
        ChatRoom room = chatRooms.get(roomId);
        if (room == null) {
            System.out.println("WARNING: Attempted to send message to non-existent room: " + roomId);
            return;
        }
        
        // Create and store message
        Message message = new Message(senderUsername, messageContent, LocalDateTime.now());
        messageHistory.computeIfAbsent(roomId, k -> new ArrayList<>()).add(message);
        
        // Save to file history
        SimpleMessageHistory.saveMessage(roomId, senderUsername, messageContent, message.getFormattedTime());
        
        // Notify observers about new message
        notifyMessageReceived(roomId, messageContent, senderUsername);
        
        System.out.println("DEBUG: Message sent in room " + roomId + ": [" + senderUsername + "] " + messageContent);
    }
    
    /**
     * Send a private message between users
     * @param senderUsername The sender's username
     * @param targetUsername The recipient's username
     * @param messageContent The message content
     */
    public void sendPrivateMessage(String senderUsername, String targetUsername, String messageContent) {
        User targetUser = activeUsers.get(targetUsername);
        if (targetUser == null) {
            System.out.println("WARNING: Attempted to send private message to non-existent user: " + targetUsername);
            return;
        }
        
        // Notify observers about private message
        notifyPrivateMessage(targetUsername, senderUsername, messageContent);
        
        System.out.println("DEBUG: Private message sent from " + senderUsername + " to " + targetUsername + ": " + messageContent);
    }
    
    /**
     * Get message history for a room
     * @param roomId The room ID
     * @return List of messages in the room
     */
    public List<Message> getMessageHistory(String roomId) {
        // First try in-memory cache
        List<Message> inMemoryHistory = messageHistory.get(roomId);
        
        if (inMemoryHistory == null || inMemoryHistory.isEmpty()) {
            // Load from file history as strings
            List<String> fileHistory = SimpleMessageHistory.loadHistory(roomId);
            // For now, return empty list if no in-memory history
            // In a full implementation, we would parse the file history back to Message objects
            return new ArrayList<>();
        }
        
        return new ArrayList<>(inMemoryHistory);
    }
    
    /**
     * Get a chat room by ID
     * @param roomId The room ID
     * @return The ChatRoom object or null if not found
     */
    public ChatRoom getRoom(String roomId) {
        return chatRooms.get(roomId);
    }
    
    /**
     * Get all available chat rooms
     * @return Set of all room IDs
     */
    public Set<String> getAllRoomIds() {
        return new HashSet<>(chatRooms.keySet());
    }
    
    /**
     * Get an active user by username
     * @param username The username to search for
     * @return The User object or null if not found
     */
    public User getActiveUser(String username) {
        return activeUsers.get(username);
    }
    
    /**
     * Get all active users
     * @return Collection of all active users
     */
    public Collection<User> getAllActiveUsers() {
        return new ArrayList<>(activeUsers.values());
    }
    
    // Observer Pattern Implementation
    
    @Override
    public void addObserver(ChatObserver observer) {
        observers.add(observer);
        System.out.println("DEBUG: Observer added. Total observers: " + observers.size());
    }
    
    @Override
    public void removeObserver(ChatObserver observer) {
        observers.remove(observer);
        System.out.println("DEBUG: Observer removed. Total observers: " + observers.size());
    }
    
    @Override
    public void notifyMessageReceived(String roomId, String message, String senderUsername) {
        for (ChatObserver observer : observers) {
            try {
                observer.onMessageReceived(roomId, message, senderUsername);
            } catch (Exception e) {
                System.err.println("ERROR: Error notifying observer about message: " + e.getMessage());
            }
        }
    }
    
    @Override
    public void notifyUserJoined(String roomId, String username) {
        for (ChatObserver observer : observers) {
            try {
                observer.onUserJoined(roomId, username);
            } catch (Exception e) {
                System.err.println("ERROR: Error notifying observer about user join: " + e.getMessage());
            }
        }
    }
    
    @Override
    public void notifyUserLeft(String roomId, String username) {
        for (ChatObserver observer : observers) {
            try {
                observer.onUserLeft(roomId, username);
            } catch (Exception e) {
                System.err.println("ERROR: Error notifying observer about user leave: " + e.getMessage());
            }
        }
    }
    
    @Override
    public void notifyPrivateMessage(String targetUsername, String senderUsername, String message) {
        for (ChatObserver observer : observers) {
            try {
                observer.onPrivateMessageReceived(senderUsername, message);
            } catch (Exception e) {
                System.err.println("ERROR: Error notifying observer about private message: " + e.getMessage());
            }
        }
    }
    
    @Override
    public List<ChatObserver> getObservers() {
        return new ArrayList<>(observers);
    }
}