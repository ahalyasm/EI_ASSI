package com.chatapp;

import com.chatapp.models.ChatRoom;
import com.chatapp.models.User;
import com.chatapp.patterns.*;
import com.chatapp.services.ChatService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Scanner;
import java.util.Set;

/**
 * Main Chat Application Console Interface
 * Demonstrates all design patterns: Singleton, Observer, Adapter
 * Provides an interactive console-based chat experience
 */
public class ChatApplication {
    private static final Logger logger = LoggerFactory.getLogger(ChatApplication.class);
    
    private final Scanner scanner;
    private final ChatService chatService;
    private final ProtocolManager protocolManager;
    private boolean running;
    
    /**
     * Constructor for ChatApplication
     */
    public ChatApplication() {
        this.scanner = new Scanner(System.in);
        this.protocolManager = setupProtocolManager();
        this.chatService = new ChatService(protocolManager);
        this.running = false;
        
        logger.info("Chat Application initialized");
    }
    
    /**
     * Setup and configure protocol manager with available adapters
     * @return Configured protocol manager
     */
    private ProtocolManager setupProtocolManager() {
        ProtocolManager manager = new ProtocolManager();
        
        // Register console protocol (primary for console application)
        ConsoleProtocolAdapter consoleAdapter = new ConsoleProtocolAdapter();
        manager.registerProtocol("console", consoleAdapter);
        
        // Register HTTP protocol (for demonstration of adapter pattern)
        HttpProtocolAdapter httpAdapter = new HttpProtocolAdapter();
        manager.registerProtocol("http", httpAdapter);
        
        // Set console as active protocol
        manager.switchToProtocol("console");
        
        logger.info("Protocol manager setup complete");
        return manager;
    }
    
    /**
     * Start the chat application
     */
    public void start() {
        displayWelcomeMessage();
        this.running = true;
        
        // Main application loop
        while (running) {
            try {
                if (!chatService.isLoggedIn()) {
                    handleLoginFlow();
                } else if (!chatService.isInRoom()) {
                    handleRoomSelectionFlow();
                } else {
                    handleChatFlow();
                }
            } catch (Exception e) {
                logger.error("Unexpected error in main loop", e);
                System.out.println("An unexpected error occurred. Please try again.");
            }
        }
        
        shutdown();
    }
    
    /**
     * Display welcome message and instructions
     */
    private void displayWelcomeMessage() {
        System.out.println("=" .repeat(60));
        System.out.println("    WELCOME TO REAL-TIME CHAT APPLICATION");
        System.out.println("=" .repeat(60));
        System.out.println("Features:");
        System.out.println("- Create and join chat rooms");
        System.out.println("- Send public messages in rooms");
        System.out.println("- Send private messages to users");
        System.out.println("- View message history");
        System.out.println("- Real-time notifications using Observer Pattern");
        System.out.println("- Multiple communication protocols via Adapter Pattern");
        System.out.println("- Singleton ChatRoomManager for centralized room management");
        System.out.println("=" .repeat(60));
        System.out.println();
    }
    
    /**
     * Handle user login flow
     */
    private void handleLoginFlow() {
        System.out.println("=== LOGIN ===");
        System.out.println("Commands: 'exit' to quit");
        System.out.print("Enter your username: ");
        
        String input = scanner.nextLine().trim();
        
        if ("exit".equalsIgnoreCase(input)) {
            this.running = false;
            return;
        }
        
        if (input.isEmpty()) {
            System.out.println("Username cannot be empty. Please try again.");
            return;
        }
        
        if (chatService.loginUser(input)) {
            System.out.println("Login successful! Welcome, " + input + "!");
            System.out.println();
        } else {
            System.out.println("Login failed. Username might already be taken.");
        }
    }
    
