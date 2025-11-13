package dao;

import utils.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;

public class OrderDAO {

    public int saveOrder(double totalAmount, String paymentMethod) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            String query = "INSERT INTO orders (total_amount, payment_method) VALUES (?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
            pstmt.setDouble(1, totalAmount);
            pstmt.setString(2, paymentMethod);
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error saving order: " + e.getMessage());
        } finally {
            DBConnection.closeConnection(conn);
        }
        return -1;
    }

    public ArrayList<HashMap<String, Object>> getOrderHistory() {
        ArrayList<HashMap<String, Object>> orders = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            String query = "SELECT * FROM orders ORDER BY date DESC";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()) {
                HashMap<String, Object> order = new HashMap<>();
                order.put("id", rs.getInt("id"));
                order.put("total_amount", rs.getDouble("total_amount"));
                order.put("payment_method", rs.getString("payment_method"));
                order.put("date", rs.getTimestamp("date"));
                orders.add(order);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching order history: " + e.getMessage());
        } finally {
            DBConnection.closeConnection(conn);
        }
        return orders;
    }
}


