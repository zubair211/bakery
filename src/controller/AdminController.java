package controller;

import dao.ListDAO;

import java.util.List;

/** BUSINESS TIER - the admin's text lists: categories, delivery areas, discounts and deals. */
public class AdminController {
    public static final int MAX_ITEM_LENGTH = 60;

    public static final String CATEGORIES = "Categories";
    public static final String AREAS = "Delivery Areas";
    public static final String DISCOUNTS = "Discounts";
    public static final String DEALS = "Deals";

    private static String typeOf(String title) {
        switch (title) {
            case CATEGORIES: return ListDAO.CATEGORY;
            case AREAS: return ListDAO.AREA;
            case DISCOUNTS: return ListDAO.DISCOUNT;
            case DEALS: return ListDAO.DEAL;
            default: throw new IllegalArgumentException("Unknown list: " + title);
        }
    }

    /** The items of one list (anyone may look at categories and delivery areas). */
    public static List<String> getList(String title) {
        return ListDAO.findAll(typeOf(title));
    }

    /** Removes an item from an admin-managed list. */
    public static void removeFromList(String title, String value) {
        AuthController.requireRole("admin");
        String type = typeOf(title);
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException("Select an item to remove.");
        if (ListDAO.AREA.equals(type) && ListDAO.findAll(type).size() <= 1)
            throw new IllegalArgumentException("Keep at least one delivery area in the list.");
        ListDAO.delete(type, value);
    }

    /** Adds one item to a list after checking it is not empty, too long or a duplicate. */
    public static String addToList(String title, String value) {
        AuthController.requireRole("admin");
        String type = typeOf(title);
        value = value == null ? "" : value.trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Enter a value to add to " + title + ".");
        }
        if (value.length() > MAX_ITEM_LENGTH) {
            throw new IllegalArgumentException("Each item can be at most " + MAX_ITEM_LENGTH + " characters.");
        }
        for (String existing : ListDAO.findAll(type)) {
            if (existing.equalsIgnoreCase(value)) {
                throw new IllegalArgumentException(title + " already contains \"" + existing + "\".");
            }
        }
        ListDAO.insert(type, value);
        return value;
    }
}
