package com.emergency.managers;

import com.emergency.database.DatabaseConfig;
import com.emergency.models.Event;
import java.sql.*;
import java.util.*;

public class EventManager {
    private static EventManager instance;
    
    private EventManager() {}
    
    public static EventManager getInstance() {
        if (instance == null) {
            instance = new EventManager();
        }
        return instance;
    }
    
    public void addEvent(Event event) {
        String sql = "INSERT INTO events (name, venue, capacity, organizer, evacuation_zones, is_active) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, event.getName());
            pstmt.setString(2, event.getVenue());
            pstmt.setInt(3, event.getCapacity());
            pstmt.setString(4, event.getOrganizer());
            pstmt.setString(5, String.join(",", event.getEvacuationZones()));
            pstmt.setBoolean(6, event.isActive());
            
            pstmt.executeUpdate();
            
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    System.out.println("✅ Event added successfully with ID: " + rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error adding event: " + e.getMessage());
        }
    }
    
    public Event getEvent(int eventId) {
        String sql = "SELECT * FROM events WHERE event_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, eventId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                List<String> zones = Arrays.asList(rs.getString("evacuation_zones").split(","));
                return new Event(
                    rs.getInt("event_id"),
                    rs.getString("name"),
                    rs.getString("venue"),
                    rs.getInt("capacity"),
                    rs.getString("organizer"),
                    zones,
                    rs.getBoolean("is_active")
                );
            }
        } catch (SQLException e) {
            System.err.println("❌ Error fetching event: " + e.getMessage());
        }
        return null;
    }
    
    public void updateEvent(Event event) {
        String sql = "UPDATE events SET name = ?, venue = ?, capacity = ?, organizer = ?, evacuation_zones = ?, is_active = ? WHERE event_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, event.getName());
            pstmt.setString(2, event.getVenue());
            pstmt.setInt(3, event.getCapacity());
            pstmt.setString(4, event.getOrganizer());
            pstmt.setString(5, String.join(",", event.getEvacuationZones()));
            pstmt.setBoolean(6, event.isActive());
            pstmt.setInt(7, event.getEventId());
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("❌ Error updating event: " + e.getMessage());
        }
    }
    
    public List<Event> getAllEvents() {
        List<Event> events = new ArrayList<>();
        String sql = "SELECT * FROM events ORDER BY event_id";
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                List<String> zones = Arrays.asList(rs.getString("evacuation_zones").split(","));
                Event event = new Event(
                    rs.getInt("event_id"),
                    rs.getString("name"),
                    rs.getString("venue"),
                    rs.getInt("capacity"),
                    rs.getString("organizer"),
                    zones,
                    rs.getBoolean("is_active")
                );
                events.add(event);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error fetching events: " + e.getMessage());
        }
        return events;
    }
    
    public void displayAllEvents() {
        System.out.println("\n🏟 ALL EVENTS");
        List<Event> events = getAllEvents();
        
        if (events.isEmpty()) {
            System.out.println("No events found.");
            return;
        }
        
        for (Event event : events) {
            System.out.println("ID: " + event.getEventId() + " | " + event.getName() + 
                             " | " + event.getVenue() + " | Capacity: " + event.getCapacity() +
                             " | " + (event.isActive() ? "Active" : "Inactive"));
        }
    }
    
    public void displayEventDetails(int eventId) {
        Event event = getEvent(eventId);
        if (event != null) {
            event.displayDetails();
        } else {
            System.out.println("Event not found!");
        }
    }
}
