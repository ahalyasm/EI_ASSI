package com.chatapp.services;

import com.chatapp.models.ChatRoom;
import com.chatapp.models.Message;
import com.chatapp.models.User;
import com.chatapp.patterns.ChatObserver;
import com.chatapp.patterns.ChatRoomManager;
import com.chatapp.patterns.ProtocolManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Set;

/**
 * Chat service implementing Observer pattern
 * Acts as a bridge between the console interface and the chat room manager
 * Implements ChatObserver to receive notifications about chat events
 */
public class ChatService implements ChatObserver {
    private static final Logger logger = LoggerFactory.getLogger(ChatService.class);
    
    private final ChatRoomManager chatRoomManager;
    private final ProtocolManager protocolManager;
    private User currentUser;
    private ChatRoom currentRoom;
    
    /**
     * Constructor for ChatService
     * @param protocolManager The protocol manager for handling communications
     */
    public ChatService(ProtocolManager protocolManager) {
        this.chatRoomManager = ChatRoomManager.getInstance();
        this.protocolManager = protocolManager;
        this.currentUser = null;
        this.currentRoom = null;
        
        // Register this service as an observer
        chatRoomManager.addObserver(this);
        
        logger.info("ChatService initialized");
    }
    
    /**
     * Login a user to the chat system
     * @param username The username to login with
     * @return true if login was successful, false otherwise
     */
    public boolean loginUser(String username) {
        if (username == null || username.trim().isEmpty()) {
            logger.warn("Login attempt with null or empty username");
            return false;
        }
        
        try {
            // Check if user already exists
            User existingUser = chatRoomManager.getActiveUser(username.trim());
            if (existingUser != null) {
                logger.warn("User {} is already logged in", username);
                return false;
            }
            
            // Create new user
            String userId = "user-" + System.currentTimeMillis();
            this.currentUser = new User(username.trim(), userId);
            
            logger.info("User {} logged in successfully with ID: {}", username, userId);
            return true;
            
        } catch (Exception e) {
            logger.error("Error during user login: " + username, e);
            return false;
        }
    }
    
    /**
     * Logout the current user
     */
    public void logoutUser() {
        if (currentUser != null) {
            // Leave current room if in one
            if (currentRoom != null) {
                leaveRoom();
            }
            
            logger.info("User {} logged out", currentUser.getUsername());
            this.currentUser = null;
        }
    }
    
    /**
     * Create a new chat room
     * @param roomId The room ID to create
     * @return true if room was created successfully, false otherwise
     */
    public boolean createRoom(String roomId) {
        if (currentUser == null) {
            logger.warn("Cannot create room: no user logged in");
            return false;
        }
        
        if (roomId == null || roomId.trim().isEmpty()) {
            logger.warn("Cannot create room: invalid room ID");
            return false;
        }
        
        try {
            chatRoomManager.createRoom(roomId.trim(), currentUser.getUsername());
            logger.info("Room {} created by user {}", roomId, currentUser.getUsername());
            return true;
            
        } catch (IllegalArgumentException e) {
            logger.warn("Room creation failed: {}", e.getMessage());
            return false;
        } catch (Exception e) {
            logger.error("Error creating room: " + roomId, e);
            return false;
        }
    }
    
    /**
     * Join an existing chat room
     * @param roomId The room ID to join
     * @return true if join was successful, false otherwise
     */
    public boolean joinRoom(String roomId) {
        if (currentUser == null) {
            logger.warn("Cannot join room: no user logged in");
            return false;
        }
        
        if (roomId == null || roomId.trim().isEmpty()) {
            logger.warn("Cannot join room: invalid room ID");
            return false;
        }
        
        try {
            // Leave current room if in one
            if (currentRoom != null) {
                leaveRoom();
            }
            
            ChatRoom room = chatRoomManager.joinRoom(roomId.trim(), currentUser);
            if (room == null) {
                logger.warn("Failed to join room: {} (room may not exist)", roomId);
                return false;
            }
            
            this.currentRoom = room;
            logger.info("User {} joined room {}", currentUser.getUsername(), roomId);
            
            // Display message history
            displayMessageHistory(roomId);
            
            return true;
            
        } catch (Exception e) {
            logger.error("Error joining room: " + roomId, e);
            return false;
        }
    }
    
    /**
     * Leave the current chat room
     * @return true if leave was successful, false otherwise
     */
    public boolean leaveRoom() {
        if (currentUser == null || currentRoom == null) {
            logger.warn("Cannot leave room: not in any room");
            return false;
        }
        
        try {
            String roomId = currentRoom.getRoomId();
            chatRoomManager.leaveRoom(roomId, currentUser.getUsername());
            
            logger.info("User {} left room {}", currentUser.getUsername(), roomId);
            this.currentRoom = null;
            
            return true;
            
        } catch (Exception e) {
            logger.error("Error leaving room", e);
            return false;
        }
    }
    
