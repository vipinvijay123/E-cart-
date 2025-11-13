package handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import dao.ProductDAO;
import model.Cart;
import model.Product;
import model.Electronics;
import model.Grocery;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CartHandler implements HttpHandler {
    private ProductDAO productDAO = new ProductDAO();
    private Gson gson = new Gson();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String response = "";
        int statusCode = 200;

        // Get session ID from cookie or generate one
        String sessionId = getSessionId(exchange);
        System.out.println("Session ID: " + sessionId);

        try {
            Cart cart = Cart.getInstance(sessionId);

            if ("GET".equals(method)) {
                List<CartItem> cartItems = new ArrayList<>();
                for (Product p : cart.getCartItems()) {
                    cartItems.add(new CartItem(p.getId(), p.getName(), p.getCategory(), p.getPrice(), p.getQuantity()));
                }
                JsonObject jsonResponse = new JsonObject();
                jsonResponse.add("items", gson.toJsonTree(cartItems));
                jsonResponse.addProperty("total", cart.getCartTotal());
                response = gson.toJson(jsonResponse);
            } else if ("POST".equals(method)) {
                // Add to cart
                InputStream is = exchange.getRequestBody();
                String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                JsonObject request = gson.fromJson(body, JsonObject.class);
                int productId = request.get("productId").getAsInt();
                int quantity = request.get("quantity").getAsInt();

                Product product = productDAO.getProductById(productId);
                if (product == null) {
                    // Try to get from sample products if DB fails
                    product = getSampleProductById(productId);
                }
                if (product == null) {
                    statusCode = 404;
                    response = "{\"error\": \"Product not found\"}";
                } else if (product.getQuantity() < quantity) {
                    statusCode = 400;
                    response = "{\"error\": \"Insufficient stock\"}";
                } else {
                    // Add to cart using new method - create cart product directly
                    model.Product cartProduct;
                    if (product.getCategory().equalsIgnoreCase("Electronics")) {
                        cartProduct = new model.Electronics(product.getId(), product.getName(), product.getCategory(), product.getPrice(), quantity);
                    } else {
                        cartProduct = new model.Grocery(product.getId(), product.getName(), product.getCategory(), product.getPrice(), quantity);
                    }
                    cart.addProduct(cartProduct);
                    response = "{\"message\": \"Added to cart\"}";
                }
            } else if ("PUT".equals(method)) {
                // Update quantity
                InputStream is = exchange.getRequestBody();
                String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                JsonObject request = gson.fromJson(body, JsonObject.class);
                int productId = request.get("productId").getAsInt();
                int quantity = request.get("quantity").getAsInt();

                cart.setQuantity(productId, quantity, productDAO);
                response = "{\"message\": \"Quantity updated\"}";
            } else if ("DELETE".equals(method)) {
                // Remove from cart
                String query = exchange.getRequestURI().getQuery();
                System.out.println("DELETE query: " + query);
                if (query != null && query.contains("productId=")) {
                    String productIdStr = query.split("productId=")[1].split("&")[0];
                    System.out.println("Product ID to remove: " + productIdStr);
                    try {
                        int productId = Integer.parseInt(productIdStr);
                        cart.removeProduct(productId);
                        response = "{\"message\": \"Removed from cart\"}";
                    } catch (NumberFormatException e) {
                        statusCode = 400;
                        response = "{\"error\": \"Invalid product ID\"}";
                    }
                } else {
                    statusCode = 400;
                    response = "{\"error\": \"Invalid request\"}";
                }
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
        exchange.getResponseHeaders().set("Set-Cookie", "sessionId=" + sessionId + "; Path=/; HttpOnly");
        exchange.sendResponseHeaders(statusCode, response.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }

    private String getSessionId(HttpExchange exchange) {
        Map<String, List<String>> headers = exchange.getRequestHeaders();
        List<String> cookies = headers.get("Cookie");
        if (cookies != null) {
            for (String cookie : cookies) {
                if (cookie.contains("sessionId=")) {
                    return cookie.split("sessionId=")[1].split(";")[0];
                }
            }
        }
        return java.util.UUID.randomUUID().toString();
    }

    private static class CartItem {
        public int id;
        public String name;
        public String category;
        public double price;
        public int quantity;

        public CartItem(int id, String name, String category, double price, int quantity) {
            this.id = id;
            this.name = name;
            this.category = category;
            this.price = price;
            this.quantity = quantity;
        }
    }

    private Product getSampleProductById(int productId) {
        ArrayList<Product> products = getSampleProducts();
        for (Product p : products) {
            if (p.getId() == productId) {
                return p;
            }
        }
        return null;
    }

    private ArrayList<Product> getSampleProducts() {
        ArrayList<Product> products = new ArrayList<>();
        // Sample Electronics (realistic INR prices)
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

        // Sample Groceries (realistic INR prices)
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
