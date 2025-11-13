import com.sun.net.httpserver.HttpServer;
import handlers.*;
import java.io.IOException;
import java.net.InetSocketAddress;

public class Main {
    public static void main(String[] args) {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(8083), 0);
            System.out.println("Server starting on port 8083...");

            // API endpoints
            server.createContext("/api/products", new ProductsHandler());
            server.createContext("/api/cart", new CartHandler());
            server.createContext("/api/payment", new PaymentHandler());
            server.createContext("/api/orders", new OrdersHandler());

            // Static files
            server.createContext("/", new StaticFileHandler("frontend/java-e-commerce-simulator--main"));

            server.setExecutor(null);
            server.start();
            System.out.println("Server is running. Open http://localhost:8083 in your browser.");
        } catch (IOException e) {
            System.err.println("Failed to start server: " + e.getMessage());
        }
    }
}


