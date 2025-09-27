package com.chatapp.patterns;

import com.chatapp.models.Message;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * Protocol Manager implementing Adapter Pattern
 * Manages multiple communication protocol adapters and provides a unified interface
 * Demonstrates the Adapter Pattern with protocol switching capabilities
 */
public class ProtocolManager {
    private static final Logger logger = LoggerFactory.getLogger(ProtocolManager.class);
    
    private final Map<String, CommunicationProtocol> protocols;
    private CommunicationProtocol activeProtocol;
    private final List<String> protocolPriority;
    
    /**
     * Constructor to create a new protocol manager
     */
    public ProtocolManager() {
        this.protocols = new HashMap<>();
        this.protocolPriority = new ArrayList<>();
        this.activeProtocol = null;
        
        logger.info("Protocol Manager initialized");
    }
    
    /**
     * Register a new communication protocol
     * @param protocolId Unique identifier for the protocol
     * @param protocol The protocol implementation
     * @return true if registration was successful, false otherwise
     */
    public boolean registerProtocol(String protocolId, CommunicationProtocol protocol) {
        if (protocolId == null || protocol == null) {
            logger.error("Cannot register protocol: protocolId and protocol cannot be null");
            return false;
        }
        
        try {
            protocols.put(protocolId, protocol);
            protocolPriority.add(protocolId);
            
            logger.info("Protocol registered: {} ({})", protocolId, protocol.getProtocolName());
            
            // Set as active if it's the first protocol or if no active protocol is set
            if (activeProtocol == null || !activeProtocol.isAvailable()) {
                return switchToProtocol(protocolId);
            }
            
            return true;
            
        } catch (Exception e) {
            logger.error("Error registering protocol: " + protocolId, e);
            return false;
        }
    }
    
    /**
     * Switch to a specific protocol
     * @param protocolId The protocol ID to switch to
     * @return true if switch was successful, false otherwise
     */
    public boolean switchToProtocol(String protocolId) {
        CommunicationProtocol protocol = protocols.get(protocolId);
        if (protocol == null) {
            logger.error("Protocol not found: {}", protocolId);
            return false;
        }
        
        try {
            // Initialize protocol if not already initialized
            if (!protocol.isAvailable()) {
                ProtocolConfig config = createDefaultConfig(protocolId);
                if (!protocol.initialize(config)) {
                    logger.error("Failed to initialize protocol: {}", protocolId);
                    return false;
                }
            }
            
            // Shutdown previous active protocol if different
            if (activeProtocol != null && activeProtocol != protocol) {
                logger.info("Switching from {} to {}", 
                           activeProtocol.getProtocolName(), protocol.getProtocolName());
            }
            
            this.activeProtocol = protocol;
            logger.info("Active protocol set to: {} ({})", protocolId, protocol.getProtocolName());
            
            return true;
            
        } catch (Exception e) {
            logger.error("Error switching to protocol: " + protocolId, e);
            return false;
        }
    }
    
    /**
     * Send message using the active protocol
     * @param message The message to send
     * @param recipients List of recipients
     * @return true if message was sent successfully, false otherwise
     */
    public boolean sendMessage(Message message, List<String> recipients) {
        if (activeProtocol == null) {
            logger.error("No active protocol available for sending message");
            return tryFallbackProtocol(message, recipients, false);
        }
        
        try {
            boolean success = activeProtocol.sendMessage(message, recipients);
            if (!success) {
                logger.warn("Active protocol failed to send message, trying fallback");
                return tryFallbackProtocol(message, recipients, false);
            }
            
            return true;
            
        } catch (Exception e) {
            logger.error("Error sending message via active protocol", e);
            return tryFallbackProtocol(message, recipients, false);
        }
    }
    
    /**
     * Broadcast message using the active protocol
     * @param message The message to broadcast
     * @return true if broadcast was successful, false otherwise
     */
    public boolean broadcastMessage(Message message) {
        if (activeProtocol == null) {
            logger.error("No active protocol available for broadcasting message");
            return tryFallbackProtocol(message, null, true);
        }
        
        try {
            boolean success = activeProtocol.broadcastMessage(message);
            if (!success) {
                logger.warn("Active protocol failed to broadcast message, trying fallback");
                return tryFallbackProtocol(message, null, true);
            }
            
            return true;
            
        } catch (Exception e) {
            logger.error("Error broadcasting message via active protocol", e);
            return tryFallbackProtocol(message, null, true);
        }
    }
    
