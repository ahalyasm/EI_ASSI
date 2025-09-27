package com.chatapp.patterns;

import com.chatapp.models.Message;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * HTTP/REST API communication protocol adapter
 * Part of the Adapter Pattern - demonstrates how to adapt HTTP communication
 * to the CommunicationProtocol interface
 * Note: This is a mock implementation for demonstration purposes
 */
public class HttpProtocolAdapter implements CommunicationProtocol {
    private static final Logger logger = LoggerFactory.getLogger(HttpProtocolAdapter.class);
    
    private boolean initialized;
    private String protocolName;
    private String baseUrl;
    private int timeoutMs;
    
    /**
     * Constructor for HTTP protocol adapter
     */
    public HttpProtocolAdapter() {
        this.protocolName = "HTTP/REST Protocol";
        this.initialized = false;
        this.baseUrl = "http://localhost:8080/api/chat";
        this.timeoutMs = 5000;
    }
    
    @Override
    public boolean sendMessage(Message message, List<String> recipients) {
        if (!isAvailable()) {
            logger.error("HTTP protocol is not available");
            return false;
        }
        
        try {
            // Mock HTTP request - in real implementation, would make actual HTTP calls
            logger.info("Simulating HTTP POST to {}/messages", baseUrl);
            logger.info("Message payload: sender={}, content={}, recipients={}", 
                       message.getSenderUsername(), message.getContent(), recipients);
            
            // Simulate network delay
            Thread.sleep(100);
            
            // For demo purposes, always return true
            logger.debug("Message sent via HTTP protocol successfully");
            return true;
            
        } catch (Exception e) {
            logger.error("Error sending message via HTTP protocol", e);
            return false;
        }
    }
    
    @Override
    public boolean broadcastMessage(Message message) {
        if (!isAvailable()) {
            logger.error("HTTP protocol is not available");
            return false;
        }
        
        try {
            // Mock HTTP request for broadcast
            logger.info("Simulating HTTP POST to {}/broadcast", baseUrl);
            logger.info("Broadcast payload: sender={}, content={}", 
                       message.getSenderUsername(), message.getContent());
            
            // Simulate network delay
            Thread.sleep(150);
            
            // For demo purposes, always return true
            logger.debug("Message broadcast via HTTP protocol successfully");
            return true;
            
        } catch (Exception e) {
            logger.error("Error broadcasting message via HTTP protocol", e);
            return false;
        }
    }
    
    @Override
    public boolean isAvailable() {
        // In real implementation, would check network connectivity and server availability
        return initialized && baseUrl != null;
    }
    
    @Override
    public String getProtocolName() {
        return protocolName;
    }
    
    @Override
    public boolean initialize(ProtocolConfig config) {
        try {
            if (config != null) {
                // Extract configuration
                this.baseUrl = config.getProperty("baseUrl", this.baseUrl);
                this.timeoutMs = config.getProperty("timeoutMs", this.timeoutMs);
                
                String customName = config.getProperty("protocolName", this.protocolName);
                if (customName != null) {
                    this.protocolName = customName;
                }
            }
            
            // Mock initialization - in real implementation, would setup HTTP client
            logger.info("Initializing HTTP protocol with baseUrl: {}, timeout: {}ms", baseUrl, timeoutMs);
            
            this.initialized = true;
            logger.info("HTTP protocol adapter initialized successfully");
            return true;
            
        } catch (Exception e) {
            logger.error("Failed to initialize HTTP protocol adapter", e);
            return false;
        }
    }
    
    @Override
    public void shutdown() {
        try {
            // Mock cleanup - in real implementation, would cleanup HTTP client resources
            logger.info("Shutting down HTTP protocol adapter");
            
            this.initialized = false;
            logger.info("HTTP protocol adapter shut down successfully");
            
        } catch (Exception e) {
            logger.error("Error during HTTP protocol adapter shutdown", e);
        }
    }
    
    /**
     * Get the base URL for HTTP requests
     * @return The base URL
     */
    public String getBaseUrl() {
        return baseUrl;
    }
    
    /**
     * Set the base URL for HTTP requests
     * @param baseUrl The base URL to set
     */
    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }
    
    /**
     * Get the timeout in milliseconds
     * @return The timeout value
     */
    public int getTimeoutMs() {
        return timeoutMs;
    }
    
    /**
     * Set the timeout in milliseconds
     * @param timeoutMs The timeout to set
     */
    public void setTimeoutMs(int timeoutMs) {
        this.timeoutMs = timeoutMs;
    }
    
    /**
     * Simulate health check for HTTP endpoint
     * @return true if endpoint is healthy, false otherwise
     */
    public boolean healthCheck() {
        if (!isAvailable()) {
            return false;
        }
        
        try {
            // Mock health check
            logger.info("Simulating HTTP GET to {}/health", baseUrl);
            Thread.sleep(50);
            
            // For demo, randomly return true/false
            boolean isHealthy = Math.random() > 0.1; // 90% success rate
            logger.debug("HTTP health check result: {}", isHealthy);
            
            return isHealthy;
            
        } catch (Exception e) {
            logger.error("Error during HTTP health check", e);
            return false;
        }
    }
}