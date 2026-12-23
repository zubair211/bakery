package model;

/** A product on the bakery menu. Plain data only. */
public class Product {
    public String name;
    public String category;
    public int price;

    public Product(String name, String category, int price) {
        this.name = name;
        this.category = category;
        this.price = price;
    }

    public String toString() {
        return name + " - Rs. " + price + " (" + category + ")";
    }
}
