package com.chatapp.services;

import com.chatapp.models.Message;
import com.chatapp.models.User;
import com.chatapp.utils.MessageHistoryManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Private Message Service
 * Manages private messages between users with persistent storage
 * Demonstrates advanced messaging patterns and data persistence
 */
public class PrivateMessageService {
    private static final Logger logger = LoggerFactory.getLogger(PrivateMessageService.class);
    
    private static final String PRIVATE_MESSAGE_PREFIX = "PM_";
    private static final int MAX_PRIVATE_MESSAGES = 100;
    
    private final MessageHistoryManager historyManager;
    private final Map<String, List<Message>> activeConversations;
    
    /**
     * Constructor for PrivateMessageService
     */
    public PrivateMessageService() {
        this.historyManager = new MessageHistoryManager();
        this.activeConversations = new ConcurrentHashMap<>();
        
        logger.info("PrivateMessageService initialized");
    }
    
    /**
     * Send a private message between users
     * @param senderUser The sender user
     * @param recipientUsername The recipient username
     * @param messageContent The message content
     * @return true if message was sent successfully, false otherwise
     */
    public boolean sendPrivateMessage(User senderUser, String recipientUsername, String messageContent) {
        if (senderUser == null) {
            logger.warn("Cannot send private message: sender is null");
            return false;
        }
        
        if (recipientUsername == null || recipientUsername.trim().isEmpty()) {
            logger.warn("Cannot send private message: invalid recipient username");
            return false;
        }
        
        if (messageContent == null || messageContent.trim().isEmpty()) {
            logger.warn("Cannot send private message: empty content");
            return false;
        }
        
        try {
            String conversationId = generateConversationId(senderUser.getUsername(), recipientUsername);
            
            // Create private message
            Message privateMessage = new Message(
                senderUser.getUsername(), 
                messageContent.trim(), 
                LocalDateTime.now(), 
                Message.MessageType.PRIVATE
            );
            
            // Store in active conversations
            List<Message> conversation = activeConversations.computeIfAbsent(
                conversationId, 
                k -> new ArrayList<>()
            );
            conversation.add(privateMessage);
            
            // Limit conversation size
            if (conversation.size() > MAX_PRIVATE_MESSAGES) {
                conversation.remove(0);
            }
            
            // Persist to storage
            String persistenceKey = PRIVATE_MESSAGE_PREFIX + conversationId;
            historyManager.appendToRoomHistory(persistenceKey, privateMessage);
            
            logger.debug("Private message sent from {} to {}: {}", 
                        senderUser.getUsername(), recipientUsername, messageContent);
            
            return true;
            
        } catch (Exception e) {
            logger.error("Error sending private message", e);
            return false;
        }
    }
    
