package controller;

import dao.ListDAO;
import dao.OrderDAO;
import dao.ProductDAO;
import model.Product;

import java.util.List;

/** BUSINESS TIER - the product list: viewing, adding (admin) and removing (admin). */
public class ProductController {
    public static final int MAX_PRICE = 100000;
    public static final int MAX_NAME = 40;
    public static final int MAX_CATEGORY = 30;

    /** Every product on the menu (anyone may look, including guests). */
    public static List<Product> getAll() {
        return ProductDAO.findAll();
    }

    public static int count() {
        return ProductDAO.count();
    }

    /** Returns the product at the selected position, or fails if nothing valid is selected. */
    public static Product get(int index) {
        List<Product> products = ProductDAO.findAll();
        if (index < 0 || index >= products.size()) {
            throw new IllegalArgumentException("Please select a product first.");
        }
        return products.get(index);
    }

    public static Product add(String name, String category, String priceText) {
        AuthController.requireRole("admin");
        name = name == null ? "" : name.trim();
        category = category == null ? "" : category.trim();
        priceText = priceText == null ? "" : priceText.trim();

        if (name.isEmpty() || category.isEmpty() || priceText.isEmpty()) {
            throw new IllegalArgumentException("Enter a product name, category and price.");
        }
        if (name.length() > MAX_NAME) {
            throw new IllegalArgumentException("Product name can be at most " + MAX_NAME + " characters.");
        }
        if (category.length() > MAX_CATEGORY) {
            throw new IllegalArgumentException("Category can be at most " + MAX_CATEGORY + " characters.");
        }
        int price;
        try {
            price = Integer.parseInt(priceText);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Price must be a whole number, for example 250.");
        }
        if (price <= 0 || price > MAX_PRICE) {
            throw new IllegalArgumentException("Price must be between Rs. 1 and Rs. " + MAX_PRICE + ".");
        }
        Product existing = ProductDAO.findByName(name);
        if (existing != null) {
            throw new IllegalArgumentException("A product named \"" + existing.name + "\" already exists.");
        }

        // Reuse the existing spelling of a category instead of creating "cakes" next to "Cakes".
        String finalCategory = category;
        boolean known = false;
        for (String c : ListDAO.findAll(ListDAO.CATEGORY)) {
            if (c.equalsIgnoreCase(category)) {
                finalCategory = c;
                known = true;
                break;
            }
        }
        if (!known) ListDAO.insert(ListDAO.CATEGORY, category);

        Product product = new Product(name, finalCategory, price);
        ProductDAO.insert(product);
        return product;
    }


    /** Updates a selected product while preserving the admin-only permission check. */
    public static Product update(int index, String name, String category, String priceText) {
        AuthController.requireRole("admin");
        Product old = get(index);
        name = name == null ? "" : name.trim();
        category = category == null ? "" : category.trim();
        priceText = priceText == null ? "" : priceText.trim();
        if (name.isEmpty() || category.isEmpty() || priceText.isEmpty())
            throw new IllegalArgumentException("Enter a product name, category and price.");
        if (name.length() > MAX_NAME || category.length() > MAX_CATEGORY)
            throw new IllegalArgumentException("Product name or category is too long.");
        int price;
        try { price = Integer.parseInt(priceText); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException("Price must be a whole number, for example 250."); }
        if (price < 1 || price > MAX_PRICE) throw new IllegalArgumentException("Price must be between Rs. 1 and Rs. " + MAX_PRICE + ".");
        Product duplicate = ProductDAO.findByName(name);
        if (duplicate != null && !duplicate.name.equalsIgnoreCase(old.name))
            throw new IllegalArgumentException("Another product already uses that name.");
        String finalCategory = category;
        boolean knownCategory = false;
        for (String c : ListDAO.findAll(ListDAO.CATEGORY)) {
            if (c.equalsIgnoreCase(category)) { finalCategory = c; knownCategory = true; break; }
        }
        if (!knownCategory) ListDAO.insert(ListDAO.CATEGORY, category);
        Product updated = new Product(name, finalCategory, price);
        ProductDAO.updateByName(old.name, updated);
        return updated;
    }

    /** Removes a product, unless a customer still has an undelivered order for it. */
    public static void remove(int index) {
        AuthController.requireRole("admin");
        Product product = get(index);
        int blockingOrder = OrderDAO.findIdByProductNotStatus(product.name, DeliveryController.DELIVERED);
        if (blockingOrder != -1) {
            throw new IllegalArgumentException("\"" + product.name + "\" cannot be removed because Order #"
                    + blockingOrder + " for it is not delivered yet.");
        }
        ProductDAO.deleteByName(product.name);
    }
}
