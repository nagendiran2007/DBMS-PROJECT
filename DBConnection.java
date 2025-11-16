package DHR;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    // ✅ Database connection URL
    private static final String URL =
            "jdbc:mysql://localhost:3306/digital_health?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    private static final String USER = "root";      // MySQL username
    private static final String PASSWORD = "123456"; // MySQL password

    // ✅ Method to get connection
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // ✅ Main method for testing connection
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            if (conn != null) {
                System.out.println("✅ Connection successful!");
            } else {
                System.out.println("❌ Connection failed!");
            }
        } catch (SQLException e) {
            System.out.println("❌ Database connection error:");
            e.printStackTrace();
        }
    }
}
