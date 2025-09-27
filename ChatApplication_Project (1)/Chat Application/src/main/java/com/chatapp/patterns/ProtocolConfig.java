package com.chatapp.patterns;

import java.util.HashMap;
import java.util.Map;

/**
 * Configuration class for communication protocols
 * Used in the Adapter Pattern to configure different protocol implementations
 */
public class ProtocolConfig {
    private final Map<String, Object> properties;
    
    /**
     * Constructor to create a new protocol configuration
     */
    public ProtocolConfig() {
        this.properties = new HashMap<>();
    }
    
    /**
     * Set a configuration property
     * @param key The property key
     * @param value The property value
     * @return This config instance for method chaining
     */
    public ProtocolConfig setProperty(String key, Object value) {
        properties.put(key, value);
        return this;
    }
    
    /**
     * Get a configuration property
     * @param key The property key
     * @return The property value or null if not found
     */
    public Object getProperty(String key) {
        return properties.get(key);
    }
    
    /**
     * Get a configuration property with default value
     * @param key The property key
     * @param defaultValue The default value to return if property not found
     * @return The property value or default value
     */
    @SuppressWarnings("unchecked")
    public <T> T getProperty(String key, T defaultValue) {
        Object value = properties.get(key);
        return value != null ? (T) value : defaultValue;
    }
    
    /**
     * Check if a property exists
     * @param key The property key
     * @return true if property exists, false otherwise
     */
    public boolean hasProperty(String key) {
        return properties.containsKey(key);
    }
    
    /**
     * Remove a property
     * @param key The property key
     * @return The removed value or null if not found
     */
    public Object removeProperty(String key) {
        return properties.remove(key);
    }
    
    /**
     * Get all property keys
     * @return Set of all property keys
     */
    public java.util.Set<String> getPropertyKeys() {
        return new java.util.HashSet<>(properties.keySet());
    }
    
    /**
     * Clear all properties
     */
    public void clear() {
        properties.clear();
    }
    
    /**
     * Check if configuration is empty
     * @return true if no properties are set, false otherwise
     */
    public boolean isEmpty() {
        return properties.isEmpty();
    }
    
    @Override
    public String toString() {
        return "ProtocolConfig{properties=" + properties + "}";
    }
}