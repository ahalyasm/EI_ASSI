package com.chatapp;

import com.chatapp.models.User;
import com.chatapp.models.ChatRoom;
import com.chatapp.models.Message;
import com.chatapp.patterns.ChatRoomManager;
import com.chatapp.utils.InputValidator;
import com.chatapp.utils.ChatApplicationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Unit tests for the Chat Application
 * Demonstrates testing of design patterns and core functionality
 */
public class ChatApplicationTest {
    
    private ChatRoomManager chatRoomManager;
    private User testUser1;
    private User testUser2;
    
    @BeforeEach
    void setUp() {
        // Get fresh singleton instance for each test
        chatRoomManager = ChatRoomManager.getInstance();
        
        // Create test users
        testUser1 = new User("alice", "user-1");
        testUser2 = new User("bob", "user-2");
    }
    
    @AfterEach
    void tearDown() {
        // Clean up any test data if needed
        // Note: Since ChatRoomManager is a singleton, state persists between tests
    }
    
    // ===============================
    // Singleton Pattern Tests
    // ===============================
    
    @Test
    @DisplayName("ChatRoomManager should implement Singleton pattern correctly")
    void testSingletonPattern() {
        ChatRoomManager instance1 = ChatRoomManager.getInstance();
        ChatRoomManager instance2 = ChatRoomManager.getInstance();
        
        assertNotNull(instance1, "Singleton instance should not be null");
        assertNotNull(instance2, "Second instance should not be null");
        assertSame(instance1, instance2, "Both instances should be the same object");
    }
    
    // ===============================
    // User Model Tests
    // ===============================
    
    @Test
    @DisplayName("User creation should work correctly")
    void testUserCreation() {
        assertEquals("alice", testUser1.getUsername(), "Username should match");
        assertEquals("user-1", testUser1.getUserId(), "User ID should match");
        assertTrue(testUser1.isOnline(), "New user should be online by default");
        assertFalse(testUser1.isInRoom(), "New user should not be in any room");
        assertNotNull(testUser1.getJoinedAt(), "Join timestamp should be set");
    }
    
    @Test
    @DisplayName("User equality should be based on username and ID")
    void testUserEquality() {
        User sameUser = new User("alice", "user-1");
        User differentUser = new User("charlie", "user-3");
        
        assertEquals(testUser1, sameUser, "Users with same username and ID should be equal");
        assertNotEquals(testUser1, differentUser, "Users with different details should not be equal");
        assertEquals(testUser1.hashCode(), sameUser.hashCode(), "Equal users should have same hash code");
    }
    
    @Test
    @DisplayName("User should handle null username gracefully")
    void testUserWithNullUsername() {
        assertThrows(IllegalArgumentException.class, () -> {
            new User(null, "user-id");
        }, "Should throw exception for null username");
    }
    
    @Test
    @DisplayName("User should handle empty username gracefully")
    void testUserWithEmptyUsername() {
        assertThrows(IllegalArgumentException.class, () -> {
            new User("", "user-id");
        }, "Should throw exception for empty username");
        
        assertThrows(IllegalArgumentException.class, () -> {
            new User("   ", "user-id");
        }, "Should throw exception for whitespace-only username");
    }
    
    // ===============================
    // Message Model Tests
    // ===============================
    
    @Test
    @DisplayName("Message creation should work correctly")
    void testMessageCreation() {
        LocalDateTime now = LocalDateTime.now();
        Message message = new Message("alice", "Hello World!", now);
        
        assertEquals("alice", message.getSenderUsername(), "Sender should match");
        assertEquals("Hello World!", message.getContent(), "Content should match");
        assertEquals(now, message.getTimestamp(), "Timestamp should match");
        assertEquals(Message.MessageType.PUBLIC, message.getType(), "Default type should be PUBLIC");
        assertNotNull(message.getMessageId(), "Message ID should be generated");
        assertFalse(message.isSystemMessage(), "Regular message should not be system message");
        assertFalse(message.isPrivateMessage(), "Regular message should not be private message");
    }
    
