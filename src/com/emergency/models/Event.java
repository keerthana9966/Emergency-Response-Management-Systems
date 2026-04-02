package com.emergency.models;

import java.util.List;

public class Event {
    private int eventId;
    private String name;
    private String venue;
    private int capacity;
    private String organizer;
    private List<String> evacuationZones;
    private boolean isActive;
    
    public Event(int eventId, String name, String venue, int capacity, String organizer, 
                 List<String> evacuationZones, boolean isActive) {
        this.eventId = eventId;
        this.name = name;
        this.venue = venue;
        this.capacity = capacity;
        this.organizer = organizer;
        this.evacuationZones = evacuationZones;
        this.isActive = isActive;
    }
    
    // Getters and Setters
    public int getEventId() { return eventId; }
    public String getName() { return name; }
    public String getVenue() { return venue; }
    public int getCapacity() { return capacity; }
    public String getOrganizer() { return organizer; }
    public List<String> getEvacuationZones() { return evacuationZones; }
    public boolean isActive() { return isActive; }
    
    public void deactivate() { 
        this.isActive = false;
    }
    
    public void displayDetails() {
        System.out.println("\n📋 EVENT DETAILS");
        System.out.println("ID: " + eventId);
        System.out.println("Name: " + name);
        System.out.println("Venue: " + venue);
        System.out.println("Capacity: " + capacity);
        System.out.println("Organizer: " + organizer);
        System.out.println("Evacuation Zones: " + String.join(", ", evacuationZones));
        System.out.println("Status: " + (isActive ? "Active" : "Inactive"));
    }
}
