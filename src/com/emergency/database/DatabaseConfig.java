package com.emergency.database;

import java.sql.*;

public class DatabaseConfig {

    // SQLite Database file (auto-created in project root)
    private static final String DB_URL = "jdbc:sqlite:emergency_response.db";

    // ✅ Get database connection (ensures driver is loaded)
    public static Connection getConnection() throws SQLException {
        try {
            // Load the SQLite JDBC driver
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("❌ SQLite JDBC driver not found!");
            e.printStackTrace();
        }
        return DriverManager.getConnection(DB_URL);
    }

    // ✅ Initialize database tables
    public static void initializeDatabase() {
        String[] createTables = {
            // Events table
            """
            CREATE TABLE IF NOT EXISTS events (
                event_id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                venue TEXT NOT NULL,
                capacity INTEGER NOT NULL,
                organizer TEXT NOT NULL,
                evacuation_zones TEXT NOT NULL,
                is_active BOOLEAN DEFAULT true,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            );
            """,

            // Emergencies table
            """
            CREATE TABLE IF NOT EXISTS emergencies (
                emergency_id INTEGER PRIMARY KEY AUTOINCREMENT,
                event_id INTEGER NOT NULL,
                type TEXT NOT NULL,
                location TEXT NOT NULL,
                description TEXT NOT NULL,
                status TEXT NOT NULL,
                reported_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                resolved_time TIMESTAMP,
                FOREIGN KEY (event_id) REFERENCES events (event_id)
            );
            """,

            // Resources table
            """
            CREATE TABLE IF NOT EXISTS resources (
                resource_id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                type TEXT NOT NULL,
                quantity INTEGER NOT NULL,
                priority TEXT NOT NULL,
                is_available BOOLEAN DEFAULT true,
                assigned_to_emergency INTEGER,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (assigned_to_emergency) REFERENCES emergencies (emergency_id)
            );
            """,

            // Emergency-Resource mapping table
            """
            CREATE TABLE IF NOT EXISTS emergency_resources (
                emergency_id INTEGER,
                resource_id INTEGER,
                assigned_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                PRIMARY KEY (emergency_id, resource_id),
                FOREIGN KEY (emergency_id) REFERENCES emergencies (emergency_id),
                FOREIGN KEY (resource_id) REFERENCES resources (resource_id)
            );
            """
        };

        try (Connection conn = getConnection()) {
            for (String sql : createTables) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute(sql);
                }
            }
            System.out.println("✅ Database initialized successfully!");
        } catch (SQLException e) {
            System.err.println("❌ Database initialization failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