    @Test
    @DisplayName("Message should handle different types correctly")
    void testMessageTypes() {
        LocalDateTime now = LocalDateTime.now();
        
        Message publicMessage = new Message("alice", "Public message", now, Message.MessageType.PUBLIC);
        Message privateMessage = new Message("alice", "Private message", now, Message.MessageType.PRIVATE);
        Message systemMessage = Message.systemMessage("System announcement");
        Message joinMessage = Message.joinMessage("alice");
        
        assertEquals(Message.MessageType.PUBLIC, publicMessage.getType());
        assertEquals(Message.MessageType.PRIVATE, privateMessage.getType());
        assertEquals(Message.MessageType.SYSTEM, systemMessage.getType());
        assertEquals(Message.MessageType.JOIN, joinMessage.getType());
        
        assertFalse(publicMessage.isSystemMessage());
        assertTrue(privateMessage.isPrivateMessage());
        assertTrue(systemMessage.isSystemMessage());
        assertTrue(joinMessage.isSystemMessage());
    }
    
    @Test
    @DisplayName("Message should reject null or empty content")
    void testMessageValidation() {
        LocalDateTime now = LocalDateTime.now();
        
        assertThrows(IllegalArgumentException.class, () -> {
            new Message("alice", null, now);
        }, "Should throw exception for null content");
        
        assertThrows(IllegalArgumentException.class, () -> {
            new Message("alice", "", now);
        }, "Should throw exception for empty content");
        
        assertThrows(IllegalArgumentException.class, () -> {
            new Message("alice", "   ", now);
        }, "Should throw exception for whitespace-only content");
    }
    
    // ===============================
    // ChatRoom Model Tests
    // ===============================
    
    @Test
    @DisplayName("ChatRoom creation should work correctly")
    void testChatRoomCreation() {
        ChatRoom room = new ChatRoom("TestRoom", "alice");
        
        assertEquals("TestRoom", room.getRoomId(), "Room ID should match");
        assertEquals("alice", room.getCreatorUsername(), "Creator should match");
        assertEquals(ChatRoom.RoomStatus.ACTIVE, room.getStatus(), "New room should be active");
        assertTrue(room.isEmpty(), "New room should be empty");
        assertTrue(room.isActive(), "New room should be active");
        assertNotNull(room.getCreatedAt(), "Creation timestamp should be set");
    }
    
    @Test
    @DisplayName("ChatRoom should manage users correctly")
    void testChatRoomUserManagement() {
        ChatRoom room = new ChatRoom("TestRoom", "alice");
        
        // Add users
        assertTrue(room.addUser(testUser1), "Should successfully add first user");
        assertTrue(room.addUser(testUser2), "Should successfully add second user");
        assertFalse(room.addUser(testUser1), "Should not add same user twice");
        
        assertEquals(2, room.getUserCount(), "Room should have 2 users");
        assertFalse(room.isEmpty(), "Room should not be empty");
        assertTrue(room.hasUser("alice"), "Room should contain alice");
        assertTrue(room.hasUser("bob"), "Room should contain bob");
        
        // Remove users
        User removedUser = room.removeUser("alice");
        assertNotNull(removedUser, "Should return removed user");
        assertEquals("alice", removedUser.getUsername(), "Removed user should be alice");
        assertFalse(room.hasUser("alice"), "Room should no longer contain alice");
        assertEquals(1, room.getUserCount(), "Room should have 1 user after removal");
        
        // Remove last user
        room.removeUser("bob");
        assertTrue(room.isEmpty(), "Room should be empty after removing all users");
        assertEquals(ChatRoom.RoomStatus.INACTIVE, room.getStatus(), "Room should be inactive when empty");
    }
    
    @Test
    @DisplayName("ChatRoom should handle null inputs gracefully")
    void testChatRoomNullHandling() {
        ChatRoom room = new ChatRoom("TestRoom", "alice");
        
        assertThrows(IllegalArgumentException.class, () -> {
            room.addUser(null);
        }, "Should throw exception when adding null user");
        
        assertNull(room.removeUser(null), "Should return null when removing null username");
        assertEquals(0, room.getUserCount(), "User count should remain unchanged");
    }
    
    // ===============================
    // Input Validation Tests
    // ===============================
    
