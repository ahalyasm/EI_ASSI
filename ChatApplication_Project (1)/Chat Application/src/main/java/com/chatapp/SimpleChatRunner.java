package com.chatapp;

import com.chatapp.models.ChatRoom;
import com.chatapp.models.User;
import com.chatapp.patterns.ChatRoomManager;
import com.chatapp.patterns.ChatObserver;

import java.util.Scanner;

/**
 * Simple Chat Application Runner
 * Demonstrates Singleton, Observer, and basic functionality without external dependencies
 */
public class SimpleChatRunner {
    
    private static Scanner scanner = new Scanner(System.in);
    private static ChatRoomManager chatManager;
    private static User currentUser;
    
    public static void main(String[] args) {
        System.out.println("=== Simple Chat Application ===");
        System.out.println("Demonstrating Design Patterns:");
        System.out.println("- Singleton Pattern (ChatRoomManager)");
        System.out.println("- Observer Pattern (ChatObserver/ChatSubject)");
        System.out.println("=====================================");
        
        // Get singleton instance
        chatManager = ChatRoomManager.getInstance();
        
        // Add a simple console observer
        chatManager.addObserver(new ConsoleObserver());
        
        // Get username
        System.out.print("Enter your username: ");
        String username = scanner.nextLine().trim();
        currentUser = new User(username, "user_" + System.currentTimeMillis());
        
        System.out.println("Welcome " + username + "!");
        System.out.println();
        
        // Main menu loop
        while (true) {
            showMenu();
            String choice = scanner.nextLine().trim();
            
            switch (choice.toLowerCase()) {
                case "1":
                    createRoom();
                    break;
                case "2":
                    joinRoom();
                    break;
                case "3":
                    sendMessage();
                    break;
                case "4":
                    viewHistory();
                    break;
                case "5":
                    listRooms();
                    break;
                case "6":
                    System.out.println("Goodbye!");
                    System.exit(0);
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
            System.out.println();
        }
    }
    
    private static void showMenu() {
        System.out.println("--- Chat Menu ---");
        System.out.println("1. Create Room");
        System.out.println("2. Join Room");
        System.out.println("3. Send Message");
        System.out.println("4. View Message History");
        System.out.println("5. List Rooms");
        System.out.println("6. Exit");
        System.out.print("Enter your choice: ");
    }
    
    private static void createRoom() {
        System.out.print("Enter room ID: ");
        String roomId = scanner.nextLine().trim();
        
        try {
            chatManager.createRoom(roomId, currentUser.getUsername());
            System.out.println("Room '" + roomId + "' created successfully!");
            
            // Automatically join the room
            chatManager.joinRoom(roomId, currentUser);
            System.out.println("You joined room '" + roomId + "'");
        } catch (Exception e) {
            System.out.println("Error creating room: " + e.getMessage());
        }
    }
    
    private static void joinRoom() {
        System.out.print("Enter room ID to join: ");
        String roomId = scanner.nextLine().trim();
        
        ChatRoom room = chatManager.joinRoom(roomId, currentUser);
        if (room != null) {
            System.out.println("Successfully joined room '" + roomId + "'");
        } else {
            System.out.println("Room '" + roomId + "' does not exist.");
        }
    }
    
    private static void sendMessage() {
        System.out.print("Enter room ID: ");
        String roomId = scanner.nextLine().trim();
        
        System.out.print("Enter your message: ");
        String message = scanner.nextLine().trim();
        
        if (message.isEmpty()) {
            System.out.println("Message cannot be empty.");
            return;
        }
        
        chatManager.sendMessage(roomId, currentUser.getUsername(), message);
    }
    
    private static void viewHistory() {
        System.out.print("Enter room ID: ");
        String roomId = scanner.nextLine().trim();
        
        var history = chatManager.getMessageHistory(roomId);
        
        if (history.isEmpty()) {
            System.out.println("No messages in room '" + roomId + "'");
        } else {
            System.out.println("--- Message History for room '" + roomId + "' ---");
            for (var msg : history) {
                System.out.println("[" + msg.getFormattedTime() + "] " + 
                                 msg.getSenderUsername() + ": " + msg.getContent());
            }
        }
    }
    
    private static void listRooms() {
        var roomIds = chatManager.getAllRoomIds();
        
        if (roomIds.isEmpty()) {
            System.out.println("No chat rooms available.");
        } else {
            System.out.println("--- Available Chat Rooms ---");
            for (String roomId : roomIds) {
                ChatRoom room = chatManager.getRoom(roomId);
                if (room != null) {
                    System.out.println("Room: " + roomId + 
                                     " | Users: " + room.getActiveUsers().size());
                }
            }
        }
    }
    
    /**
     * Simple console observer to demonstrate Observer pattern
     */
    private static class ConsoleObserver implements ChatObserver {
        
        @Override
        public void onMessageReceived(String roomId, String message, String senderUsername) {
            System.out.println("\n[NOTIFICATION] New message in room '" + roomId + "' from " + 
                             senderUsername + ": " + message);
        }
        
        @Override
        public void onUserJoined(String roomId, String username) {
            if (!username.equals(currentUser.getUsername())) {
                System.out.println("\n[NOTIFICATION] " + username + " joined room '" + roomId + "'");
            }
        }
        
        @Override
        public void onUserLeft(String roomId, String username) {
            if (!username.equals(currentUser.getUsername())) {
                System.out.println("\n[NOTIFICATION] " + username + " left room '" + roomId + "'");
            }
        }
        
        @Override
        public void onPrivateMessageReceived(String senderUsername, String message) {
            System.out.println("\n[PRIVATE MESSAGE] From " + senderUsername + ": " + message);
        }
    }
}