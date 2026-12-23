package model;

/** One product line inside a multi-product bakery order. */
public class OrderItem {
    public String product;
    public int quantity;
    public int unitPrice;
    public int lineTotal;

    public OrderItem(String product, int quantity, int unitPrice) {
        this.product = product; this.quantity = quantity; this.unitPrice = unitPrice;
        this.lineTotal = quantity * unitPrice;
    }
}
