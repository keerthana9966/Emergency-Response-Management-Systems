package com.emergency.models;

public class Resource {
    private int resourceId;
    private String name;
    private String type;
    private int quantity;
    private String priority;
    private boolean isAvailable;
    private Integer assignedToEmergency;
    
    public Resource(int resourceId, String name, String type, int quantity, String priority, 
                   boolean isAvailable, Integer assignedToEmergency) {
        this.resourceId = resourceId;
        this.name = name;
        this.type = type;
        this.quantity = quantity;
        this.priority = priority;
        this.isAvailable = isAvailable;
        this.assignedToEmergency = assignedToEmergency;
    }
    
    // Getters and Setters
    public int getResourceId() { return resourceId; }
    public String getName() { return name; }
    public String getType() { return type; }
    public int getQuantity() { return quantity; }
    public String getPriority() { return priority; }
    public boolean isAvailable() { return isAvailable; }
    public Integer getAssignedToEmergency() { return assignedToEmergency; }
    
    public void assignToEmergency(int emergencyId) {
        this.assignedToEmergency = emergencyId;
        this.isAvailable = false;
    }
    
    public void release() {
        this.assignedToEmergency = null;
        this.isAvailable = true;
    }
    
    public void displayDetails() {
        System.out.println("ID: " + resourceId + " | " + name + " | " + type + 
                         " | Qty: " + quantity + " | Priority: " + priority + 
                         " | " + (isAvailable ? "Available" : "Assigned to Emergency " + assignedToEmergency));
    }
}