package com.chatapp.patterns;

import java.util.List;

/**
 * Subject interface for the Observer Pattern
 * Defines methods for managing observers and notifying them of events
 */
public interface ChatSubject {
    /**
     * Add an observer to receive notifications
     * @param observer The observer to add
     */
    void addObserver(ChatObserver observer);
    
    /**
     * Remove an observer from notifications
     * @param observer The observer to remove
     */
    void removeObserver(ChatObserver observer);
    
    /**
     * Notify all observers about a new message
     * @param roomId The ID of the chat room
     * @param message The message content
     * @param senderUsername The username of the message sender
     */
    void notifyMessageReceived(String roomId, String message, String senderUsername);
    
    /**
     * Notify all observers about a user joining
     * @param roomId The ID of the chat room
     * @param username The username of the user who joined
     */
    void notifyUserJoined(String roomId, String username);
    
    /**
     * Notify all observers about a user leaving
     * @param roomId The ID of the chat room
     * @param username The username of the user who left
     */
    void notifyUserLeft(String roomId, String username);
    
    /**
     * Notify observers about a private message
     * @param targetUsername The username of the recipient
     * @param senderUsername The username of the sender
     * @param message The private message content
     */
    void notifyPrivateMessage(String targetUsername, String senderUsername, String message);
    
    /**
     * Get all registered observers
     * @return List of all observers
     */
    List<ChatObserver> getObservers();
}