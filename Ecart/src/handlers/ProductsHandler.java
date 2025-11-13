package handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.google.gson.Gson;
import dao.ProductDAO;
import model.Product;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

public class ProductsHandler implements HttpHandler {
    private ProductDAO productDAO = new ProductDAO();
    private Gson gson = new Gson();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String response = "";
        int statusCode = 200;

        try {
            if ("GET".equals(method)) {
                ArrayList<Product> products = productDAO.getAllProducts();
                // If no products from DB, return sample data
                if (products.isEmpty()) {
                    products = getSampleProducts();
                }
                // Prices are already in INR, no conversion needed
                response = gson.toJson(products);
            } else {
                statusCode = 405;
                response = "{\"error\": \"Method not allowed\"}";
            }
        } catch (Exception e) {
            statusCode = 500;
            response = "{\"error\": \"" + e.getMessage() + "\"}";
        }

        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.sendResponseHeaders(statusCode, response.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }

    private ArrayList<Product> getSampleProducts() {
        ArrayList<Product> products = new ArrayList<>();
        // Sample Electronics (realistic INR prices)
        products.add(new model.Electronics(1, "iPhone 15 Pro", "Electronics", 130000.0, 10, "https://images.unsplash.com/photo-1592750475338-74b7b21085ab?w=300&h=300&fit=crop"));
        products.add(new model.Electronics(2, "MacBook Air M3", "Electronics", 120000.0, 5, "https://images.unsplash.com/photo-1541807084-5c52b6b3adef?w=300&h=300&fit=crop"));
        products.add(new model.Electronics(3, "Sony WH-1000XM5", "Electronics", 25000.0, 15, "https://images.unsplash.com/photo-1484704849700-f032a568e944?w=300&h=300&fit=crop"));
        products.add(new model.Electronics(4, "Samsung 4K TV 55\"", "Electronics", 60000.0, 8, "https://images.unsplash.com/photo-1593359677879-a4bb92f829d1?w=300&h=300&fit=crop"));
        products.add(new model.Electronics(5, "Nintendo Switch OLED", "Electronics", 30000.0, 12, "https://images.unsplash.com/photo-1578662996442-48f60103fc96?w=300&h=300&fit=crop"));
        products.add(new model.Electronics(6, "Dell XPS 13 Laptop", "Electronics", 90000.0, 7, "https://images.unsplash.com/photo-1496181133206-80ce9b88a853?w=300&h=300&fit=crop"));
        products.add(new model.Electronics(7, "iPad Pro 12.9\"", "Electronics", 100000.0, 6, "https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?w=300&h=300&fit=crop"));
        products.add(new model.Electronics(8, "Google Pixel 8", "Electronics", 70000.0, 20, "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=300&h=300&fit=crop"));
        products.add(new model.Electronics(9, "Apple Watch Series 9", "Electronics", 40000.0, 25, "https://images.unsplash.com/photo-1434494878577-86c23bcb06b9?w=300&h=300&fit=crop"));
        products.add(new model.Electronics(10, "Bose QuietComfort Earbuds", "Electronics", 20000.0, 30, "https://images.unsplash.com/photo-1572569511254-d8f925fe2cbb?w=300&h=300&fit=crop"));

        // Sample Groceries (realistic INR prices)
        products.add(new model.Grocery(11, "Organic Bananas", "Grocery", 50.0, 50, "https://images.unsplash.com/photo-1571771019784-3ff35f4f4277?w=300&h=300&fit=crop"));
        products.add(new model.Grocery(12, "Whole Milk 1L", "Grocery", 60.0, 30, "https://images.unsplash.com/photo-1550583724-b2692b85b150?w=300&h=300&fit=crop"));
        products.add(new model.Grocery(13, "Free Range Eggs 12pk", "Grocery", 120.0, 25, "https://images.unsplash.com/photo-1582722872445-70da27a7a1a0?w=300&h=300&fit=crop"));
        products.add(new model.Grocery(14, "Whole Wheat Bread", "Grocery", 40.0, 20, "https://images.unsplash.com/photo-1509440159596-0249088772ff?w=300&h=300&fit=crop"));
        products.add(new model.Grocery(15, "Fresh Salmon 500g", "Grocery", 400.0, 15, "https://images.unsplash.com/photo-1467003909585-2f8a72700288?w=300&h=300&fit=crop"));
        products.add(new model.Grocery(16, "Brown Rice 1kg", "Grocery", 80.0, 40, "https://images.unsplash.com/photo-1536304993881-ff6e9aefacd8?w=300&h=300&fit=crop"));
        products.add(new model.Grocery(17, "Almond Milk 1L", "Grocery", 150.0, 20, "https://images.unsplash.com/photo-1550583724-b2692b85b150?w=300&h=300&fit=crop"));
        products.add(new model.Grocery(18, "Greek Yogurt 500g", "Grocery", 100.0, 35, "https://images.unsplash.com/photo-1488477304112-4944851de03d?w=300&h=300&fit=crop"));
        products.add(new model.Grocery(19, "Organic Apples 1kg", "Grocery", 120.0, 45, "https://images.unsplash.com/photo-1560806887-1e4cd0b6cbd6?w=300&h=300&fit=crop"));
        products.add(new model.Grocery(20, "Chicken Breast 1kg", "Grocery", 250.0, 25, "https://images.unsplash.com/photo-1548550023-2bdb3c5beed7?w=300&h=300&fit=crop"));

        return products;
    }
}
