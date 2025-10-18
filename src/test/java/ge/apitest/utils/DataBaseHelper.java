package ge.apitest.utils;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DataBaseHelper {
    private static final String DB_URL = "jdbc:sqlite:test_results.db";
    private static Connection connection;

    public static void initDatabase() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            createTableIfNotExists();
            System.out.println("Database initialized successfully");
        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
        }
    }

    private static void createTableIfNotExists() throws SQLException {
        String createTableSQL = """
            CREATE TABLE IF NOT EXISTS test_results (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                test_name TEXT NOT NULL UNIQUE,
                status TEXT NOT NULL,
                execution_time DATETIME NOT NULL
            )
        """;

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createTableSQL);
        }
    }

    public static void saveTestResult(String testName, String status) {
        String currentTime = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        String checkSQL = "SELECT id FROM test_results WHERE test_name = ?";
        String updateSQL = "UPDATE test_results SET status = ?, execution_time = ? WHERE test_name = ?";
        String insertSQL = "INSERT INTO test_results (test_name, status, execution_time) VALUES (?, ?, ?)";

        try {
            // Check if record exists
            try (PreparedStatement checkStmt = connection.prepareStatement(checkSQL)) {
                checkStmt.setString(1, testName);
                ResultSet rs = checkStmt.executeQuery();

                if (rs.next()) {
                    // Update existing record
                    try (PreparedStatement updateStmt = connection.prepareStatement(updateSQL)) {
                        updateStmt.setString(1, status);
                        updateStmt.setString(2, currentTime);
                        updateStmt.setString(3, testName);
                        updateStmt.executeUpdate();
                        System.out.println("Updated test result: " + testName + " - " + status);
                    }
                } else {
                    // Insert new record
                    try (PreparedStatement insertStmt = connection.prepareStatement(insertSQL)) {
                        insertStmt.setString(1, testName);
                        insertStmt.setString(2, status);
                        insertStmt.setString(3, currentTime);
                        insertStmt.executeUpdate();
                        System.out.println("Inserted test result: " + testName + " - " + status);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error saving test result: " + e.getMessage());
        }
    }

    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Database connection closed");
            } catch (SQLException e) {
                System.err.println("Error closing database connection: " + e.getMessage());
            }
        }
    }
}