    /**
     * Handle room selection flow
     */
    private void handleRoomSelectionFlow() {
        User currentUser = chatService.getCurrentUser();
        System.out.println("=== ROOM SELECTION ===");
        System.out.println("Logged in as: " + currentUser.getUsername());
        System.out.println();
        
        // Display available rooms
        Set<String> availableRooms = chatService.getAvailableRooms();
        if (!availableRooms.isEmpty()) {
            System.out.println("Available rooms:");
            for (String roomId : availableRooms) {
                ChatRoom room = ChatRoomManager.getInstance().getRoom(roomId);
                if (room != null) {
                    System.out.println("  - " + room.getRoomInfo());
                }
            }
            System.out.println();
        }
        
        System.out.println("Commands:");
        System.out.println("  'create <roomId>' - Create a new room");
        System.out.println("  'join <roomId>' - Join an existing room");
        System.out.println("  'list' - List available rooms");
        System.out.println("  'logout' - Logout");
        System.out.println("  'exit' - Exit application");
        System.out.print("Enter command: ");
        
        String input = scanner.nextLine().trim();
        String[] parts = input.split("\\s+", 2);
        String command = parts[0].toLowerCase();
        
        switch (command) {
            case "create":
                if (parts.length < 2) {
                    System.out.println("Usage: create <roomId>");
                } else {
                    handleCreateRoom(parts[1]);
                }
                break;
                
            case "join":
                if (parts.length < 2) {
                    System.out.println("Usage: join <roomId>");
                } else {
                    handleJoinRoom(parts[1]);
                }
                break;
                
            case "list":
                // Will be displayed in next iteration
                System.out.println("Refreshing room list...");
                break;
                
            case "logout":
                chatService.logoutUser();
                System.out.println("Logged out successfully.");
                break;
                
            case "exit":
                this.running = false;
                break;
                
            default:
                System.out.println("Unknown command. Please try again.");
                break;
        }
        
        System.out.println();
    }
    
    /**
     * Handle chat flow when user is in a room
     */
    private void handleChatFlow() {
        ChatRoom currentRoom = chatService.getCurrentRoom();
        User currentUser = chatService.getCurrentUser();
        
        System.out.println("=== CHAT ROOM: " + currentRoom.getRoomId() + " ===");
        System.out.println("User: " + currentUser.getUsername());
        System.out.println(currentRoom.getFormattedUserList());
        System.out.println();
        System.out.println("Commands:");
        System.out.println("  '<message>' - Send public message");
        System.out.println("  '/pm <username> <message>' - Send private message");
        System.out.println("  '/users' - Show active users");
        System.out.println("  '/leave' - Leave room");
        System.out.println("  '/exit' - Exit application");
        System.out.println("  '/help' - Show this help");
        System.out.println("-" .repeat(50));
        System.out.print("Chat> ");
        
        String input = scanner.nextLine().trim();
        
        if (input.isEmpty()) {
            return;
        }
        
        if (input.startsWith("/")) {
            handleChatCommand(input);
        } else {
            // Regular message
            if (chatService.sendMessage(input)) {
                // Message sent successfully - will be displayed via observer pattern
            } else {
                System.out.println("Failed to send message. Please try again.");
            }
        }
        
        System.out.println();
    }
    
    /**
     * Handle chat commands (starting with /)
     * @param command The command to handle
     */
    private void handleChatCommand(String command) {
        String[] parts = command.substring(1).split("\\s+", 3); // Remove leading /
        String cmd = parts[0].toLowerCase();
        
        switch (cmd) {
            case "pm":
                if (parts.length < 3) {
                    System.out.println("Usage: /pm <username> <message>");
                } else {
                    handlePrivateMessage(parts[1], parts[2]);
                }
                break;
                
            case "users":
                displayActiveUsers();
                break;
                
            case "leave":
                if (chatService.leaveRoom()) {
                    System.out.println("Left the room successfully.");
                } else {
                    System.out.println("Failed to leave room.");
                }
                break;
                
            case "exit":
                this.running = false;
                break;
                
            case "help":
                displayChatHelp();
                break;
                
            case "protocol":
                handleProtocolCommand(parts);
                break;
                
            default:
                System.out.println("Unknown command: /" + cmd);
                System.out.println("Type '/help' for available commands.");
                break;
        }
    }
    
