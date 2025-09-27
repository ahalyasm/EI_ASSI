package com.chatapp.patterns;

import com.chatapp.models.Message;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Console-based communication protocol adapter
 * Part of the Adapter Pattern - adapts console output to the CommunicationProtocol interface
 * This is the primary protocol for the console-based chat application
 */
public class ConsoleProtocolAdapter implements CommunicationProtocol {
    private static final Logger logger = LoggerFactory.getLogger(ConsoleProtocolAdapter.class);
    
    private boolean initialized;
    private String protocolName;
    
    /**
     * Constructor for console protocol adapter
     */
    public ConsoleProtocolAdapter() {
        this.protocolName = "Console Protocol";
        this.initialized = false;
    }
    
    @Override
    public boolean sendMessage(Message message, List<String> recipients) {
        if (!isAvailable()) {
            logger.error("Console protocol is not available");
            return false;
        }
        
        try {
            // For console application, we'll print the message
            // In a real implementation, this might filter recipients
            String formattedMessage = message.getDisplayFormat();
            
            if (recipients != null && !recipients.isEmpty()) {
                System.out.println("(To: " + String.join(", ", recipients) + ") " + formattedMessage);
            } else {
                System.out.println(formattedMessage);
            }
            
            logger.debug("Message sent via console protocol: {}", message.getContent());
            return true;
            
        } catch (Exception e) {
            logger.error("Error sending message via console protocol", e);
            return false;
        }
    }
    
    @Override
    public boolean broadcastMessage(Message message) {
        if (!isAvailable()) {
            logger.error("Console protocol is not available");
            return false;
        }
        
        try {
            String formattedMessage = message.getDisplayFormat();
            System.out.println(formattedMessage);
            
            logger.debug("Message broadcast via console protocol: {}", message.getContent());
            return true;
            
        } catch (Exception e) {
            logger.error("Error broadcasting message via console protocol", e);
            return false;
        }
    }
    
    @Override
    public boolean isAvailable() {
        return initialized && System.out != null;
    }
    
    @Override
    public String getProtocolName() {
        return protocolName;
    }
    
    @Override
    public boolean initialize(ProtocolConfig config) {
        try {
            if (config != null) {
                // Extract configuration if needed
                String customName = config.getProperty("protocolName", this.protocolName);
                if (customName != null) {
                    this.protocolName = customName;
                }
            }
            
            this.initialized = true;
            logger.info("Console protocol adapter initialized successfully");
            return true;
            
        } catch (Exception e) {
            logger.error("Failed to initialize console protocol adapter", e);
            return false;
        }
    }
    
    @Override
    public void shutdown() {
        try {
            this.initialized = false;
            logger.info("Console protocol adapter shut down successfully");
        } catch (Exception e) {
            logger.error("Error during console protocol adapter shutdown", e);
        }
    }
    
    /**
     * Print a system message to console
     * @param message The system message to print
     */
    public void printSystemMessage(String message) {
        if (isAvailable()) {
            System.out.println("*** " + message + " ***");
        }
    }
    
    /**
     * Print an error message to console
     * @param message The error message to print
     */
    public void printErrorMessage(String message) {
        if (isAvailable()) {
            System.err.println("ERROR: " + message);
        }
    }
    
    /**
     * Clear the console (attempt to)
     */
    public void clearConsole() {
        if (isAvailable()) {
            // Try to clear console - this works on some systems
            try {
                System.out.print("\033[2J\033[H");
                System.out.flush();
            } catch (Exception e) {
                // Fallback - print empty lines
                for (int i = 0; i < 50; i++) {
                    System.out.println();
                }
            }
        }
    }
}