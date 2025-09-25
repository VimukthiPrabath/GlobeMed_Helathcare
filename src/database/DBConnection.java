package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class DBConnection {

    private static Connection connection = null;

    // Singleton pattern for database connection
    public static Connection getConnection() {
        if (connection == null) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                String url = "jdbc:mysql://localhost:3306/globemed_db";
                String user = "root";
                String password = "Sipdiyamax@123"; // Your MySQL password
                connection = DriverManager.getConnection(url, user, password);
                System.out.println("Database connected successfully!");
            } catch (ClassNotFoundException | SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, "Database connection failed!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            try {
                // Check if the connection is still valid before using it
                if (connection.isClosed()) {
                    connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/globemed_db", "root", "Sipdiyamax@123");
                    System.out.println("Reconnected to the database successfully!");
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        return connection;
    }

    // Properly close the connection
    public static void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                    System.out.println("Database connection closed successfully!");
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
