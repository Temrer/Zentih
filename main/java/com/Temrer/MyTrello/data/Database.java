package com.Temrer.MyTrello.data;

import com.Temrer.MyTrello.View.Console.DbObjectTypes;

import java.sql.*;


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
            try (Statement stmt = connection.createStatement()) {
                stmt.execute("PRAGMA foreign_keys = ON;");
            }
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

            System.out.println("Database schema initialized");
        }
    }

    public static int initBoard(String name) throws SQLException{
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("INSERT INTO boards (name) VALUES ('" + name + "')");
        }
        int id;
        try (Statement stmt = connection.createStatement();
             ResultSet result = stmt.executeQuery("SELECT last_insert_rowid()")) {
            id = result.getInt(1);
        }
        return id;
    }

    public static int initList(int boardId, String name) throws SQLException{
        String sql = "INSERT INTO lists (board_id, name, position) " +
                "VALUES (?, ?, COALESCE((SELECT MAX(position) FROM lists WHERE board_id = ?) + 1, 1))";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, boardId);
            stmt.setString(2, name);
            stmt.setInt(3, boardId);
            stmt.executeUpdate();
        }
        
        int id;
        try (Statement stmt = connection.createStatement();
             ResultSet result = stmt.executeQuery("SELECT last_insert_rowid()")) {
            id = result.getInt(1);
        }
        return id;
    }

    public static int initCard(int listId, String title, String description) throws SQLException{
        String sql = "INSERT INTO cards (list_id, title, description, position) "
        + "VALUES (?, ?, ?, COALESCE((SELECT MAX(position) FROM cards WHERE list_id = ?) + 1, 1))";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, listId);
            stmt.setString(2, title);
            stmt.setString(3, description);
            stmt.setInt(4, listId);
            stmt.executeUpdate();
        }
        
        int id;
        try (Statement stmt = connection.createStatement();
             ResultSet result = stmt.executeQuery("SELECT last_insert_rowid()")) {
            id = result.getInt(1);
        }
        return id;
    }


    public static void resetDb() {
        try (Statement stmt = connection.createStatement()) {
            // Delete entries
            stmt.execute("DELETE FROM cards;");
            stmt.execute("DELETE FROM lists;");
            stmt.execute("DELETE FROM boards;");
            System.out.println("Deleted entries");

            // Drop tables
            stmt.execute("DROP TABLE IF EXISTS cards;");
            stmt.execute("DROP TABLE IF EXISTS lists;");
            stmt.execute("DROP TABLE IF EXISTS boards;");
            System.out.println("Dropped tables");

            // Recreate schema
            initializeSchema();

        } catch (SQLException e) {
            System.err.println("Error resetting database: " + e.getMessage());
        }
    }

    public static void updateBoard(int boardId, String name) {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("UPDATE boards SET name = '"+ name + "' WHERE id = "+ boardId+ ";");
        } catch (SQLException e) {
            System.err.println("Error updating board: " + e.getMessage());
        }
    }

    public static void updateList(int listId, String name) {
        try (Statement stmt = connection.createStatement()){
            stmt.execute("UPDATE lists SET name = '"+ name + "' WHERE id = "+listId+";");
        }catch (SQLException e) {
            System.err.println("Error updating list: " + e.getMessage());
        }
    }

    public static void updateCard(int cardId, String title, String description) {
        try (Statement stmt = connection.createStatement()){
            stmt.execute("UPDATE cards SET title = '"+ title + "', description = '" + description +"' WHERE id = "+cardId+";");
        }catch (SQLException e) {
            System.err.println("Error updating list: " + e.getMessage());
        }
    }

    public static Context getContextOfObject(int id, DbObjectTypes objectType) throws SQLException{
        String table;
        String parentColumn = null;

        if (objectType == DbObjectTypes.CARD) {
            table = "cards";
            parentColumn = "list_id";
        } else if (objectType == DbObjectTypes.LIST) {
            table = "lists";
            parentColumn = "board_id";
        } else {
            table = "boards";
        }

        String sql = "SELECT position" +
                (parentColumn != null ? ", " + parentColumn : "") +
                " FROM " + table + " WHERE id = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int objectId = rs.getInt("position");
                    int parentId = parentColumn != null ? rs.getInt(parentColumn) : -1;

                }
            }
        }

        return new Context(-1, -1);
    }

    public static void moveItem(DbObjectTypes objectType, int itemId, int targetParentId, int position) throws SQLException {
        if (objectType == DbObjectTypes.BOARD) return;

        String table;
        String parent;
        Context context = getContextOfObject(itemId, objectType);

        if (objectType == DbObjectTypes.LIST) {
            table = "lists";
            parent = "board_id";
        } else {
            table = "cards";
            parent = "list_id";
        }

        // SQL templates
        String sqlSameParentBigger =
                "UPDATE " + table +
                        " SET position = position - 1" +
                        " WHERE position > ? AND position <= ? AND " + parent + " = ?";
        String sqlSameParentSmaller =
                "UPDATE " + table +
                        " SET position = position + 1" +
                        " WHERE position < ? AND position >= ? AND " + parent + " = ?";

        String sqlDifferentParent =
                "UPDATE " + table +
                        " SET position = position + 1" +
                        " WHERE position >= ? AND " + parent + " = ?";

        String sqlUpdateItem =
                "UPDATE " + table +
                        " SET position = ?, " + parent + " = ?" +
                        " WHERE id = ?";

        String sqlShrinkOldParent =
                "UPDATE " + table +
                        " SET position = position - 1" +
                        " WHERE position > ? AND " + parent + " = ?";


        // 1. If same parent, shift items in between
        if (context.parentId() == targetParentId) {
            String sql;
            if (context.pos() == position) return;
            else if (context.pos() < position) sql = sqlSameParentBigger;
            else sql = sqlSameParentSmaller;


            try (PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setInt(1, context.pos());
                stmt.setInt(2, position);
                stmt.setInt(3, targetParentId);
                stmt.executeUpdate();
            }
        } else {
            // 2. Different parent → shift target parent items down
            try (PreparedStatement stmt = connection.prepareStatement(sqlDifferentParent)) {
                stmt.setInt(1, position);
                stmt.setInt(2, targetParentId);
                stmt.executeUpdate();
            }
        }

        // 3. Update the moved item
        try (PreparedStatement stmt = connection.prepareStatement(sqlUpdateItem)) {
            stmt.setInt(1, position);
            stmt.setInt(2, targetParentId);
            stmt.setInt(3, itemId);
            stmt.executeUpdate();
        }

        // 4. Shrink old parent's positions if needed
        if (context.parentId() != targetParentId) {
            try (PreparedStatement stmt = connection.prepareStatement(sqlShrinkOldParent)) {
                stmt.setInt(1, context.pos());
                stmt.setInt(2, context.parentId());
                stmt.executeUpdate();
            }
        }
    }

    public static void deleteItem(DbObjectTypes objectType, int itemId) throws SQLException {
        String table;
        if (objectType == DbObjectTypes.CARD) {
            table = "cards";
        } else if (objectType == DbObjectTypes.LIST) {
            table = "lists";
        } else {
            table = "boards";
        }
        String sqlPosition = "SELECT position FROM " + table + " WHERE id = ?";
        int position = -1;
        if (objectType != DbObjectTypes.BOARD) {
            try (PreparedStatement stmt = connection.prepareStatement(sqlPosition)) {
                stmt.setInt(1, itemId);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        position = rs.getInt(1);
                        String sqlShrink = "UPDATE " + table + " SET position = position - 1 WHERE position > ?";
                        try (PreparedStatement stmt2 = connection.prepareStatement(sqlShrink)) {
                            stmt2.setInt(1, position);
                            stmt2.executeUpdate();
                        }
                    }
                }
            }
        }

        String sql = "DELETE FROM " + table + " WHERE id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, itemId);
            stmt.executeUpdate();
        }

        if (objectType == DbObjectTypes.BOARD) return;
        String sqlShrink = "UPDATE " + table + " SET position = position - 1 WHERE position > ?";
        try (PreparedStatement stmt = connection.prepareStatement(sqlShrink)) {
            stmt.setInt(1, position);
        }
    }





    /**
     * Close database connection.
     */
    public static void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed");
            }
        } catch (SQLException e) {
            System.err.println("Error closing database: " + e.getMessage());
        }
    }
}
