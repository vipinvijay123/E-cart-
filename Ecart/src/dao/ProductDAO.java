package dao;

import java.sql.*;
import java.util.ArrayList;
import model.Electronics;
import model.Grocery;
import model.Product;
import utils.DBConnection;

public class ProductDAO {

    public ArrayList<Product> getAllProducts() {
        ArrayList<Product> products = new ArrayList<>();
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            String query = "SELECT * FROM products";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String category = rs.getString("category");
                double price = rs.getDouble("price");
                int quantity = rs.getInt("quantity");
                Product product;
                if (category.equalsIgnoreCase("Electronics")) {
                    product = new Electronics(id, name, category, price, quantity);
                } else {
                    product = new Grocery(id, name, category, price, quantity);
                }
                products.add(product);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching products: " + e.getMessage());
        } finally {
            DBConnection.closeConnection(conn);
        }
        return products;
    }

    public Product getProductById(int productId) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            String query = "SELECT * FROM products WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, productId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                String name = rs.getString("name");
                String category = rs.getString("category");
                double price = rs.getDouble("price");
                int quantity = rs.getInt("quantity");
                if (category.equalsIgnoreCase("Electronics")) {
                    return new Electronics(productId, name, category, price, quantity);
                } else {
                    return new Grocery(productId, name, category, price, quantity);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching product: " + e.getMessage());
        } finally {
            DBConnection.closeConnection(conn);
        }
        return null;
    }

    public void updateProductStock(int productId, int newQuantity) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            String query = "UPDATE products SET quantity = ? WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setInt(1, newQuantity);
            pstmt.setInt(2, productId);
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Stock updated for product ID: " + productId);
            }
        } catch (SQLException e) {
            System.err.println("Error updating stock: " + e.getMessage());
        } finally {
            DBConnection.closeConnection(conn);
        }
    }

    private ArrayList<Product> getSampleProducts() {
        ArrayList<Product> products = new ArrayList<>();
        // Sample Electronics
        products.add(new Electronics(1, "iPhone 15 Pro", "Electronics", 130000.0, 10));
        products.add(new Electronics(2, "MacBook Air M3", "Electronics", 120000.0, 5));
        products.add(new Electronics(3, "Sony WH-1000XM5", "Electronics", 25000.0, 15));
        products.add(new Electronics(4, "Samsung 4K TV 55\"", "Electronics", 60000.0, 8));
        products.add(new Electronics(5, "Nintendo Switch OLED", "Electronics", 30000.0, 12));
        products.add(new Electronics(6, "Dell XPS 13 Laptop", "Electronics", 90000.0, 7));
        products.add(new Electronics(7, "iPad Pro 12.9\"", "Electronics", 100000.0, 6));
        products.add(new Electronics(8, "Google Pixel 8", "Electronics", 70000.0, 20));
        products.add(new Electronics(9, "Apple Watch Series 9", "Electronics", 40000.0, 25));
        products.add(new Electronics(10, "Bose QuietComfort Earbuds", "Electronics", 20000.0, 30));

        // Sample Groceries
        products.add(new Grocery(11, "Organic Bananas", "Grocery", 50.0, 50));
        products.add(new Grocery(12, "Whole Milk 1L", "Grocery", 60.0, 30));
        products.add(new Grocery(13, "Free Range Eggs 12pk", "Grocery", 120.0, 25));
        products.add(new Grocery(14, "Whole Wheat Bread", "Grocery", 40.0, 20));
        products.add(new Grocery(15, "Fresh Salmon 500g", "Grocery", 400.0, 15));
        products.add(new Grocery(16, "Brown Rice 1kg", "Grocery", 80.0, 40));
        products.add(new Grocery(17, "Almond Milk 1L", "Grocery", 150.0, 20));
        products.add(new Grocery(18, "Greek Yogurt 500g", "Grocery", 100.0, 35));
        products.add(new Grocery(19, "Organic Apples 1kg", "Grocery", 120.0, 45));
        products.add(new Grocery(20, "Chicken Breast 1kg", "Grocery", 250.0, 25));

        return products;
    }
}


