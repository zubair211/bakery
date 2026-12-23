package ui;

import model.*;
import controller.*;
import javax.swing.*;
import java.awt.*;

public class AdminPanel extends JPanel {
    private final ProductGrid products = new ProductGrid(true);
    private final JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));

    public AdminPanel(MainFrame frame) {
        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);
        JButton orders = Theme.yellowButton("View Orders");
        JButton logout = Theme.outlineButton("Logout");
        add(UI.header("Admin Dashboard", orders, logout), BorderLayout.NORTH);

        stats.setOpaque(false);
        JPanel summary = new JPanel(new BorderLayout(0, 5));
        summary.setOpaque(false);
        summary.add(UI.label("Welcome to your bakery", Theme.heading(), Theme.INK), BorderLayout.NORTH);
        summary.add(UI.label("A quick overview of your products, orders and store settings.",
                Theme.normal(), Theme.MUTED), BorderLayout.CENTER);

        JPanel overview = new JPanel(new BorderLayout(0, 14));
        overview.setOpaque(false);
        overview.add(summary, BorderLayout.NORTH);
        overview.add(stats, BorderLayout.CENTER);

        JPanel productSection = new JPanel(new BorderLayout(0, 8));
        productSection.setOpaque(false);
        JPanel productHeading = new JPanel(new BorderLayout());
        productHeading.setOpaque(false);
        productHeading.add(UI.label("Product catalog", Theme.heading(), Theme.INK), BorderLayout.WEST);
        productHeading.add(UI.label("Select a product to edit or remove it.", Theme.small(), Theme.MUTED),
                BorderLayout.EAST);
        productSection.add(productHeading, BorderLayout.NORTH);
        RoundPanel productSurface = new RoundPanel(new BorderLayout(), Theme.CARD);
        productSurface.add(UI.scroll(products), BorderLayout.CENTER);
        productSection.add(productSurface, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);
        center.add(overview, BorderLayout.NORTH);
        center.add(productSection, BorderLayout.CENTER);

        JButton add = Theme.button("Add Product");
        JButton edit = Theme.outlineButton("Edit Selected Product");
        JButton remove = Theme.dangerButton("Remove Product");
        JButton viewCategories = Theme.outlineButton("View Categories");
        JButton categories = Theme.outlineButton("Manage Categories");
        JButton areas = Theme.outlineButton("Manage Delivery Areas");
        JButton discount = Theme.outlineButton("Manage Discounts");
        JButton deals = Theme.outlineButton("Manage Deals");
        RoundPanel tools = new RoundPanel(new GridBagLayout(), Theme.CARD);
        UI.addRow(tools, UI.label("Catalog", Theme.heading(), Theme.INK), 0);
        UI.addRow(tools, add, 12);
        UI.addRow(tools, edit, 8);
        UI.addRow(tools, remove, 8);
        UI.addRow(tools, viewCategories, 8);
        UI.addRow(tools, categories, 8);
        UI.addRow(tools, UI.label("Store settings", Theme.bold(), Theme.MUTED), 20);
        UI.addRow(tools, areas, 8);
        UI.addRow(tools, discount, 8);
        UI.addRow(tools, deals, 8);
        JPanel side = new JPanel(new BorderLayout());
        side.setOpaque(false);
        side.add(tools, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(18, 0));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 22));
        body.add(center, BorderLayout.CENTER);
        body.add(side, BorderLayout.EAST);
        add(body, BorderLayout.CENTER);

        add.addActionListener(e -> addProduct());
        edit.addActionListener(e -> editProduct());
        remove.addActionListener(e -> removeProduct());
        viewCategories.addActionListener(e -> frame.showPage("categories"));
        categories.addActionListener(e -> manageTextList(AdminController.CATEGORIES));
        areas.addActionListener(e -> manageTextList(AdminController.AREAS));
        discount.addActionListener(e -> manageTextList(AdminController.DISCOUNTS));
        deals.addActionListener(e -> manageTextList(AdminController.DEALS));
        orders.addActionListener(e -> {
            try {
                StringBuilder s = new StringBuilder();
                for (BakeryOrder o : OrderController.allOrders()) s.append(o).append("\nAddress: ").append(o.address).append("\n\n");
                UI.info(this, s.length() == 0 ? "No orders yet." : s.toString().trim());
            } catch (RuntimeException ex) {
                UI.info(this, ex.getMessage());
            }
        });
        logout.addActionListener(e -> frame.showPage("welcome"));
        refresh();
    }

    private void refresh() {
        products.refresh();
        stats.removeAll();
        try {
            addStats();
        } catch (RuntimeException ex) {
            UI.info(this, ex.getMessage());
        }
        stats.revalidate();
        stats.repaint();
    }

    private void addStats() {
        long sales = OrderController.totalSales();
        stats.add(stat("Products", String.valueOf(ProductController.count())));
        stats.add(stat("Orders", String.valueOf(OrderController.orderCount())));
        stats.add(stat("Order value", "Rs. " + sales));
        stats.add(stat("Delivery areas", String.valueOf(AdminController.getList(AdminController.AREAS).size())));
    }

    private JComponent stat(String name, String value) {
        RoundPanel box = new RoundPanel(new GridLayout(2, 1, 0, 4), Theme.CARD);
        box.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        box.add(UI.label(name, Theme.small(), Theme.MUTED));
        box.add(UI.label(value, Theme.heading(), Theme.BLUE));
        return box;
    }

    private void addProduct() {
        JTextField name = UI.style(new JTextField(22));
        JTextField category = UI.style(new JTextField(22));
        JTextField price = UI.style(new JTextField(22));
        JPanel fields = new JPanel(new GridLayout(0, 1, 0, 5));
        fields.setOpaque(false);
        fields.add(UI.label("Product name:")); fields.add(name);
        fields.add(UI.label("Category:")); fields.add(category);
        fields.add(UI.label("Price (Rs):")); fields.add(price);
        if (!UI.form(this, "Add Product", fields, "Add")) return;
        try {
            ProductController.add(name.getText(), category.getText(), price.getText());
            refresh();
        } catch (RuntimeException ex) {
            UI.info(this, ex.getMessage());
        }
    }

    private void editProduct() {
        try {
            Product selected = ProductController.get(products.getSelectedIndex());
            JTextField name = UI.style(new JTextField(selected.name, 22));
            JTextField category = UI.style(new JTextField(selected.category, 22));
            JTextField price = UI.style(new JTextField(String.valueOf(selected.price), 22));
            JPanel fields = new JPanel(new GridLayout(0, 1, 0, 5));
            fields.setOpaque(false);
            fields.add(UI.label("Product name:")); fields.add(name);
            fields.add(UI.label("Category:")); fields.add(category);
            fields.add(UI.label("Price (Rs):")); fields.add(price);
            if (!UI.form(this, "Edit Product", fields, "Save Changes")) return;
            ProductController.update(products.getSelectedIndex(), name.getText(), category.getText(), price.getText());
            refresh();
            UI.info(this, "Product updated successfully.");
        } catch (RuntimeException ex) { UI.info(this, ex.getMessage()); }
    }

    private void removeProduct() {
        try {
            ProductController.remove(products.getSelectedIndex());
            refresh();
        } catch (RuntimeException ex) {
            UI.info(this, ex.getMessage());
        }
    }

    private void manageTextList(String title) {
        Object[] actions = {"Add item", "Remove item", "Cancel"};
        int action = JOptionPane.showOptionDialog(this, "Manage " + title.toLowerCase(), title,
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, actions, actions[0]);
        try {
            if (action == 0) {
                String value = UI.ask(this, "Enter a new " + title.toLowerCase() + " item:");
                if (value != null && !value.trim().isEmpty()) AdminController.addToList(title, value);
            } else if (action == 1) {
                java.util.List<String> values = AdminController.getList(title);
                if (values.isEmpty()) { UI.info(this, "There are no items to remove."); return; }
                String selected = (String) JOptionPane.showInputDialog(this, "Select an item to remove:",
                        "Remove " + title, JOptionPane.QUESTION_MESSAGE, null, values.toArray(), values.get(0));
                if (selected != null) AdminController.removeFromList(title, selected);
            } else return;
            refresh();
            UI.info(this, title + ": " + String.join(", ", AdminController.getList(title)));
        } catch (RuntimeException ex) { UI.info(this, ex.getMessage()); }
    }
}
