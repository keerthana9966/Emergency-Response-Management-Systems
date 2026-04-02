package com.emergency;

import com.emergency.database.DatabaseConfig;
import com.emergency.managers.EventManager;
import com.emergency.managers.EmergencyManager;
import com.emergency.managers.ResourceManager;
import com.emergency.models.Event;
import com.emergency.models.Emergency;
import com.emergency.models.Resource;
import com.emergency.enums.EmergencyType;
import com.emergency.enums.EmergencyStatus;

import java.util.*;
import java.time.LocalDateTime;

public class Main {
    private static Scanner scanner = new Scanner(System.in);
    
    public static void main(String[] args) {
        System.out.println("🚨 Emergency Response & Evacuation Management System 🚨");
        System.out.println("=======================================================");
        
        // Initialize database
        DatabaseConfig.initializeDatabase();
        
        // Initialize sample data if needed
        initializeSampleData();
        
        while (true) {
            displayMainMenu();
            int choice = getIntInput("Enter your choice: ");
            
            switch (choice) {
                case 1:
                    manageEvents();
                    break;
                case 2:
                    handleEmergency();
                    break;
                case 3:
                    manageResources();
                    break;
                case 4:
                    viewReports();
                    break;
                case 5:
                    System.out.println("Thank you for using the Emergency Response System. Stay safe!");
                    return;
                default:
                    System.out.println("Invalid choice! Please try again.");
            }
        }
    }
    
    private static void displayMainMenu() {
        System.out.println("\n🏠 MAIN MENU");
        System.out.println("1. 🏟  Event Management");
        System.out.println("2. 🚨 Emergency Handling");
        System.out.println("3. 🚑 Resource Management");
        System.out.println("4. 📊 Reports & Analytics");
        System.out.println("5. ❌ Exit");
    }
    
    private static void initializeSampleData() {
        // Check if sample data already exists
        if (EventManager.getInstance().getAllEvents().isEmpty()) {
            System.out.println("📥 Loading sample data...");
            
            // Sample events
            EventManager.getInstance().addEvent(new Event(0, "Rock Concert", "Stadium", 5000, 
                "John Doe", Arrays.asList("A", "B", "C"), true));
            EventManager.getInstance().addEvent(new Event(0, "Sports Championship", "Arena", 10000, 
                "Jane Smith", Arrays.asList("North", "South", "East", "West"), true));
            
            // Sample resources
            ResourceManager.getInstance().addResource(new Resource(0, "Medical Team", "Medical", 5, "High", true, null));
            ResourceManager.getInstance().addResource(new Resource(0, "Fire Unit", "Fire Safety", 3, "High", true, null));
            ResourceManager.getInstance().addResource(new Resource(0, "Security Team", "Security", 10, "Medium", true, null));
        }
    }
    
