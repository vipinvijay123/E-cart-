package model;

public class Electronics extends Product {

    public Electronics(int id, String name, String category, double price, int quantity) {
        super(id, name, category, price, quantity);
    }

    public Electronics(int id, String name, String category, double price, int quantity, String imageUrl) {
        super(id, name, category, price, quantity, imageUrl);
    }

    @Override
    public void displayProductInfo() {
        System.out.println("Electronics Product");
        System.out.println("ID: " + id);
        System.out.println("Name: " + name);
        System.out.println("Category: " + category);
        System.out.println("Price: ?" + price);
        System.out.println("Stock: " + quantity);
        System.out.println("Note: Electronic items support SDG 12 through responsible consumption and recycling");
    }
}


