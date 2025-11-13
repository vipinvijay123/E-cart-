package model;

import dao.ProductDAO;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class Cart {
    private static Map<String, Cart> sessions = new HashMap<>();
    private ArrayList<model.Product> cartItems;

    private Cart() {
        cartItems = new ArrayList<>();
    }

    public static Cart getInstance(String sessionId) {
        if (sessionId == null || sessionId.isEmpty()) {
            sessionId = "default";
        }
        return sessions.computeIfAbsent(sessionId, k -> new Cart());
    }

    // Keep for backward compatibility, but deprecated
    public static Cart getInstance() {
        return getInstance("default");
    }

    public void addQuantity(int productId, int quantity, ProductDAO productDAO) {
        for (model.Product p : cartItems) {
            if (p.getId() == productId) {
                p.setQuantity(p.getQuantity() + quantity);
                System.out.println("Updated quantity for: " + p.getName());
                return;
            }
        }
        // Add new product - create a copy to avoid modifying original
        model.Product product = null;
        if (productDAO != null) {
            product = productDAO.getProductById(productId);
        }
        if (product != null) {
            model.Product cartProduct;
            if (product.getCategory().equalsIgnoreCase("Electronics")) {
                cartProduct = new model.Electronics(product.getId(), product.getName(), product.getCategory(), product.getPrice(), quantity);
            } else {
                cartProduct = new model.Grocery(product.getId(), product.getName(), product.getCategory(), product.getPrice(), quantity);
            }
            cartItems.add(cartProduct);
            System.out.println("Added to cart: " + cartProduct.getName());
        }
    }

    public void setQuantity(int productId, int quantity, ProductDAO productDAO) {
        for (model.Product p : cartItems) {
            if (p.getId() == productId) {
                p.setQuantity(quantity);
                System.out.println("Set quantity for: " + p.getName());
                return;
            }
        }
        // If not found, add new with quantity - create a copy
        model.Product product = null;
        if (productDAO != null) {
            product = productDAO.getProductById(productId);
        }
        if (product != null) {
            model.Product cartProduct;
            if (product.getCategory().equalsIgnoreCase("Electronics")) {
                cartProduct = new model.Electronics(product.getId(), product.getName(), product.getCategory(), product.getPrice(), quantity);
            } else {
                cartProduct = new model.Grocery(product.getId(), product.getName(), product.getCategory(), product.getPrice(), quantity);
            }
            cartItems.add(cartProduct);
            System.out.println("Added to cart: " + cartProduct.getName());
        }
    }

    // Keep for backward compatibility, but deprecated
    public void addProduct(model.Product product) {
        cartItems.add(product);
        System.out.println("Added to cart: " + product.getName());
    }

    public void removeProduct(int productId) {
        cartItems.removeIf(p -> p.getId() == productId);
        System.out.println("Removed product with ID: " + productId);
    }

    public double getCartTotal() {
        double total = 0.0;
        for (model.Product p : cartItems) {
            total += p.getPrice() * p.getQuantity();
        }
        return total;
    }

    public void listCartItems() {
        if (cartItems.isEmpty()) {
            System.out.println("Cart is empty");
            return;
        }
        System.out.println("Cart Items:");
        for (model.Product p : cartItems) {
            System.out.println("- " + p.getName() + " | Quantity: " + p.getQuantity() + " | Price: ?" + (p.getPrice() * p.getQuantity()));
        }
        System.out.println("Total: ?" + getCartTotal());
    }

    public ArrayList<model.Product> getCartItems() {
        return cartItems;
    }

    public void clearCart() {
        cartItems.clear();
    }
}