    private static void manageEvents() {
        while (true) {
            System.out.println("\n🏟 EVENT MANAGEMENT");
            System.out.println("1. Add New Event");
            System.out.println("2. View All Events");
            System.out.println("3. View Event Details");
            System.out.println("4. Back to Main Menu");
            
            int choice = getIntInput("Enter your choice: ");
            
            switch (choice) {
                case 1:
                    addNewEvent();
                    break;
                case 2:
                    EventManager.getInstance().displayAllEvents();
                    break;
                case 3:
                    viewEventDetails();
                    break;
                case 4:
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
    
    private static void addNewEvent() {
        System.out.println("\n➕ ADD NEW EVENT");
        System.out.print("Enter event name: ");
        String name = scanner.nextLine();
        System.out.print("Enter venue: ");
        String venue = scanner.nextLine();
        int capacity = getIntInput("Enter capacity: ");
        System.out.print("Enter organizer: ");
        String organizer = scanner.nextLine();
        
        System.out.print("Enter evacuation zones (comma separated): ");
        String zonesInput = scanner.nextLine();
        List<String> evacuationZones = Arrays.asList(zonesInput.split(","));
        
        Event event = new Event(0, name, venue, capacity, organizer, evacuationZones, true);
        EventManager.getInstance().addEvent(event);
    }
    
    private static void viewEventDetails() {
        EventManager.getInstance().displayAllEvents();
        int eventId = getIntInput("Enter event ID to view details: ");
        EventManager.getInstance().displayEventDetails(eventId);
    }
    
    private static void handleEmergency() {
        while (true) {
            System.out.println("\n🚨 EMERGENCY HANDLING");
            System.out.println("1. Report New Emergency");
            System.out.println("2. View Active Emergencies");
            System.out.println("3. Resolve Emergency");
            System.out.println("4. Initiate Evacuation");
            System.out.println("5. Back to Main Menu");
            
            int choice = getIntInput("Enter your choice: ");
            
            switch (choice) {
                case 1:
                    reportEmergency();
                    break;
                case 2:
                    EmergencyManager.getInstance().displayActiveEmergencies();
                    break;
                case 3:
                    resolveEmergency();
                    break;
                case 4:
                    initiateEvacuation();
                    break;
                case 5:
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
    
    private static void reportEmergency() {
        EventManager.getInstance().displayAllEvents();
        int eventId = getIntInput("Enter event ID: ");
        
        System.out.println("Emergency Types: FIRE, MEDICAL, ACCIDENT, CROWD_PANIC, NATURAL_DISASTER, SECURITY_THREAT");
        System.out.print("Enter emergency type: ");
        String type = scanner.nextLine().toUpperCase();
        
        System.out.print("Enter location in venue: ");
        String location = scanner.nextLine();
        
        System.out.print("Enter description: ");
        String description = scanner.nextLine();
        
        try {
            Emergency emergency = new Emergency(0, eventId, EmergencyType.valueOf(type), location, 
                                              description, EmergencyStatus.REPORTED, LocalDateTime.now(), null);
            EmergencyManager.getInstance().reportEmergency(emergency);
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid emergency type! Please use one of the listed types.");
        }
    }
    
    private static void resolveEmergency() {
        EmergencyManager.getInstance().displayActiveEmergencies();
        int emergencyId = getIntInput("Enter emergency ID to resolve: ");
        EmergencyManager.getInstance().resolveEmergency(emergencyId);
    }
    
    private static void initiateEvacuation() {
        EventManager.getInstance().displayAllEvents();
        int eventId = getIntInput("Enter event ID for evacuation: ");
        EmergencyManager.getInstance().initiateEvacuation(eventId);
    }
    
    private static void manageResources() {
        while (true) {
            System.out.println("\n🚑 RESOURCE MANAGEMENT");
            System.out.println("1. View All Resources");
            System.out.println("2. Add New Resource");
            System.out.println("3. Assign Resource to Emergency");
            System.out.println("4. Back to Main Menu");
            
            int choice = getIntInput("Enter your choice: ");
            
            switch (choice) {
                case 1:
                    ResourceManager.getInstance().displayAllResources();
                    break;
                case 2:
                    addNewResource();
                    break;
                case 3:
                    assignResourceToEmergency();
                    break;
                case 4:
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
    
    private static void addNewResource() {
        System.out.println("\n➕ ADD NEW RESOURCE");
        System.out.print("Enter resource name: ");
        String name = scanner.nextLine();
        System.out.print("Enter resource type: ");
        String type = scanner.nextLine();
        int quantity = getIntInput("Enter quantity: ");
        System.out.print("Enter priority: ");
        String priority = scanner.nextLine();
        
        Resource resource = new Resource(0, name, type, quantity, priority, true, null);
        ResourceManager.getInstance().addResource(resource);
    }
    
    private static void assignResourceToEmergency() {
        EmergencyManager.getInstance().displayActiveEmergencies();
        int emergencyId = getIntInput("Enter emergency ID: ");
        
        ResourceManager.getInstance().displayAllResources();
        int resourceId = getIntInput("Enter resource ID: ");
        
        ResourceManager.getInstance().assignResource(emergencyId, resourceId);
    }
    
    private static void viewReports() {
        System.out.println("\n📊 REPORTS & ANALYTICS");
        EmergencyManager.getInstance().generateEmergencyReport();
        ResourceManager.getInstance().generateResourceReport();
    }
    
    private static int getIntInput(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            System.out.print("Please enter a valid number: ");
            scanner.next();
        }
        int input = scanner.nextInt();
        scanner.nextLine(); // consume newline
        return input;
    }
}