    /**
     * Try fallback protocols when active protocol fails
     * @param message The message to send
     * @param recipients List of recipients (null for broadcast)
     * @param isBroadcast true if this is a broadcast, false for regular send
     * @return true if any fallback protocol succeeded, false otherwise
     */
    private boolean tryFallbackProtocol(Message message, List<String> recipients, boolean isBroadcast) {
        logger.info("Attempting fallback protocols");
        
        for (String protocolId : protocolPriority) {
            CommunicationProtocol protocol = protocols.get(protocolId);
            
            if (protocol == activeProtocol) {
                continue; // Skip the failed active protocol
            }
            
            if (protocol != null && protocol.isAvailable()) {
                try {
                    boolean success = isBroadcast ? 
                        protocol.broadcastMessage(message) : 
                        protocol.sendMessage(message, recipients);
                        
                    if (success) {
                        logger.info("Fallback successful using protocol: {}", protocolId);
                        // Optionally switch active protocol to the working one
                        this.activeProtocol = protocol;
                        return true;
                    }
                } catch (Exception e) {
                    logger.warn("Fallback protocol {} also failed", protocolId, e);
                }
            }
        }
        
        logger.error("All protocols failed to send/broadcast message");
        return false;
    }
    
    /**
     * Get the active protocol
     * @return The active protocol or null if none is active
     */
    public CommunicationProtocol getActiveProtocol() {
        return activeProtocol;
    }
    
    /**
     * Get all registered protocol IDs
     * @return Set of protocol IDs
     */
    public Set<String> getRegisteredProtocolIds() {
        return new HashSet<>(protocols.keySet());
    }
    
    /**
     * Get protocol by ID
     * @param protocolId The protocol ID
     * @return The protocol implementation or null if not found
     */
    public CommunicationProtocol getProtocol(String protocolId) {
        return protocols.get(protocolId);
    }
    
    /**
     * Check if any protocol is available
     * @return true if at least one protocol is available, false otherwise
     */
    public boolean hasAvailableProtocol() {
        return protocols.values().stream().anyMatch(CommunicationProtocol::isAvailable);
    }
    
    /**
     * Get status of all registered protocols
     * @return Map of protocol ID to availability status
     */
    public Map<String, Boolean> getProtocolStatus() {
        Map<String, Boolean> status = new HashMap<>();
        for (Map.Entry<String, CommunicationProtocol> entry : protocols.entrySet()) {
            status.put(entry.getKey(), entry.getValue().isAvailable());
        }
        return status;
    }
    
    /**
     * Shutdown all protocols
     */
    public void shutdownAll() {
        logger.info("Shutting down all protocols");
        
        for (Map.Entry<String, CommunicationProtocol> entry : protocols.entrySet()) {
            try {
                entry.getValue().shutdown();
                logger.debug("Protocol shut down: {}", entry.getKey());
            } catch (Exception e) {
                logger.error("Error shutting down protocol: " + entry.getKey(), e);
            }
        }
        
        protocols.clear();
        protocolPriority.clear();
        activeProtocol = null;
        
        logger.info("All protocols shut down");
    }
    
    /**
     * Create default configuration for a protocol
     * @param protocolId The protocol ID
     * @return Default configuration
     */
    private ProtocolConfig createDefaultConfig(String protocolId) {
        ProtocolConfig config = new ProtocolConfig();
        
        // Set common default properties
        config.setProperty("protocolId", protocolId);
        config.setProperty("initialized", true);
        
        // Set protocol-specific defaults
        switch (protocolId.toLowerCase()) {
            case "console":
                config.setProperty("protocolName", "Console Protocol");
                break;
            case "http":
                config.setProperty("protocolName", "HTTP/REST Protocol");
                config.setProperty("baseUrl", "http://localhost:8080/api/chat");
                config.setProperty("timeoutMs", 5000);
                break;
            default:
                config.setProperty("protocolName", "Generic Protocol");
                break;
        }
        
        return config;
    }
}