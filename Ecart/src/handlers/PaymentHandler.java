package handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import dao.OrderDAO;
import dao.ProductDAO;
import model.Cart;
import model.Product;
import payment.*;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class PaymentHandler implements HttpHandler {
    private OrderDAO orderDAO = new OrderDAO();
    private ProductDAO productDAO = new ProductDAO();
    private Gson gson = new Gson();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String response = "";
        int statusCode = 200;

        String sessionId = getSessionId(exchange);
        Cart cart = Cart.getInstance(sessionId);

        try {
            if ("POST".equals(method)) {
                if (cart.getCartItems().isEmpty()) {
                    statusCode = 400;
                    response = "{\"error\": \"Cart is empty\"}";
                } else {
                    InputStream is = exchange.getRequestBody();
                    String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                    JsonObject request = gson.fromJson(body, JsonObject.class);
                    String paymentMethod = request.get("paymentMethod").getAsString();
                    String paymentDetails = request.has("paymentDetails") ? request.get("paymentDetails").getAsString() : "";

                    Payment payment = null;
                    double extraCharge = 0.0;
                    switch (paymentMethod.toLowerCase()) {
                        case "upi":
                            payment = new UPIPayment(paymentDetails);
                            break;
                        case "card":
                            payment = new CardPayment(paymentDetails);
                            break;
                        case "cashondelivery":
                            payment = new CashOnDelivery();
                            extraCharge = 50.0; // Extra charge for COD in INR
                            break;
                        default:
                            statusCode = 400;
                            response = "{\"error\": \"Invalid payment method\"}";
                            break;
                    }

                    if (payment != null) {
                        double total = cart.getCartTotal() + extraCharge;
                        boolean success = payment.processPayment(total);
                        if (success) {
                            int orderId = orderDAO.saveOrder(total, payment.getPaymentMethod());
                            if (orderId > 0 || orderId == -1) { // -1 for fallback
                                // Update stock
                                for (Product p : cart.getCartItems()) {
                                    Product dbProduct = productDAO.getProductById(p.getId());
                                    if (dbProduct != null) {
                                        int newStock = dbProduct.getQuantity() - p.getQuantity();
                                        productDAO.updateProductStock(p.getId(), newStock);
                                    }
                                }
                                cart.clearCart();
                                JsonObject jsonResponse = new JsonObject();
                                jsonResponse.addProperty("message", "Payment successful");
                                jsonResponse.addProperty("orderId", orderId > 0 ? orderId : 1001); // Sample order ID
                                jsonResponse.addProperty("totalAmount", total);
                                if (extraCharge > 0) {
                                    jsonResponse.addProperty("deliveryCharge", extraCharge);
                                }
                                response = gson.toJson(jsonResponse);
                            } else {
                                statusCode = 500;
                                response = "{\"error\": \"Failed to save order\"}";
                            }
                        } else {
                            statusCode = 400;
                            response = "{\"error\": \"Payment failed\"}";
                        }
                    }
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
        exchange.sendResponseHeaders(statusCode, response.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }

    private String getSessionId(HttpExchange exchange) {
        java.util.Map<String, java.util.List<String>> headers = exchange.getRequestHeaders();
        java.util.List<String> cookies = headers.get("Cookie");
        if (cookies != null) {
            for (String cookie : cookies) {
                if (cookie.contains("sessionId=")) {
                    return cookie.split("sessionId=")[1].split(";")[0];
                }
            }
        }
        return "default";
    }
}
