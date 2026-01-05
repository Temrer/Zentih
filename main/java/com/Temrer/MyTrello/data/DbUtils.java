package com.Temrer.MyTrello.data;

import java.io.PrintStream;
import java.sql.*;
import java.util.*;

public class DbUtils {

    // Reads the ResultSet fully into a list of rows (maps)
    public static List<Map<String, String>> fetchTable(String query, Connection connection) throws SQLException {
        List<Map<String, String>> rows = new ArrayList<>();

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            ResultSetMetaData meta = rs.getMetaData();
            int columnCount = meta.getColumnCount();

            while (rs.next()) {
                Map<String, String> row = new LinkedHashMap<>(); // keep column order
                for (int i = 1; i <= columnCount; i++) {
                    String value = rs.getString(i);
                    row.put(meta.getColumnName(i), value != null ? value : "NULL");
                }
                rows.add(row);
            }
        }

        return rows; // safe to use after Statement/ResultSet are closed
    }

    // Prints a table from a list of rows
    public static void printTable(List<Map<String, String>> rows, PrintStream out) {
        if (rows.isEmpty()) {
            System.out.println("Empty table.");
            return;
        }

        // Get column names from the first row
        List<String> columns = new ArrayList<>(rows.get(0).keySet());
        int[] columnWidths = new int[columns.size()];

        // Compute column widths
        for (int i = 0; i < columns.size(); i++) {
            columnWidths[i] = columns.get(i).length();
        }
        for (Map<String, String> row : rows) {
            for (int i = 0; i < columns.size(); i++) {
                columnWidths[i] = Math.max(columnWidths[i], row.get(columns.get(i)).length());
            }
        }

        // Helper to print a line
        Runnable printLine = () -> {
            for (int w : columnWidths) {
                out.print("+");
                out.print("-".repeat(w + 2));
            }
            out.println("+");
        };

        // Print header
        printLine.run();
        for (int i = 0; i < columns.size(); i++) {
            out.printf("| %-" + columnWidths[i] + "s ", columns.get(i));
        }
        out.println("|");
        printLine.run();

        // Print rows
        for (Map<String, String> row : rows) {
            for (int i = 0; i < columns.size(); i++) {
                out.printf("| %-" + columnWidths[i] + "s ", row.get(columns.get(i)));
            }
            out.println("|");
        }
        printLine.run();
    }

    public static void showDb(Connection connection) throws SQLException {
        List<Map<String, String>> rows = fetchTable("SELECT * FROM Boards", connection);
        printTable(rows, System.out);
    }

    public static List<Map<String, String>> fetchBoards(Connection connection) throws SQLException{
        return DbUtils.fetchTable("SELECT * FROM boards", connection);
    }

    public static List<Map<String, String>> fetchLists(Connection connection) throws SQLException{
        return DbUtils.fetchTable("SELECT * FROM lists", connection);
    }
    public static List<Map<String, String>> fetchListsForBoard(int boardID, Connection connection) throws SQLException{
        return DbUtils.fetchTable("SELECT * FROM lists WHERE board_id = " + boardID, connection);
    }

    public static List<Map<String, String>> fetchCards(Connection connection) throws SQLException{
        return DbUtils.fetchTable("SELECT * FROM cards", connection);
    }

    public static List<Map<String, String>> fetchCardsForList(int listID, Connection connection) throws SQLException{
        return DbUtils.fetchTable("SELECT * FROM cards WHERE list_id = " + listID, connection);
    }

}