    @Test
    @DisplayName("Username validation should work correctly")
    void testUsernameValidation() {
        // Valid usernames
        assertTrue(InputValidator.validateUsername("alice").isValid());
        assertTrue(InputValidator.validateUsername("user123").isValid());
        assertTrue(InputValidator.validateUsername("test_user").isValid());
        assertTrue(InputValidator.validateUsername("user-name").isValid());
        
        // Invalid usernames
        assertFalse(InputValidator.validateUsername(null).isValid());
        assertFalse(InputValidator.validateUsername("").isValid());
        assertFalse(InputValidator.validateUsername("ab").isValid()); // too short
        assertFalse(InputValidator.validateUsername("a".repeat(25)).isValid()); // too long
        assertFalse(InputValidator.validateUsername("user@name").isValid()); // invalid character
        assertFalse(InputValidator.validateUsername("admin").isValid()); // reserved word
    }
    
    @Test
    @DisplayName("Room ID validation should work correctly")
    void testRoomIdValidation() {
        // Valid room IDs
        assertTrue(InputValidator.validateRoomId("Room1").isValid());
        assertTrue(InputValidator.validateRoomId("test_room").isValid());
        assertTrue(InputValidator.validateRoomId("room-123").isValid());
        
        // Invalid room IDs
        assertFalse(InputValidator.validateRoomId(null).isValid());
        assertFalse(InputValidator.validateRoomId("").isValid());
        assertFalse(InputValidator.validateRoomId("a".repeat(35)).isValid()); // too long
        assertFalse(InputValidator.validateRoomId("room with spaces").isValid()); // invalid character
        assertFalse(InputValidator.validateRoomId("system").isValid()); // reserved word
    }
    
    @Test
    @DisplayName("Input message validation should work correctly")
    void testInputMessageValidation() {
        // Valid messages
        assertTrue(InputValidator.validateMessage("Hello").isValid());
        assertTrue(InputValidator.validateMessage("This is a longer message with multiple words.").isValid());
        
        // Invalid messages
        assertFalse(InputValidator.validateMessage(null).isValid());
        assertFalse(InputValidator.validateMessage("").isValid());
        assertFalse(InputValidator.validateMessage("   ").isValid());
        assertFalse(InputValidator.validateMessage("x".repeat(1001)).isValid()); // too long
    }
    
    @Test
    @DisplayName("Input sanitization should work correctly")
    void testInputSanitization() {
        assertEquals("hello", InputValidator.sanitizeInput("  hello  "));
        assertEquals("test message", InputValidator.sanitizeInput("test message"));
        assertEquals("no  tabs", InputValidator.sanitizeInput("no\t\t\ttabs"));
        assertEquals("", InputValidator.sanitizeInput(null));
        assertEquals("clean text", InputValidator.sanitizeInput("clean\u0001\u0002text"));
    }
    
    // ===============================
    // ChatRoomManager Tests
    // ===============================
    
    @Test
    @DisplayName("ChatRoomManager should create rooms correctly")
    void testRoomCreation() {
        String roomId = "TestRoom_" + System.currentTimeMillis(); // Unique room ID
        
        ChatRoom room = chatRoomManager.createRoom(roomId, "alice");
        
        assertNotNull(room, "Created room should not be null");
        assertEquals(roomId, room.getRoomId(), "Room ID should match");
        assertEquals("alice", room.getCreatorUsername(), "Creator should match");
        
        // Verify room is in manager
        ChatRoom retrievedRoom = chatRoomManager.getRoom(roomId);
        assertNotNull(retrievedRoom, "Should be able to retrieve created room");
        assertEquals(room, retrievedRoom, "Retrieved room should be the same as created room");
    }
    
    @Test
    @DisplayName("ChatRoomManager should prevent duplicate room creation")
    void testDuplicateRoomCreation() {
        String roomId = "DuplicateTest_" + System.currentTimeMillis();
        
        // Create first room
        chatRoomManager.createRoom(roomId, "alice");
        
        // Attempt to create duplicate
        assertThrows(IllegalArgumentException.class, () -> {
            chatRoomManager.createRoom(roomId, "bob");
        }, "Should throw exception when creating duplicate room");
    }
    
