package com.chatapp.utils;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Simple message history manager without external dependencies
 * Stores messages in plain text format for demonstration
 */
public class SimpleMessageHistory {
    private static final String HISTORY_DIR = "chat_history";
    private static final String FILE_EXTENSION = ".txt";
    
    /**
     * Save message to history file
     * @param roomId The room ID
     * @param sender The sender username
     * @param content The message content
     * @param timestamp The timestamp string
     * @return true if successful, false otherwise
     */
    public static boolean saveMessage(String roomId, String sender, String content, String timestamp) {
        try {
            // Create directory if it doesn't exist
            File dir = new File(HISTORY_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            // Append message to file
            File file = new File(dir, roomId + FILE_EXTENSION);
            try (PrintWriter writer = new PrintWriter(new FileWriter(file, true))) {
                writer.println(formatMessage(sender, content, timestamp));
            }
            
            return true;
        } catch (IOException e) {
            System.err.println("Error saving message: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Load message history for a room
     * @param roomId The room ID
     * @return List of message strings
     */
    public static List<String> loadHistory(String roomId) {
        List<String> messages = new ArrayList<>();
        File file = new File(HISTORY_DIR, roomId + FILE_EXTENSION);
        
        if (!file.exists()) {
            return messages;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                messages.add(line);
            }
        } catch (IOException e) {
            System.err.println("Error loading history: " + e.getMessage());
        }
        
        return messages;
    }
    
    /**
     * Format message for storage
     * @param sender The sender username
     * @param content The message content
     * @param timestamp The timestamp string
     * @return Formatted string
     */
    private static String formatMessage(String sender, String content, String timestamp) {
        return String.format("[%s] %s: %s", timestamp, sender, content);
    }
}