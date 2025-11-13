package payment;

import java.util.Random;

public class UPIPayment implements Payment {
    private String upiId;

    public UPIPayment(String upiId) {
        this.upiId = upiId;
    }

    @Override
    public boolean processPayment(double amount) {
        System.out.println("Processing UPI payment of ?" + amount);
        System.out.println("UPI ID: " + upiId);
        Random random = new Random();
        boolean success = random.nextInt(10) < 9;
        if (success) {
            System.out.println("UPI Payment successful");
        } else {
            System.out.println("UPI Payment failed");
        }
        return success;
    }

    @Override
    public String getPaymentMethod() {
        return "UPI";
    }
}