    /**
     * Get conversation history between two users
     * @param user1 First user username
     * @param user2 Second user username
     * @return List of messages in the conversation
     */
    public List<Message> getConversationHistory(String user1, String user2) {
        if (user1 == null || user2 == null) {
            logger.warn("Cannot get conversation history: invalid usernames");
            return new ArrayList<>();
        }
        
        try {
            String conversationId = generateConversationId(user1, user2);
            
            // First check active conversations
            List<Message> activeConversation = activeConversations.get(conversationId);
            
            if (activeConversation == null || activeConversation.isEmpty()) {
                // Load from persistent storage
                String persistenceKey = PRIVATE_MESSAGE_PREFIX + conversationId;
                List<Message> persistedHistory = historyManager.loadRoomHistory(persistenceKey);
                
                if (!persistedHistory.isEmpty()) {
                    activeConversations.put(conversationId, new ArrayList<>(persistedHistory));
                    return new ArrayList<>(persistedHistory);
                }
                
                return new ArrayList<>();
            }
            
            return new ArrayList<>(activeConversation);
            
        } catch (Exception e) {
            logger.error("Error getting conversation history between {} and {}", user1, user2, e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Get all conversations for a specific user
     * @param username The username to get conversations for
     * @return Map of conversation partner to message list
     */
    public Map<String, List<Message>> getAllUserConversations(String username) {
        if (username == null || username.trim().isEmpty()) {
            logger.warn("Cannot get conversations: invalid username");
            return new HashMap<>();
        }
        
        Map<String, List<Message>> userConversations = new HashMap<>();
        
        try {
            // Check active conversations
            for (Map.Entry<String, List<Message>> entry : activeConversations.entrySet()) {
                String conversationId = entry.getKey();
                String[] users = parseConversationId(conversationId);
                
                if (users.length == 2 && (users[0].equals(username) || users[1].equals(username))) {
                    String partner = users[0].equals(username) ? users[1] : users[0];
                    userConversations.put(partner, new ArrayList<>(entry.getValue()));
                }
            }
            
            // TODO: Could also scan persistent storage for additional conversations
            
            logger.debug("Found {} conversations for user: {}", userConversations.size(), username);
            
        } catch (Exception e) {
            logger.error("Error getting all conversations for user: " + username, e);
        }
        
        return userConversations;
    }
    
    /**
     * Get recent messages for a user (from all their conversations)
     * @param username The username
     * @param maxMessages Maximum number of recent messages to return
     * @return List of recent private messages
     */
    public List<Message> getRecentMessages(String username, int maxMessages) {
        if (username == null || username.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        List<Message> allMessages = new ArrayList<>();
        
        try {
            Map<String, List<Message>> conversations = getAllUserConversations(username);
            
            for (List<Message> conversation : conversations.values()) {
                allMessages.addAll(conversation);
            }
            
            // Sort by timestamp (most recent first)
            allMessages.sort((m1, m2) -> m2.getTimestamp().compareTo(m1.getTimestamp()));
            
            // Limit to maxMessages
            if (allMessages.size() > maxMessages) {
                allMessages = allMessages.subList(0, maxMessages);
            }
            
            logger.debug("Retrieved {} recent messages for user: {}", allMessages.size(), username);
            
        } catch (Exception e) {
            logger.error("Error getting recent messages for user: " + username, e);
        }
        
        return allMessages;
    }
    
    /**
     * Delete a conversation between two users
     * @param user1 First user username
     * @param user2 Second user username
     * @return true if deletion was successful, false otherwise
     */
    public boolean deleteConversation(String user1, String user2) {
        if (user1 == null || user2 == null) {
            logger.warn("Cannot delete conversation: invalid usernames");
            return false;
        }
        
        try {
            String conversationId = generateConversationId(user1, user2);
            
            // Remove from active conversations
            activeConversations.remove(conversationId);
            
            // Remove from persistent storage
            String persistenceKey = PRIVATE_MESSAGE_PREFIX + conversationId;
            boolean deleted = historyManager.deleteRoomHistory(persistenceKey);
            
            logger.info("Deleted conversation between {} and {}: {}", user1, user2, deleted);
            return deleted;
            
        } catch (Exception e) {
            logger.error("Error deleting conversation between {} and {}", user1, user2, e);
            return false;
        }
    }
    
    /**
     * Get statistics about private messaging
     * @param username The username to get stats for
     * @return Map of statistics
     */
    public Map<String, Object> getMessageStats(String username) {
        Map<String, Object> stats = new HashMap<>();
        
        try {
            Map<String, List<Message>> conversations = getAllUserConversations(username);
            
            int totalConversations = conversations.size();
            int totalMessages = conversations.values().stream()
                .mapToInt(List::size)
                .sum();
            
            int sentMessages = conversations.values().stream()
                .flatMap(List::stream)
                .mapToInt(msg -> msg.getSenderUsername().equals(username) ? 1 : 0)
                .sum();
            
            int receivedMessages = totalMessages - sentMessages;
            
            stats.put("totalConversations", totalConversations);
            stats.put("totalMessages", totalMessages);
            stats.put("sentMessages", sentMessages);
            stats.put("receivedMessages", receivedMessages);
            
            if (!conversations.isEmpty()) {
                String mostActivePartner = conversations.entrySet().stream()
                    .max(Map.Entry.comparingByValue((list1, list2) -> Integer.compare(list1.size(), list2.size())))
                    .map(Map.Entry::getKey)
                    .orElse("None");
                
                stats.put("mostActivePartner", mostActivePartner);
            } else {
                stats.put("mostActivePartner", "None");
            }
            
            logger.debug("Generated message stats for user: {}", username);
            
        } catch (Exception e) {
            logger.error("Error generating message stats for user: " + username, e);
            stats.put("error", "Failed to generate stats");
        }
        
        return stats;
    }
    
    /**
     * Generate a unique conversation ID for two users
     * @param user1 First username
     * @param user2 Second username
     * @return Unique conversation ID
     */
    private String generateConversationId(String user1, String user2) {
        // Ensure consistent ordering for the same pair of users
        String[] users = {user1, user2};
        Arrays.sort(users);
        return users[0] + "_" + users[1];
    }
    
    /**
     * Parse a conversation ID back into usernames
     * @param conversationId The conversation ID
     * @return Array of usernames [user1, user2]
     */
    private String[] parseConversationId(String conversationId) {
        if (conversationId == null || !conversationId.contains("_")) {
            return new String[0];
        }
        return conversationId.split("_", 2);
    }
    
    /**
     * Clear all active conversations (memory only, not persistent storage)
     */
    public void clearActiveConversations() {
        activeConversations.clear();
        logger.info("Cleared all active conversations from memory");
    }
    
    /**
     * Get the count of active conversations in memory
     * @return Number of active conversations
     */
    public int getActiveConversationCount() {
        return activeConversations.size();
    }
}