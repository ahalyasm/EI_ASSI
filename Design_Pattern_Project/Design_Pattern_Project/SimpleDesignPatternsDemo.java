package com.designpatterns.demo;

import java.math.BigDecimal;
import java.util.*;

/**
 * Simple Design Patterns Demo - Standalone version without external dependencies
 * This demonstrates 6 design patterns with minimal complexity for easy compilation.
 */
public class SimpleDesignPatternsDemo {
    
    private Scanner scanner;
    private boolean running;
    
    // Observer Pattern
    interface Observer {
        void update(String message);
    }
    
    static class SimpleObserver implements Observer {
        private String name;
        public SimpleObserver(String name) { this.name = name; }
        public void update(String message) {
            System.out.println("  [" + name + "] Received: " + message);
        }
    }
    
    static class EventManager {
        private List<Observer> observers = new ArrayList<>();
        
        public void addObserver(Observer observer) {
            observers.add(observer);
        }
        
        public void notifyObservers(String message) {
            for (Observer observer : observers) {
                observer.update(message);
            }
        }
    }
    
    // Strategy Pattern
    interface PaymentStrategy {
        String processPayment(BigDecimal amount);
    }
    
    static class CreditCardPayment implements PaymentStrategy {
        public String processPayment(BigDecimal amount) {
            return "Processed Rs " + amount + " via Credit Card - Transaction ID: CC" + System.currentTimeMillis();
        }
    }
    
    static class PayPalPayment implements PaymentStrategy {
        public String processPayment(BigDecimal amount) {
            return "Processed Rs " + amount + " via PayPal - Transaction ID: PP" + System.currentTimeMillis();
        }
    }
    
    static class PaymentProcessor {
        private PaymentStrategy strategy;
        
        public void setStrategy(PaymentStrategy strategy) {
            this.strategy = strategy;
        }
        
        public String pay(BigDecimal amount) {
            if (strategy == null) return "No payment method selected";
            return strategy.processPayment(amount);
        }
    }
    
    // Singleton Pattern
    static class Configuration {
        private static Configuration instance;
        private Map<String, String> properties = new HashMap<>();
        
        private Configuration() {}
        
        public static Configuration getInstance() {
            if (instance == null) {
                synchronized(Configuration.class) {
                    if (instance == null) {
                        instance = new Configuration();
                    }
                }
            }
            return instance;
        }
        
        public void setProperty(String key, String value) {
            properties.put(key, value);
        }
        
        public String getProperty(String key) {
            return properties.get(key);
        }
        
        public Map<String, String> getAllProperties() {
            return new HashMap<>(properties);
        }
    }
    
    // Factory Pattern
    abstract static class Vehicle {
        protected String type, brand, model;
        
        public Vehicle(String type, String brand, String model) {
            this.type = type;
            this.brand = brand;
            this.model = model;
        }
        
        public abstract void start();
        public String getInfo() { return type + ": " + brand + " " + model; }
    }
    
    static class Car extends Vehicle {
        public Car(String brand, String model) {
            super("Car", brand, model);
        }
        public void start() {
            System.out.println("  " + getInfo() + " - Engine started smoothly");
        }
    }
    
    static class Motorcycle extends Vehicle {
        public Motorcycle(String brand, String model) {
            super("Motorcycle", brand, model);
        }
        public void start() {
            System.out.println("  " + getInfo() + " - Engine roaring to life!");
        }
    }
    
    static class VehicleFactory {
        public static Vehicle createVehicle(String type, String brand, String model) {
            switch (type.toLowerCase()) {
                case "car":
                    return new Car(brand, model);
                case "motorcycle":
                    return new Motorcycle(brand, model);
                default:
                    throw new IllegalArgumentException("Unknown vehicle type: " + type);
            }
        }
    }
    
    // Adapter Pattern
    static class LegacyPrinter {
        public void printOldFormat(String text) {
            System.out.println("  LEGACY: " + text.toUpperCase());
        }
    }
    
    interface ModernPrinter {
        void print(String text);
    }
    
    static class PrinterAdapter implements ModernPrinter {
        private LegacyPrinter legacyPrinter;
        
        public PrinterAdapter(LegacyPrinter legacyPrinter) {
            this.legacyPrinter = legacyPrinter;
        }
        
        public void print(String text) {
            legacyPrinter.printOldFormat(text);
        }
    }
    
    // Decorator Pattern
    interface Coffee {
        String getDescription();
        BigDecimal getCost();
    }
    
    static class BasicCoffee implements Coffee {
        public String getDescription() { return "Basic Coffee"; }
        public BigDecimal getCost() { return new BigDecimal("2.00"); }
    }
    
    abstract static class CoffeeDecorator implements Coffee {
        protected Coffee coffee;
        public CoffeeDecorator(Coffee coffee) { this.coffee = coffee; }
    }
    
    static class MilkDecorator extends CoffeeDecorator {
        public MilkDecorator(Coffee coffee) { super(coffee); }
        public String getDescription() { return coffee.getDescription() + " + Milk"; }
        public BigDecimal getCost() { return coffee.getCost().add(new BigDecimal("0.50")); }
    }
    
    static class SugarDecorator extends CoffeeDecorator {
        public SugarDecorator(Coffee coffee) { super(coffee); }
        public String getDescription() { return coffee.getDescription() + " + Sugar"; }
        public BigDecimal getCost() { return coffee.getCost().add(new BigDecimal("0.25")); }
    }
    
    public SimpleDesignPatternsDemo() {
        scanner = new Scanner(System.in);
        running = true;
    }
    