    /**
     * Handle creating a new room
     * @param roomId The room ID to create
     */
    private void handleCreateRoom(String roomId) {
        if (chatService.createRoom(roomId)) {
            System.out.println("Room '" + roomId + "' created successfully!");
            // Automatically join the created room
            if (chatService.joinRoom(roomId)) {
                System.out.println("Joined room '" + roomId + "'");
            }
        } else {
            System.out.println("Failed to create room '" + roomId + "'. Room might already exist.");
        }
    }
    
    /**
     * Handle joining an existing room
     * @param roomId The room ID to join
     */
    private void handleJoinRoom(String roomId) {
        if (chatService.joinRoom(roomId)) {
            System.out.println("Joined room '" + roomId + "' successfully!");
        } else {
            System.out.println("Failed to join room '" + roomId + "'. Room might not exist.");
        }
    }
    
    /**
     * Handle sending private message
     * @param targetUsername The recipient username
     * @param message The message content
     */
    private void handlePrivateMessage(String targetUsername, String message) {
        if (chatService.sendPrivateMessage(targetUsername, message)) {
            System.out.println("Private message sent to " + targetUsername);
        } else {
            System.out.println("Failed to send private message to " + targetUsername + ". User might not exist.");
        }
    }
    
    /**
     * Display active users in current room
     */
    private void displayActiveUsers() {
        ChatRoom currentRoom = chatService.getCurrentRoom();
        if (currentRoom != null) {
            System.out.println("=== ACTIVE USERS ===");
            System.out.println(currentRoom.getFormattedUserList());
            System.out.println("Total users: " + currentRoom.getUserCount());
        }
    }
    
    /**
     * Display chat help
     */
    private void displayChatHelp() {
        System.out.println("=== CHAT COMMANDS ===");
        System.out.println("  <message>                 - Send public message to room");
        System.out.println("  /pm <username> <message>  - Send private message to user");
        System.out.println("  /users                    - Show active users in room");
        System.out.println("  /leave                    - Leave current room");
        System.out.println("  /protocol <command>       - Protocol management commands");
        System.out.println("  /exit                     - Exit application");
        System.out.println("  /help                     - Show this help");
    }
    
    /**
     * Handle protocol management commands (demonstrating adapter pattern)
     * @param parts Command parts
     */
    private void handleProtocolCommand(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Available protocol commands:");
            System.out.println("  /protocol status   - Show protocol status");
            System.out.println("  /protocol switch <protocol> - Switch to protocol (console/http)");
            return;
        }
        
        String subCommand = parts[1].toLowerCase();
        
        switch (subCommand) {
            case "status":
                System.out.println("=== PROTOCOL STATUS ===");
                System.out.println("Active: " + protocolManager.getActiveProtocol().getProtocolName());
                protocolManager.getProtocolStatus().forEach((id, available) ->
                    System.out.println("  " + id + ": " + (available ? "Available" : "Unavailable"))
                );
                break;
                
            case "switch":
                if (parts.length < 3) {
                    System.out.println("Usage: /protocol switch <protocol>");
                } else {
                    String protocolId = parts[2].toLowerCase();
                    if (protocolManager.switchToProtocol(protocolId)) {
                        System.out.println("Switched to protocol: " + protocolId);
                    } else {
                        System.out.println("Failed to switch to protocol: " + protocolId);
                    }
                }
                break;
                
            default:
                System.out.println("Unknown protocol command: " + subCommand);
                break;
        }
    }
    
    /**
     * Shutdown the application
     */
    private void shutdown() {
        System.out.println("Shutting down chat application...");
        
        try {
            chatService.shutdown();
            protocolManager.shutdownAll();
            scanner.close();
            
            System.out.println("Chat application shut down successfully.");
            
        } catch (Exception e) {
            logger.error("Error during application shutdown", e);
            System.out.println("Application shut down with errors. Check logs.");
        }
    }
    
    /**
     * Main method to start the chat application
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        try {
            ChatApplication app = new ChatApplication();
            app.start();
            
        } catch (Exception e) {
            System.err.println("Fatal error starting chat application: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}