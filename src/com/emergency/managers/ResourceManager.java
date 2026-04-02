package com.emergency.managers;

import com.emergency.database.DatabaseConfig;
import com.emergency.models.Resource;
import java.sql.*;
import java.util.*;

public class ResourceManager {
    private static ResourceManager instance;
    
    private ResourceManager() {}
    
    public static ResourceManager getInstance() {
        if (instance == null) {
            instance = new ResourceManager();
        }
        return instance;
    }
    
    public void addResource(Resource resource) {
        String sql = "INSERT INTO resources (name, type, quantity, priority, is_available) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, resource.getName());
            pstmt.setString(2, resource.getType());
            pstmt.setInt(3, resource.getQuantity());
            pstmt.setString(4, resource.getPriority());
            pstmt.setBoolean(5, resource.isAvailable());
            
            pstmt.executeUpdate();
            
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    System.out.println("✅ Resource added successfully with ID: " + rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Error adding resource: " + e.getMessage());
        }
    }
    
    public void updateResource(Resource resource) {
        String sql = "UPDATE resources SET name = ?, type = ?, quantity = ?, priority = ?, is_available = ?, assigned_to_emergency = ? WHERE resource_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, resource.getName());
            pstmt.setString(2, resource.getType());
            pstmt.setInt(3, resource.getQuantity());
            pstmt.setString(4, resource.getPriority());
            pstmt.setBoolean(5, resource.isAvailable());
            pstmt.setObject(6, resource.getAssignedToEmergency());
            pstmt.setInt(7, resource.getResourceId());
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("❌ Error updating resource: " + e.getMessage());
        }
    }
    
    public Resource getResource(int resourceId) {
        String sql = "SELECT * FROM resources WHERE resource_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, resourceId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return new Resource(
                    rs.getInt("resource_id"),
                    rs.getString("name"),
                    rs.getString("type"),
                    rs.getInt("quantity"),
                    rs.getString("priority"),
                    rs.getBoolean("is_available"),
                    rs.getObject("assigned_to_emergency") != null ? 
                        rs.getInt("assigned_to_emergency") : null
                );
            }
        } catch (SQLException e) {
            System.err.println("❌ Error fetching resource: " + e.getMessage());
        }
        return null;
    }
    
    public List<Resource> getAllResources() {
        List<Resource> resources = new ArrayList<>();
        String sql = "SELECT * FROM resources ORDER BY resource_id";
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Resource resource = new Resource(
                    rs.getInt("resource_id"),
                    rs.getString("name"),
                    rs.getString("type"),
                    rs.getInt("quantity"),
                    rs.getString("priority"),
                    rs.getBoolean("is_available"),
                    rs.getObject("assigned_to_emergency") != null ? 
                        rs.getInt("assigned_to_emergency") : null
                );
                resources.add(resource);
            }
        } catch (SQLException e) {
            System.err.println("❌ Error fetching resources: " + e.getMessage());
        }
        return resources;
    }
    
    public void displayAllResources() {
        System.out.println("\n🚑 ALL RESOURCES");
        List<Resource> resources = getAllResources();
        
        if (resources.isEmpty()) {
            System.out.println("No resources available.");
            return;
        }
        
        for (Resource resource : resources) {
            resource.displayDetails();
        }
    }
    
    public void assignResource(int emergencyId, int resourceId) {
        // Check if resource exists and is available
        Resource resource = getResource(resourceId);
        if (resource == null) {
            System.out.println("Resource not found!");
            return;
        }
        
        if (!resource.isAvailable()) {
            System.out.println("Resource is not available!");
            return;
        }
        
        // Assign resource to emergency
        String sql = "INSERT INTO emergency_resources (emergency_id, resource_id) VALUES (?, ?)";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, emergencyId);
            pstmt.setInt(2, resourceId);
            pstmt.executeUpdate();
            
            // Update resource status
            resource.assignToEmergency(emergencyId);
            updateResource(resource);
            
            System.out.println("✅ Resource " + resource.getName() + " assigned to emergency " + emergencyId);
        } catch (SQLException e) {
            System.err.println("❌ Error assigning resource: " + e.getMessage());
        }
    }
    
    public void releaseResourcesFromEmergency(int emergencyId) {
        String sql = "DELETE FROM emergency_resources WHERE emergency_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, emergencyId);
            pstmt.executeUpdate();
            
            // Update resources status
            sql = "UPDATE resources SET is_available = true, assigned_to_emergency = NULL WHERE assigned_to_emergency = ?";
            try (PreparedStatement updateStmt = conn.prepareStatement(sql)) {
                updateStmt.setInt(1, emergencyId);
                updateStmt.executeUpdate();
            }
            
            System.out.println("✅ All resources released from emergency " + emergencyId);
        } catch (SQLException e) {
            System.err.println("❌ Error releasing resources: " + e.getMessage());
        }
    }
    
    public void generateResourceReport() {
        System.out.println("\n📊 RESOURCE REPORT");
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Total resources
            ResultSet totalRs = stmt.executeQuery("SELECT COUNT(*) as total FROM resources");
            if (totalRs.next()) {
                System.out.println("Total Resources: " + totalRs.getInt("total"));
            }
            
            // Available vs assigned
            ResultSet statusRs = stmt.executeQuery(
                "SELECT is_available, COUNT(*) as count FROM resources GROUP BY is_available"
            );
            while (statusRs.next()) {
                String status = statusRs.getBoolean("is_available") ? "Available" : "Assigned";
                System.out.println(status + ": " + statusRs.getInt("count"));
            }
            
            // By type
            System.out.println("\nResource Types:");
            ResultSet typeRs = stmt.executeQuery(
                "SELECT type, COUNT(*) as count FROM resources GROUP BY type"
            );
            while (typeRs.next()) {
                System.out.println("  " + typeRs.getString("type") + ": " + typeRs.getInt("count"));
            }
        } catch (SQLException e) {
            System.err.println("❌ Error generating resource report: " + e.getMessage());
        }
    }
}
