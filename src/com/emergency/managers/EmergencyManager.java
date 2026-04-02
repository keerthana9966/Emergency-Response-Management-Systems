package com.emergency.managers;

import com.emergency.models.Event;
import com.emergency.managers.EventManager;
import com.emergency.database.DatabaseConfig;
import com.emergency.models.Emergency;
import com.emergency.enums.EmergencyType;
import com.emergency.enums.EmergencyStatus;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;



public class EmergencyManager {
    private static EmergencyManager instance;
    
    private EmergencyManager() {}
    
    public static EmergencyManager getInstance() {
        if (instance == null) {
            instance = new EmergencyManager();
        }
        return instance;
    }
    
    public void reportEmergency(Emergency emergency) {
        String sql = "INSERT INTO emergencies (event_id, type, location, description, status, reported_time) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, emergency.getEventId());
            pstmt.setString(2, emergency.getType().name());
            pstmt.setString(3, emergency.getLocation());
            pstmt.setString(4, emergency.getDescription());
            pstmt.setString(5, emergency.getStatus().name());
            pstmt.setTimestamp(6, Timestamp.valueOf(emergency.getReportedTime()));
            
            pstmt.executeUpdate();
            
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    System.out.println("🚨 Emergency reported successfully! ID: " + rs.getInt(1));
                }
            }
            
            sendAlert(emergency);
        } catch (SQLException e) {
            System.err.println("❌ Error reporting emergency: " + e.getMessage());
        }
    }
    
    private void sendAlert(Emergency emergency) {
        System.out.println("\n🔊 ALERT SENT TO ALL STAFF:");
        System.out.println("EMERGENCY: " + emergency.getType() + " at " + emergency.getLocation());
        System.out.println("Description: " + emergency.getDescription());
        System.out.println("Please follow emergency protocols immediately!");
    }
    
    public void updateEmergency(Emergency emergency) {
        String sql = "UPDATE emergencies SET status = ?, resolved_time = ? WHERE emergency_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, emergency.getStatus().name());
            pstmt.setTimestamp(2, emergency.getResolvedTime() != null ? 
                Timestamp.valueOf(emergency.getResolvedTime()) : null);
            pstmt.setInt(3, emergency.getEmergencyId());
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("❌ Error updating emergency: " + e.getMessage());
        }
    }
    
    public void resolveEmergency(int emergencyId) {
        Emergency emergency = getEmergency(emergencyId);
        if (emergency != null) {
            emergency.setStatus(EmergencyStatus.RESOLVED);
            
            // Release all assigned resources
            ResourceManager.getInstance().releaseResourcesFromEmergency(emergencyId);
            
            System.out.println("✅ Emergency " + emergencyId + " resolved successfully!");
        } else {
            System.out.println("Emergency not found!");
        }
    }
    
    public Emergency getEmergency(int emergencyId) {
        String sql = "SELECT * FROM emergencies WHERE emergency_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, emergencyId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return new Emergency(
                    rs.getInt("emergency_id"),
                    rs.getInt("event_id"),
                    EmergencyType.valueOf(rs.getString("type")),
                    rs.getString("location"),
                    rs.getString("description"),
                    EmergencyStatus.valueOf(rs.getString("status")),
                    rs.getTimestamp("reported_time").toLocalDateTime(),
                    rs.getTimestamp("resolved_time") != null ? 
                        rs.getTimestamp("resolved_time").toLocalDateTime() : null
                );
            }
        } catch (SQLException e) {
            System.err.println("❌ Error fetching emergency: " + e.getMessage());
        }
        return null;
    }
    
    public List<Emergency> getActiveEmergencies() {
        List<Emergency> emergencies = new ArrayList<>();
        String sql = "SELECT * FROM emergencies WHERE status != 'RESOLVED' ORDER BY reported_time DESC";
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Emergency emergency = new Emergency(
                    rs.getInt("emergency_id"),
                    rs.getInt("event_id"),
                    EmergencyType.valueOf(rs.getString("type")),
                    rs.getString("location"),
                    rs.getString("description"),
                    EmergencyStatus.valueOf(rs.getString("status")),
                    rs.getTimestamp("reported_time").toLocalDateTime(),
                    rs.getTimestamp("resolved_time") != null ? 
                        rs.getTimestamp("resolved_time").toLocalDateTime() : null
                );
                emergencies.add(emergency);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error fetching active emergencies: " + e.getMessage());
        }
        return emergencies;
    }
    
    public void displayActiveEmergencies() {
        System.out.println("\n🚨 ACTIVE EMERGENCIES");
        List<Emergency> emergencies = getActiveEmergencies();
        
        if (emergencies.isEmpty()) {
            System.out.println("No active emergencies.");
            return;
        }
        
        for (Emergency emergency : emergencies) {
            emergency.displayDetails();
            
            // Show assigned resources
            List<Integer> assignedResources = getAssignedResources(emergency.getEmergencyId());
            System.out.println("Assigned Resources: " + assignedResources);
        }
    }
    
    public List<Integer> getAssignedResources(int emergencyId) {
        List<Integer> resourceIds = new ArrayList<>();
        String sql = "SELECT resource_id FROM emergency_resources WHERE emergency_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, emergencyId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                resourceIds.add(rs.getInt("resource_id"));
            }
        } catch (SQLException e) {
            System.err.println("❌ Error fetching assigned resources: " + e.getMessage());
        }
        return resourceIds;
    }
    
    public void initiateEvacuation(int eventId) {
        Event event = EventManager.getInstance().getEvent(eventId);
        if (event != null) {
            System.out.println("\n📢 EVACUATION INITIATED FOR EVENT: " + event.getName());
            System.out.println("📍 Venue: " + event.getVenue());
            System.out.println("🚪 Evacuation Zones: " + String.join(", ", event.getEvacuationZones()));
            System.out.println("🔊 Announcement: Please remain calm and follow staff instructions!");
            System.out.println("🚶 Proceed to the nearest exit in an orderly manner!");
            System.out.println("🆘 Assist those who need help!");
        } else {
            System.out.println("Event not found!");
        }
    }
    
    public void generateEmergencyReport() {
        String sql = "SELECT type, status, COUNT(*) as count FROM emergencies GROUP BY type, status";
        
        System.out.println("\n📊 EMERGENCY REPORT");
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as total FROM emergencies")) {
            
            if (rs.next()) {
                System.out.println("Total Emergencies: " + rs.getInt("total"));
            }
            
            System.out.println("\nBy Type and Status:");
            try (ResultSet typeStatusRs = stmt.executeQuery(sql)) {
                while (typeStatusRs.next()) {
                    System.out.println("  " + typeStatusRs.getString("type") + " - " + 
                                     typeStatusRs.getString("status") + ": " + 
                                     typeStatusRs.getInt("count"));
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error generating emergency report: " + e.getMessage());
        }
    }
}
