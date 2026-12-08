
package sample.model;

public class Medicine {

    private int id;
    private String name;
    private double price;
    private int quantity;

    // Constructor for adding a new medicine
    public Medicine(String name, double price, int quantity) {
        this.id = 0;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    // Constructor for loading medicine from database
    public Medicine(int id, String name, double price, int quantity) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }
}
