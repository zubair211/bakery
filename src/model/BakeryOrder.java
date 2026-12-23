package model;

import java.util.ArrayList;
import java.util.List;

/** One customer order. Plain data only. */
public class BakeryOrder {
    public int id;
    public String customer;
    public String product;
    public int quantity;
    public int total;
    public String address;
    public String payment;
    public String status;
    /** Login username of the customer who placed the order, so customers only see their own orders. */
    public String username = "";
    public List<OrderItem> items = new ArrayList<OrderItem>();

    public BakeryOrder(int id, String customer, String product, int quantity,
                       int total, String address, String payment) {
        this.id = id;
        this.customer = customer;
        this.product = product;
        this.quantity = quantity;
        this.total = total;
        this.address = address;
        this.payment = payment;
        this.status = "Order Placed";
    }

    public String toString() {
        String detail = items == null || items.isEmpty()
                ? product + " x " + quantity
                : items.stream().map(i -> i.product + " x " + i.quantity).reduce((a, b) -> a + ", " + b).orElse(product);
        return "Order #" + id + " | " + customer + " | " + detail + " | Rs. " + total + " | " + status;
    }
}
