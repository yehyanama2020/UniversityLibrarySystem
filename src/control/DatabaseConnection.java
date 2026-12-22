package control;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    // Database connection settings
    private static final String URL =
        "jdbc:mariadb://localhost:3306/library_management_system";

    private static final String USER = "root";
    private static final String PASSWORD = "";

    // Establish database connection
    public static Connection getConnection()
            throws SQLException {

        return DriverManager.getConnection(
            URL, USER, PASSWORD
        );
    }

    // Test database connection
    public static void main(String[] args) {

        try (Connection connection = getConnection()) {

            System.out.println(
                "Database connected successfully!"
            );

        } catch (SQLException e) {

            System.out.println("Connection failed!");
            System.out.println(e.getMessage());
        }
    }
}