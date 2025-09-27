package com.chatapp.patterns;

import com.chatapp.models.Message;
import java.util.List;

/**
 * Target interface for communication protocols
 * Part of the Adapter Pattern implementation
 * Defines the standard interface for sending messages regardless of the underlying protocol
 */
public interface CommunicationProtocol {
    
    /**
     * Send a message using this protocol
     * @param message The message to send
     * @param recipients List of recipient identifiers
     * @return true if message was sent successfully, false otherwise
     */
    boolean sendMessage(Message message, List<String> recipients);
    
    /**
     * Send a broadcast message to all connected clients
     * @param message The message to broadcast
     * @return true if broadcast was successful, false otherwise
     */
    boolean broadcastMessage(Message message);
    
    /**
     * Check if the protocol is available and ready to send messages
     * @return true if protocol is ready, false otherwise
     */
    boolean isAvailable();
    
    /**
     * Get the protocol name
     * @return The name/type of this protocol
     */
    String getProtocolName();
    
    /**
     * Initialize the protocol with configuration
     * @param config Configuration parameters specific to this protocol
     * @return true if initialization was successful, false otherwise
     */
    boolean initialize(ProtocolConfig config);
    
    /**
     * Shutdown the protocol and clean up resources
     */
    void shutdown();
}