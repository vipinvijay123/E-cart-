package utils;

import model.Cart;
import model.Product;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class InvoiceGenerator {

    public static void generateInvoice(int orderId, double totalAmount, String paymentMethod) {
        Cart cart = Cart.getInstance();
        String fileName = "invoice_" + orderId + ".txt";
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write("E-COMMERCE INVOICE\n");
            writer.write("SDG 12: Responsible Consumption and Production\n");
            writer.write("==============================================\n\n");
            writer.write("Order ID: " + orderId + "\n");
            writer.write("Date: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + "\n\n");
            writer.write("Items:\n");
            writer.write("----------------------------------------------\n");
            for (Product p : cart.getCartItems()) {
                writer.write(String.format("%-30s x%d  ?%.2f\n", p.getName(), p.getQuantity(), p.getPrice() * p.getQuantity()));
            }
            writer.write("----------------------------------------------\n");
            writer.write(String.format("Total Amount: ?%.2f\n", totalAmount));
            writer.write("Payment Method: " + paymentMethod + "\n\n");
            writer.write("Thank you for shopping responsibly!\n");
            writer.write("Remember: Reduce, Reuse, Recycle\n");
            System.out.println("Invoice generated: " + fileName);
        } catch (IOException e) {
            System.err.println("Error generating invoice: " + e.getMessage());
        }
    }
}