    public void run() {
        showWelcome();
        
        while (running) {
            showMenu();
            int choice = getChoice();
            processChoice(choice);
            
            if (running) {
                System.out.println("\n Press Enter to continue...");
                scanner.nextLine();
            }
        }
        
        System.out.println("Thank you for exploring Design Patterns!");
        scanner.close();
    }
    
    private void showWelcome() {
        System.out.println("=".repeat(50));
        System.out.println("    SIMPLE DESIGN PATTERNS DEMO");
        System.out.println("=".repeat(50));
        System.out.println("Demonstrating 6 Design Patterns:");
        System.out.println("1. Observer    2. Strategy    3. Singleton");
        System.out.println("4. Factory     5. Adapter     6. Decorator");
        System.out.println("=".repeat(50));
    }
    
    private void showMenu() {
        System.out.println("\n*** MAIN MENU ***");
        System.out.println("1. Observer Pattern Demo");
        System.out.println("2. Strategy Pattern Demo");
        System.out.println("3. Singleton Pattern Demo");
        System.out.println("4. Factory Pattern Demo");
        System.out.println("5. Adapter Pattern Demo");
        System.out.println("6. Decorator Pattern Demo");
        System.out.println("0. Exit");
        System.out.print("\nEnter choice (0-6): ");
    }
    
    private int getChoice() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
    
    private void processChoice(int choice) {
        switch (choice) {
            case 1: demoObserver(); break;
            case 2: demoStrategy(); break;
            case 3: demoSingleton(); break;
            case 4: demoFactory(); break;
            case 5: demoAdapter(); break;
            case 6: demoDecorator(); break;
            case 0: running = false; break;
            default: System.out.println("Invalid choice! Please enter 0-6.");
        }
    }
    
    private void demoObserver() {
        System.out.println("\n=== OBSERVER PATTERN DEMO ===");
        
        EventManager eventManager = new EventManager();
        eventManager.addObserver(new SimpleObserver("EmailService"));
        eventManager.addObserver(new SimpleObserver("SMSService"));
        eventManager.addObserver(new SimpleObserver("LogService"));
        
        System.out.println("Broadcasting: User logged in");
        eventManager.notifyObservers("User 'admin' logged in successfully");
        
        System.out.println("\nBroadcasting: System warning");
        eventManager.notifyObservers("High CPU usage detected: 85%");
    }
    
    private void demoStrategy() {
        System.out.println("\n=== STRATEGY PATTERN DEMO ===");
        
        PaymentProcessor processor = new PaymentProcessor();
        BigDecimal amount = new BigDecimal("99.99");
        
        System.out.println("Payment amount: Rs " + amount);
        
        System.out.println("\nUsing Credit Card:");
        processor.setStrategy(new CreditCardPayment());
        System.out.println("  " + processor.pay(amount));
        
        System.out.println("\nUsing PayPal:");
        processor.setStrategy(new PayPalPayment());
        System.out.println("  " + processor.pay(amount));
    }
    
    private void demoSingleton() {
        System.out.println("\n=== SINGLETON PATTERN DEMO ===");
        
        Configuration config1 = Configuration.getInstance();
        Configuration config2 = Configuration.getInstance();
        
        System.out.println("Instance 1 hash: " + config1.hashCode());
        System.out.println("Instance 2 hash: " + config2.hashCode());
        System.out.println("Same instance? " + (config1 == config2));
        
        config1.setProperty("app.name", "Design Patterns Demo");
        config1.setProperty("app.version", "1.0");
        
        System.out.println("\nConfiguration properties:");
        System.out.println("  App Name: " + config2.getProperty("app.name"));
        System.out.println("  Version: " + config2.getProperty("app.version"));
    }
    
    private void demoFactory() {
        System.out.println("\n=== FACTORY PATTERN DEMO ===");
        
        System.out.println("Creating vehicles...");
        
        Vehicle car = VehicleFactory.createVehicle("car", "Toyota", "Camry");
        car.start();
        
        Vehicle bike = VehicleFactory.createVehicle("motorcycle", "Honda", "CBR600");
        bike.start();
        
        System.out.println("\nVehicle info:");
        System.out.println("  " + car.getInfo());
        System.out.println("  " + bike.getInfo());
    }
    
    private void demoAdapter() {
        System.out.println("\n=== ADAPTER PATTERN DEMO ===");
        
        LegacyPrinter legacyPrinter = new LegacyPrinter();
        ModernPrinter modernPrinter = new PrinterAdapter(legacyPrinter);
        
        System.out.println("Printing through adapter:");
        modernPrinter.print("Hello from modern interface!");
        modernPrinter.print("Legacy system integration successful");
    }
    
    private void demoDecorator() {
        System.out.println("\n=== DECORATOR PATTERN DEMO ===");
        
        System.out.println("Building custom coffee orders...");
        
        Coffee coffee1 = new BasicCoffee();
        System.out.println("\nOrder 1: " + coffee1.getDescription() + " - Rs " + coffee1.getCost());
        
        Coffee coffee2 = new MilkDecorator(new BasicCoffee());
        System.out.println("Order 2: " + coffee2.getDescription() + " - Rs " + coffee2.getCost());
        
        Coffee coffee3 = new SugarDecorator(new MilkDecorator(new BasicCoffee()));
        System.out.println("Order 3: " + coffee3.getDescription() + " - Rs " + coffee3.getCost());
    }
    
    public static void main(String[] args) {
        new SimpleDesignPatternsDemo().run();
    }
}