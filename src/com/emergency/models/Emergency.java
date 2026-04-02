package com.emergency.models;

import com.emergency.enums.EmergencyType;
import com.emergency.enums.EmergencyStatus;
import java.time.LocalDateTime;

public class Emergency {
    private int emergencyId;
    private int eventId;
    private EmergencyType type;
    private String location;
    private String description;
    private EmergencyStatus status;
    private LocalDateTime reportedTime;
    private LocalDateTime resolvedTime;
    
    public Emergency(int emergencyId, int eventId, EmergencyType type, String location, 
                    String description, EmergencyStatus status, LocalDateTime reportedTime, 
                    LocalDateTime resolvedTime) {
        this.emergencyId = emergencyId;
        this.eventId = eventId;
        this.type = type;
        this.location = location;
        this.description = description;
        this.status = status;
        this.reportedTime = reportedTime;
        this.resolvedTime = resolvedTime;
    }
    
    // Getters and Setters
    public int getEmergencyId() { return emergencyId; }
    public int getEventId() { return eventId; }
    public EmergencyType getType() { return type; }
    public String getLocation() { return location; }
    public String getDescription() { return description; }
    public EmergencyStatus getStatus() { return status; }
    public LocalDateTime getReportedTime() { return reportedTime; }
    public LocalDateTime getResolvedTime() { return resolvedTime; }
    
    public void setStatus(EmergencyStatus status) { 
        this.status = status;
        if (status == EmergencyStatus.RESOLVED) {
            this.resolvedTime = LocalDateTime.now();
        }
    }
    
    public void displayDetails() {
        System.out.println("\n🚨 EMERGENCY DETAILS");
        System.out.println("ID: " + emergencyId);
        System.out.println("Event ID: " + eventId);
        System.out.println("Type: " + type);
        System.out.println("Location: " + location);
        System.out.println("Description: " + description);
        System.out.println("Status: " + status);
        System.out.println("Reported: " + reportedTime);
        System.out.println("Resolved: " + (resolvedTime != null ? resolvedTime : "N/A"));
    }
}