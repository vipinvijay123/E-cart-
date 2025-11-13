package payment;

public class CashOnDelivery implements Payment {

    @Override
    public boolean processPayment(double amount) {
        System.out.println("Cash on Delivery selected for ?" + amount);
        System.out.println("Payment will be collected upon delivery");
        System.out.println("COD order confirmed");
        return true;
    }

    @Override
    public String getPaymentMethod() {
        return "Cash on Delivery";
    }
}


