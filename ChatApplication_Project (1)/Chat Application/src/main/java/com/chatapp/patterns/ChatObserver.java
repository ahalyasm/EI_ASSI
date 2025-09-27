package com.chatapp.patterns;

/**
 * Observer interface for the Observer Pattern
 * Used to notify subscribers about chat events like new messages or user activities
 */
public interface ChatObserver {
    /**
     * Called when a new message is received in a chat room
     * @param roomId The ID of the chat room
     * @param message The message content
     * @param senderUsername The username of the message sender
     */
    void onMessageReceived(String roomId, String message, String senderUsername);
    
    /**
     * Called when a user joins a chat room
     * @param roomId The ID of the chat room
     * @param username The username of the user who joined
     */
    void onUserJoined(String roomId, String username);
    
    /**
     * Called when a user leaves a chat room
     * @param roomId The ID of the chat room
     * @param username The username of the user who left
     */
    void onUserLeft(String roomId, String username);
    
    /**
     * Called when a private message is received
     * @param senderUsername The username of the message sender
     * @param message The private message content
     */
    void onPrivateMessageReceived(String senderUsername, String message);
}