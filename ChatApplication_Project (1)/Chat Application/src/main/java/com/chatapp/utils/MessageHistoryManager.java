package com.chatapp.utils;

import com.chatapp.models.Message;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for persisting and loading message history
 * Provides file-based storage for chat room messages
 * Demonstrates robust error handling and file I/O operations
 */
public class MessageHistoryManager {
    private static final Logger logger = LoggerFactory.getLogger(MessageHistoryManager.class);
    
    private static final String HISTORY_DIR = "chat_history";
    private static final String HISTORY_FILE_EXTENSION = ".json";
    private static final int MAX_HISTORY_PER_ROOM = 1000;
    
    private final ObjectMapper objectMapper;
    private final Path historyDirectory;
    
    /**
     * Constructor for MessageHistoryManager
     */
    public MessageHistoryManager() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        
        this.historyDirectory = Paths.get(HISTORY_DIR);
        initializeHistoryDirectory();
        
        logger.info("MessageHistoryManager initialized with directory: {}", historyDirectory);
    }
    
    /**
     * Initialize the history directory
     */
    private void initializeHistoryDirectory() {
        try {
            if (!Files.exists(historyDirectory)) {
                Files.createDirectories(historyDirectory);
                logger.info("Created history directory: {}", historyDirectory);
            }
        } catch (IOException e) {
            logger.error("Failed to create history directory: {}", historyDirectory, e);
        }
    }
    
    /**
     * Save message history for a room
     * @param roomId The room ID
     * @param messages List of messages to save
     * @return true if save was successful, false otherwise
     */
    public boolean saveRoomHistory(String roomId, List<Message> messages) {
        if (roomId == null || roomId.trim().isEmpty()) {
            logger.warn("Cannot save history: invalid room ID");
            return false;
        }
        
        if (messages == null) {
            messages = new ArrayList<>();
        }
        
        try {
            Path historyFile = getHistoryFilePath(roomId);
            
            // Limit the number of messages to prevent files from growing too large
            List<Message> messagesToSave = messages.size() > MAX_HISTORY_PER_ROOM ?
                messages.subList(messages.size() - MAX_HISTORY_PER_ROOM, messages.size()) : messages;
            
            // Create a wrapper object for better JSON structure
            HistoryWrapper wrapper = new HistoryWrapper(roomId, LocalDateTime.now(), messagesToSave);
            
            objectMapper.writeValue(historyFile.toFile(), wrapper);
            
            logger.debug("Saved {} messages for room: {}", messagesToSave.size(), roomId);
            return true;
            
        } catch (IOException e) {
            logger.error("Error saving history for room: " + roomId, e);
            return false;
        }
    }
    
    /**
     * Load message history for a room
     * @param roomId The room ID
     * @return List of messages, empty list if none found or error occurred
     */
    public List<Message> loadRoomHistory(String roomId) {
        if (roomId == null || roomId.trim().isEmpty()) {
            logger.warn("Cannot load history: invalid room ID");
            return new ArrayList<>();
        }
        
        try {
            Path historyFile = getHistoryFilePath(roomId);
            
            if (!Files.exists(historyFile)) {
                logger.debug("No history file found for room: {}", roomId);
                return new ArrayList<>();
            }
            
            HistoryWrapper wrapper = objectMapper.readValue(historyFile.toFile(), HistoryWrapper.class);
            
            logger.debug("Loaded {} messages for room: {}", wrapper.getMessages().size(), roomId);
            return wrapper.getMessages();
            
        } catch (IOException e) {
            logger.error("Error loading history for room: " + roomId, e);
            return new ArrayList<>();
        }
    }
    
    /**
     * Append a single message to room history
     * @param roomId The room ID
     * @param message The message to append
     * @return true if append was successful, false otherwise
     */
    public boolean appendToRoomHistory(String roomId, Message message) {
        if (message == null) {
            logger.warn("Cannot append null message to history");
            return false;
        }
        
        try {
            List<Message> existingHistory = loadRoomHistory(roomId);
            existingHistory.add(message);
            
            return saveRoomHistory(roomId, existingHistory);
            
        } catch (Exception e) {
            logger.error("Error appending message to history for room: " + roomId, e);
            return false;
        }
    }
    
    /**
     * Get the file path for a room's history
     * @param roomId The room ID
     * @return Path to the history file
     */
    private Path getHistoryFilePath(String roomId) {
        String sanitizedRoomId = sanitizeFileName(roomId);
        return historyDirectory.resolve(sanitizedRoomId + HISTORY_FILE_EXTENSION);
    }
    
    /**
     * Sanitize room ID to make it safe for file names
     * @param roomId The room ID to sanitize
     * @return Sanitized file name
     */
    private String sanitizeFileName(String roomId) {
        return roomId.replaceAll("[^a-zA-Z0-9_-]", "_");
    }
    
    /**
     * Delete history for a room
     * @param roomId The room ID
     * @return true if deletion was successful, false otherwise
     */
    public boolean deleteRoomHistory(String roomId) {
        if (roomId == null || roomId.trim().isEmpty()) {
            logger.warn("Cannot delete history: invalid room ID");
            return false;
        }
        
        try {
            Path historyFile = getHistoryFilePath(roomId);
            
            if (Files.exists(historyFile)) {
                Files.delete(historyFile);
                logger.info("Deleted history file for room: {}", roomId);
                return true;
            } else {
                logger.debug("No history file to delete for room: {}", roomId);
                return true; // Consider success if file doesn't exist
            }
            
        } catch (IOException e) {
            logger.error("Error deleting history for room: " + roomId, e);
            return false;
        }
    }
    
    /**
     * Get all rooms that have history files
     * @return List of room IDs with saved history
     */
    public List<String> getRoomsWithHistory() {
        List<String> roomIds = new ArrayList<>();
        
        try {
            if (!Files.exists(historyDirectory)) {
                return roomIds;
            }
            
            Files.list(historyDirectory)
                .filter(path -> path.toString().endsWith(HISTORY_FILE_EXTENSION))
                .forEach(path -> {
                    String fileName = path.getFileName().toString();
                    String roomId = fileName.substring(0, fileName.length() - HISTORY_FILE_EXTENSION.length());
                    roomIds.add(roomId);
                });
                
            logger.debug("Found {} rooms with history", roomIds.size());
            
        } catch (IOException e) {
            logger.error("Error listing rooms with history", e);
        }
        
        return roomIds;
    }
    
    /**
     * Get the size of history for a room (number of messages)
     * @param roomId The room ID
     * @return Number of messages in history, -1 if error occurred
     */
    public int getHistorySize(String roomId) {
        try {
            List<Message> history = loadRoomHistory(roomId);
            return history.size();
        } catch (Exception e) {
            logger.error("Error getting history size for room: " + roomId, e);
            return -1;
        }
    }
    
    /**
     * Clean up old history files (older than specified days)
     * @param maxAgeDays Maximum age in days for history files
     * @return Number of files cleaned up
     */
    public int cleanupOldHistory(int maxAgeDays) {
        int cleanedUp = 0;
        
        try {
            if (!Files.exists(historyDirectory)) {
                return cleanedUp;
            }
            
            LocalDateTime cutoffTime = LocalDateTime.now().minusDays(maxAgeDays);
            
            Files.list(historyDirectory)
                .filter(path -> path.toString().endsWith(HISTORY_FILE_EXTENSION))
                .forEach(path -> {
                    try {
                        LocalDateTime fileTime = Files.getLastModifiedTime(path).toInstant()
                            .atZone(java.time.ZoneId.systemDefault()).toLocalDateTime();
                        
                        if (fileTime.isBefore(cutoffTime)) {
                            Files.delete(path);
                            logger.info("Cleaned up old history file: {}", path.getFileName());
                        }
                    } catch (IOException e) {
                        logger.error("Error processing file during cleanup: {}", path, e);
                    }
                });
                
            logger.info("Cleanup completed. Cleaned up {} old history files", cleanedUp);
            
        } catch (IOException e) {
            logger.error("Error during history cleanup", e);
        }
        
        return cleanedUp;
    }
    
    /**
     * Wrapper class for JSON serialization of room history
     */
    public static class HistoryWrapper {
        private String roomId;
        private LocalDateTime savedAt;
        private List<Message> messages;
        
        // Default constructor for Jackson
        public HistoryWrapper() {}
        
        public HistoryWrapper(String roomId, LocalDateTime savedAt, List<Message> messages) {
            this.roomId = roomId;
            this.savedAt = savedAt;
            this.messages = messages != null ? messages : new ArrayList<>();
        }
        
        // Getters and setters for Jackson
        public String getRoomId() { return roomId; }
        public void setRoomId(String roomId) { this.roomId = roomId; }
        
        public LocalDateTime getSavedAt() { return savedAt; }
        public void setSavedAt(LocalDateTime savedAt) { this.savedAt = savedAt; }
        
        public List<Message> getMessages() { return messages; }
        public void setMessages(List<Message> messages) { this.messages = messages; }
    }
}