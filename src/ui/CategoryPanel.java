package ui;

import controller.AdminController;
import controller.ProductController;
import model.Product;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** A browseable overview of the bakery's categories and their products. */
public class CategoryPanel extends JPanel {
    private final String returnPage;
    private final JPanel categoryCards = new JPanel(new GridLayout(0, 3, 14, 14));

    public CategoryPanel(MainFrame frame, String returnPage) {
        this.returnPage = returnPage;
        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);
        JButton back = Theme.yellowButton("Back to Dashboard");
        add(UI.header("Bakery Categories", back), BorderLayout.NORTH);

        JPanel intro = new JPanel(new BorderLayout(0, 5));
        intro.setOpaque(false);
        intro.add(UI.label("Find something delicious", Theme.heading(), Theme.INK), BorderLayout.NORTH);
        intro.add(UI.label("Browse each category and see what's fresh in our bakery.",
                Theme.normal(), Theme.MUTED), BorderLayout.CENTER);

        categoryCards.setOpaque(false);
        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(20, 24, 22, 24));
        content.add(intro, BorderLayout.NORTH);
        content.add(UI.scroll(categoryCards), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        back.addActionListener(e -> frame.showPage(this.returnPage));
        refresh();
    }

    private void refresh() {
        categoryCards.removeAll();
        try {
            Map<String, CategoryInfo> categories = new LinkedHashMap<String, CategoryInfo>();
            for (String name : AdminController.getList(AdminController.CATEGORIES)) {
                if (name != null && !name.trim().isEmpty()) {
                    categories.putIfAbsent(key(name), new CategoryInfo(name));
                }
            }
            List<Product> products = ProductController.getAll();
            for (Product product : products) {
                if (product.category == null || product.category.trim().isEmpty()) continue;
                String key = key(product.category);
                CategoryInfo info = categories.get(key);
                if (info == null) {
                    info = new CategoryInfo(product.category);
                    categories.put(key, info);
                }
                info.products.add(product);
            }

            if (categories.isEmpty()) {
                RoundPanel empty = new RoundPanel(new BorderLayout(), Theme.CARD);
                empty.add(UI.label("No categories are available yet.", Theme.normal(), Theme.MUTED),
                        BorderLayout.CENTER);
                categoryCards.setLayout(new BorderLayout());
                categoryCards.add(empty, BorderLayout.NORTH);
            } else {
                categoryCards.setLayout(new GridLayout(0, 3, 14, 14));
                for (CategoryInfo info : categories.values()) categoryCards.add(categoryCard(info));
            }
        } catch (RuntimeException ex) {
            UI.info(this, ex.getMessage());
        }
        categoryCards.revalidate();
        categoryCards.repaint();
    }

    private JComponent categoryCard(CategoryInfo info) {
        RoundPanel card = new RoundPanel(new BorderLayout(0, 12), Theme.CARD);
        card.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        JPanel heading = new JPanel(new BorderLayout(12, 0));
        heading.setOpaque(false);
        RoundPanel badge = new RoundPanel(new GridBagLayout(), Theme.TILE);
        badge.setPreferredSize(new Dimension(48, 48));
        badge.add(UI.label(info.name.substring(0, 1).toUpperCase(Locale.ROOT),
                Theme.font(Font.BOLD, 20), Theme.BLUE));
        heading.add(badge, BorderLayout.WEST);

        JPanel title = new JPanel(new GridLayout(0, 1, 0, 3));
        title.setOpaque(false);
        title.add(UI.label(info.name, Theme.bold(), Theme.INK));
        title.add(UI.label(info.products.size() + (info.products.size() == 1 ? " product" : " products"),
                Theme.small(), Theme.BLUE));
        heading.add(title, BorderLayout.CENTER);
        card.add(heading, BorderLayout.NORTH);

        JPanel examples = new JPanel(new GridLayout(0, 1, 0, 5));
        examples.setOpaque(false);
        int shown = Math.min(3, info.products.size());
        for (int i = 0; i < shown; i++) {
            Product product = info.products.get(i);
            examples.add(UI.label(product.name + "  -  Rs. " + product.price, Theme.small(), Theme.MUTED));
        }
        if (info.products.isEmpty()) {
            examples.add(UI.label("No products in this category yet.", Theme.small(), Theme.MUTED));
        } else if (info.products.size() > shown) {
            examples.add(UI.label("and " + (info.products.size() - shown) + " more",
                    Theme.small(), Theme.MUTED));
        }
        card.add(examples, BorderLayout.CENTER);
        return card;
    }

    private String key(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }

    private static class CategoryInfo {
        final String name;
        final List<Product> products = new ArrayList<Product>();

        CategoryInfo(String name) {
            this.name = name;
        }
    }
}