    @Test
    @DisplayName("ChatRoomManager should handle user joining correctly")
    void testUserJoining() {
        String roomId = "JoinTest_" + System.currentTimeMillis();
        
        // Create room
        chatRoomManager.createRoom(roomId, "alice");
        
        // Join room
        ChatRoom room = chatRoomManager.joinRoom(roomId, testUser1);
        
        assertNotNull(room, "Join should return room object");
        assertTrue(room.hasUser("alice"), "Room should contain the user");
        assertEquals(roomId, testUser1.getCurrentRoomId(), "User should be assigned to room");
    }
    
    @Test
    @DisplayName("ChatRoomManager should handle message sending")
    void testMessageSending() {
        String roomId = "MessageTest_" + System.currentTimeMillis();
        
        // Create and join room
        chatRoomManager.createRoom(roomId, "alice");
        chatRoomManager.joinRoom(roomId, testUser1);
        
        // Send message
        chatRoomManager.sendMessage(roomId, "alice", "Test message");
        
        // Verify message history
        List<Message> history = chatRoomManager.getMessageHistory(roomId);
        assertFalse(history.isEmpty(), "Message history should not be empty");
        
        // Find our test message (may include join messages)
        boolean messageFound = history.stream()
            .anyMatch(msg -> "Test message".equals(msg.getContent()) && 
                           "alice".equals(msg.getSenderUsername()));
        
        assertTrue(messageFound, "Test message should be found in history");
    }
    
    // ===============================
    // Error Handling Tests
    // ===============================
    
    @Test
    @DisplayName("ChatApplicationException should work correctly")
    void testChatApplicationException() {
        ChatApplicationException exception = new ChatApplicationException(
            ChatApplicationException.ErrorCode.USER_NOT_FOUND,
            "Test user not found",
            "Test context"
        );
        
        assertEquals(ChatApplicationException.ErrorCode.USER_NOT_FOUND, exception.getErrorCode());
        assertEquals("Test user not found", exception.getMessage());
        assertEquals("Test context", exception.getContext());
        assertTrue(exception.isUserError());
        assertFalse(exception.isRoomError());
        
        String formatted = exception.getFormattedMessage();
        assertTrue(formatted.contains("USER_001"), "Formatted message should contain error code");
        assertTrue(formatted.contains("Test user not found"), "Formatted message should contain message");
        assertTrue(formatted.contains("Test context"), "Formatted message should contain context");
    }
    
    // ===============================
    // Integration Tests
    // ===============================
    
    @Test
    @DisplayName("End-to-end chat flow should work")
    void testEndToEndChatFlow() {
        String roomId = "E2ETest_" + System.currentTimeMillis();
        
        // Step 1: Create room
        ChatRoom room = chatRoomManager.createRoom(roomId, testUser1.getUsername());
        assertNotNull(room, "Room should be created");
        
        // Step 2: Users join room
        ChatRoom joinedRoom1 = chatRoomManager.joinRoom(roomId, testUser1);
        ChatRoom joinedRoom2 = chatRoomManager.joinRoom(roomId, testUser2);
        
        assertNotNull(joinedRoom1, "First user should join successfully");
        assertNotNull(joinedRoom2, "Second user should join successfully");
        assertEquals(2, room.getUserCount(), "Room should have 2 users");
        
        // Step 3: Send messages
        chatRoomManager.sendMessage(roomId, testUser1.getUsername(), "Hello from Alice!");
        chatRoomManager.sendMessage(roomId, testUser2.getUsername(), "Hi Alice, this is Bob!");
        
        // Step 4: Verify message history
        List<Message> history = chatRoomManager.getMessageHistory(roomId);
        assertFalse(history.isEmpty(), "Should have message history");
        
        long aliceMessages = history.stream()
            .filter(msg -> testUser1.getUsername().equals(msg.getSenderUsername()))
            .count();
        long bobMessages = history.stream()
            .filter(msg -> testUser2.getUsername().equals(msg.getSenderUsername()))
            .count();
        
        assertTrue(aliceMessages > 0, "Should have messages from Alice");
        assertTrue(bobMessages > 0, "Should have messages from Bob");
        
        // Step 5: Users leave room
        chatRoomManager.leaveRoom(roomId, testUser1.getUsername());
        chatRoomManager.leaveRoom(roomId, testUser2.getUsername());
        
        assertTrue(room.isEmpty(), "Room should be empty after all users leave");
    }
}