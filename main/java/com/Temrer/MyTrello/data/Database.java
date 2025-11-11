package com.Temrer.MyTrello.data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * SQLite database connection manager.
 * Initializes schema on first run.
 */
public class Database {
    private static final String DB_URL = "jdbc:sqlite:trellol.db";
    private static Connection connection;

    /**
     * Get or create database connection.
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(DB_URL);
            initializeSchema();
        }
        return connection;
    }

    /**
     * Initialize database schema if tables don't exist.
     */
    private static void initializeSchema() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            // Boards table
            stmt.execute("""
            CREATE TABLE IF NOT EXISTS boards (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL
            )
        """);

            // Lists table
            stmt.execute("""
            CREATE TABLE IF NOT EXISTS lists (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                board_id INTEGER NOT NULL,
                name TEXT NOT NULL,
                position INTEGER NOT NULL,
                FOREIGN KEY (board_id) REFERENCES boards(id) ON DELETE CASCADE
            )
        """);

            // Cards table
            stmt.execute("""
            CREATE TABLE IF NOT EXISTS cards (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                list_id INTEGER NOT NULL,
                title TEXT NOT NULL,
                description TEXT,
                position INTEGER NOT NULL,
                archived INTEGER DEFAULT 0,
                FOREIGN KEY (list_id) REFERENCES lists(id) ON DELETE CASCADE
            )
        """);

            System.out.println("✅ Database schema initialized");
        }
    }

    /**
     * Close database connection.
     */
    public static void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✅ Database connection closed");
            }
        } catch (SQLException e) {
            System.err.println("⚠ Error closing database: " + e.getMessage());
        }
    }
}
