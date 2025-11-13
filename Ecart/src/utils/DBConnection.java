package utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    // update these to match your DB credentials / host
    private static final String URL = "jdbc:mysql://localhost:3306/ecart"
        + "?serverTimezone=UTC&useUnicode=true&characterEncoding=UTF-8"
        + "&allowPublicKeyRetrieval=true&useSSL=false";
    private static final String USER = "root";     // <-- adjust
    private static final String PASS = "root123";         // <-- adjust

    static {
        try {
            // use the modern driver class for Connector/J 8/9
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found: " + e.getMessage());
            // diagnostic: show java.class.path so you can confirm the JAR location
            System.err.println("java.class.path = " + System.getProperty("java.class.path"));
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    // added: close helper used by DAOs
    public static void closeConnection(Connection conn) {
        if (conn == null) return;
        try {
            if (!conn.isClosed()) conn.close();
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
}


