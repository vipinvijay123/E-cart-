package payment;

import java.util.Random;

public class CardPayment implements Payment {
    private String cardNumber;

    public CardPayment(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    @Override
    public boolean processPayment(double amount) {
        System.out.println("Processing Card payment of ?" + amount);
        System.out.println("Card Number: **** **** **** " + cardNumber.substring(cardNumber.length() - 4));
        Random random = new Random();
        boolean success = random.nextInt(10) < 8;
        if (success) {
            System.out.println("Card Payment successful");
        } else {
            System.out.println("Card Payment failed");
        }
        return success;
    }

    @Override
    public String getPaymentMethod() {
        return "Card";
    }
}


