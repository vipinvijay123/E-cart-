package model;

public class Grocery extends Product {

    public Grocery(int id, String name, String category, double price, int quantity) {
        super(id, name, category, price, quantity);
    }

    public Grocery(int id, String name, String category, double price, int quantity, String imageUrl) {
        super(id, name, category, price, quantity, imageUrl);
    }

    @Override
    public void displayProductInfo() {
        System.out.println("Grocery Product");
        System.out.println("ID: " + id);
        System.out.println("Name: " + name);
        System.out.println("Category: " + category);
        System.out.println("Price: ?" + price);
        System.out.println("Stock: " + quantity);
        System.out.println("Note: Buy only what you need to reduce food waste - SDG 12");
    }
}