    /**
     * Send a message to the current room
     * @param messageContent The message content to send
     * @return true if message was sent successfully, false otherwise
     */
    public boolean sendMessage(String messageContent) {
        if (currentUser == null) {
            logger.warn("Cannot send message: no user logged in");
            return false;
        }
        
        if (currentRoom == null) {
            logger.warn("Cannot send message: not in any room");
            return false;
        }
        
        if (messageContent == null || messageContent.trim().isEmpty()) {
            logger.warn("Cannot send empty message");
            return false;
        }
        
        try {
            chatRoomManager.sendMessage(currentRoom.getRoomId(), 
                                      currentUser.getUsername(), 
                                      messageContent.trim());
            
            logger.debug("Message sent by {} in room {}: {}", 
                        currentUser.getUsername(), currentRoom.getRoomId(), messageContent);
            return true;
            
        } catch (Exception e) {
            logger.error("Error sending message", e);
            return false;
        }
    }
    
    /**
     * Send a private message to another user
     * @param targetUsername The recipient username
     * @param messageContent The message content
     * @return true if message was sent successfully, false otherwise
     */
    public boolean sendPrivateMessage(String targetUsername, String messageContent) {
        if (currentUser == null) {
            logger.warn("Cannot send private message: no user logged in");
            return false;
        }
        
        if (targetUsername == null || targetUsername.trim().isEmpty()) {
            logger.warn("Cannot send private message: invalid target username");
            return false;
        }
        
        if (messageContent == null || messageContent.trim().isEmpty()) {
            logger.warn("Cannot send empty private message");
            return false;
        }
        
        try {
            chatRoomManager.sendPrivateMessage(currentUser.getUsername(), 
                                             targetUsername.trim(), 
                                             messageContent.trim());
            
            logger.debug("Private message sent from {} to {}: {}", 
                        currentUser.getUsername(), targetUsername, messageContent);
            return true;
            
        } catch (Exception e) {
            logger.error("Error sending private message", e);
            return false;
        }
    }
    
    /**
     * Display message history for the current room
     * @param roomId The room ID to display history for
     */
    private void displayMessageHistory(String roomId) {
        try {
            List<Message> history = chatRoomManager.getMessageHistory(roomId);
            if (!history.isEmpty()) {
                protocolManager.broadcastMessage(Message.systemMessage("--- Message History ---"));
                
                for (Message message : history) {
                    protocolManager.broadcastMessage(message);
                }
                
                protocolManager.broadcastMessage(Message.systemMessage("--- End of History ---"));
            }
        } catch (Exception e) {
            logger.error("Error displaying message history", e);
        }
    }
    
    /**
     * Get available rooms
     * @return Set of room IDs
     */
    public Set<String> getAvailableRooms() {
        return chatRoomManager.getAllRoomIds();
    }
    
    /**
     * Get current room information
     * @return Current room or null if not in a room
     */
    public ChatRoom getCurrentRoom() {
        return currentRoom;
    }
    
    /**
     * Get current user information
     * @return Current user or null if not logged in
     */
    public User getCurrentUser() {
        return currentUser;
    }
    
    /**
     * Check if user is logged in
     * @return true if logged in, false otherwise
     */
    public boolean isLoggedIn() {
        return currentUser != null;
    }
    
    /**
     * Check if user is in a room
     * @return true if in a room, false otherwise
     */
    public boolean isInRoom() {
        return currentRoom != null;
    }
    
    // Observer Pattern Implementation
    
    @Override
    public void onMessageReceived(String roomId, String message, String senderUsername) {
        // Only process messages for the current room and not from current user
        if (currentRoom != null && 
            currentRoom.getRoomId().equals(roomId) && 
            !senderUsername.equals(currentUser.getUsername())) {
            
            Message chatMessage = new Message(senderUsername, message, java.time.LocalDateTime.now());
            protocolManager.broadcastMessage(chatMessage);
        }
    }
    
    @Override
    public void onUserJoined(String roomId, String username) {
        // Only process for current room and not current user
        if (currentRoom != null && 
            currentRoom.getRoomId().equals(roomId) && 
            !username.equals(currentUser.getUsername())) {
            
            Message joinMessage = Message.joinMessage(username);
            protocolManager.broadcastMessage(joinMessage);
        }
    }
    
    @Override
    public void onUserLeft(String roomId, String username) {
        // Only process for current room and not current user
        if (currentRoom != null && 
            currentRoom.getRoomId().equals(roomId) && 
            !username.equals(currentUser.getUsername())) {
            
            Message leaveMessage = Message.leaveMessage(username);
            protocolManager.broadcastMessage(leaveMessage);
        }
    }
    
    @Override
    public void onPrivateMessageReceived(String senderUsername, String message) {
        // Only process if not from current user
        if (currentUser != null && !senderUsername.equals(currentUser.getUsername())) {
            Message privateMessage = new Message(senderUsername, message, 
                                               java.time.LocalDateTime.now(), Message.MessageType.PRIVATE);
            protocolManager.broadcastMessage(privateMessage);
        }
    }
    
    /**
     * Shutdown the chat service
     */
    public void shutdown() {
        try {
            // Remove observer
            chatRoomManager.removeObserver(this);
            
            // Logout user
            logoutUser();
            
            logger.info("ChatService shut down successfully");
            
        } catch (Exception e) {
            logger.error("Error during ChatService shutdown", e);
        }
    }
}