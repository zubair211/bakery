git switch noumanpackage ui;

import model.*;
import controller.*;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Customer dashboard: product selection, real multi-item cart and order history. */
public class CustomerPanel extends JPanel {
    private final ProductGrid products = new ProductGrid(true);
    private final JLabel chosen = UI.label("Click a product to select it", Theme.bold(), Theme.BLUE);
    private final JTextField quantity = new JTextField("1", 5);
    private final JTextField customer = new JTextField(18);
    private final JComboBox<String> deliveryArea = new JComboBox<String>();
    private final JComboBox<String> payment = new JComboBox<String>(
            new String[]{OrderController.PAY_COD, OrderController.PAY_ONLINE});
    private final DefaultListModel<String> cartDisplay = new DefaultListModel<String>();
    private final JList<String> cartList = new JList<String>(cartDisplay);
    private final JLabel totalLabel = UI.label("Cart total: Rs. 0", Theme.bold(), Theme.INK);
    private final List<OrderItem> cart = new ArrayList<OrderItem>();
/**nouman**/
    public CustomerPanel(MainFrame frame) {
        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);
/**nouman**/
        JButton categories = Theme.outlineButton("View Categories");
        JButton areas = Theme.outlineButton("View Delivery Areas");
        JButton myOrders = Theme.yellowButton("My Orders");
        JButton logout = Theme.outlineButton("Logout");
        add(UI.header("Customer Dashboard", categories, areas, myOrders, logout), BorderLayout.NORTH);

        JPanel left = new JPanel(new BorderLayout(0, 12));
        left.setOpaque(false);
        left.add(UI.label("Available Products", Theme.heading(), Theme.INK), BorderLayout.NORTH);
        left.add(UI.scroll(products), BorderLayout.CENTER);

        RoundPanel order = new RoundPanel(new GridBagLayout(), Theme.CARD);
        UI.addRow(order, UI.label("Your order", Theme.heading(), Theme.INK), 0);
        UI.addRow(order, chosen, 2);
        addField(order, "Customer name", UI.style(customer));
        addField(order, "Quantity to add", UI.style(quantity));
        deliveryArea.setFont(Theme.normal());
        deliveryArea.setBackground(Theme.CARD);
        addField(order, "Delivery area", deliveryArea);
        payment.setFont(Theme.normal());
        payment.setBackground(Theme.CARD);
        addField(order, "Payment method", payment);

        JButton addCart = Theme.yellowButton("Add Selected Product");
        JButton removeCart = Theme.dangerButton("Remove Selected Item");
        JButton clearCart = Theme.outlineButton("Clear Cart");
        JButton place = Theme.button("Place Order");
        JButton booking = Theme.outlineButton("Advance Booking");
        UI.addRow(order, addCart, 10);
        UI.addRow(order, UI.label("Shopping Cart", Theme.bold(), Theme.INK), 10);
        cartList.setVisibleRowCount(5);
        cartList.setFont(Theme.small());
        cartList.setBackground(Theme.BACKGROUND);
        cartList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane cartScroll = new JScrollPane(cartList);
        cartScroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        cartScroll.setPreferredSize(new Dimension(250, 110));
        UI.addRow(order, cartScroll, 4);
        UI.addRow(order, totalLabel, 5);
        UI.addRow(order, removeCart, 5);
        UI.addRow(order, clearCart, 5);
        UI.addRow(order, place, 10);
        UI.addRow(order, booking, 5);

        JPanel orderHolder = new TopAligned(order);
        JScrollPane orderScroll = UI.scroll(orderHolder);
        orderScroll.setPreferredSize(new Dimension(330, 440));
        JPanel body = new JPanel(new BorderLayout(18, 0));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(6, 24, 14, 16));
        body.add(left, BorderLayout.CENTER);
        body.add(orderScroll, BorderLayout.EAST);
        add(body, BorderLayout.CENTER);

        customer.setText(AuthController.currentFullName());
        refreshAreas();
        products.setOnSelect(() -> {
            try { chosen.setText("Selected: " + ProductController.get(products.getSelectedIndex()).name); }
            catch (RuntimeException ex) { chosen.setText("Click a product to select it"); }
        });
        addCart.addActionListener(e -> addSelectedToCart());
        removeCart.addActionListener(e -> removeSelectedFromCart());
        clearCart.addActionListener(e -> { cart.clear(); refreshCart(); });
        place.addActionListener(e -> placeOrder(false));
        booking.addActionListener(e -> placeOrder(true));
        categories.addActionListener(e -> frame.showPage("categories"));
        areas.addActionListener(e -> UI.info(this, "Delivery areas: " + String.join(", ", AdminController.getList(AdminController.AREAS))));
        myOrders.addActionListener(e -> showOrders());
        logout.addActionListener(e -> frame.showPage("welcome"));
    }

    private static class TopAligned extends JPanel implements Scrollable {
        TopAligned(JComponent content) { super(new BorderLayout()); setBackground(Theme.BACKGROUND); add(content, BorderLayout.NORTH); }
        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 16; }
        public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return r.height; }
        public boolean getScrollableTracksViewportWidth() { return true; }
        public boolean getScrollableTracksViewportHeight() { return false; }
    }

    private void addField(JPanel panel, String name, JComponent input) {
        UI.addRow(panel, UI.label(name, Theme.bold(), Theme.INK), 8);
        UI.addRow(panel, input, 3);
    }

    private void refreshAreas() {
        deliveryArea.removeAllItems();
        deliveryArea.addItem("Select delivery area");
        for (String area : AdminController.getList(AdminController.AREAS)) deliveryArea.addItem(area);
        deliveryArea.setSelectedIndex(0);
    }

    private Product selectedProduct() {
        try { return ProductController.get(products.getSelectedIndex()); }
        catch (RuntimeException ex) { UI.info(this, ex.getMessage()); return null; }
    }

    private void addSelectedToCart() {
        Product product = selectedProduct();
        if (product == null) return;
        try {
            int q = OrderController.parseQuantity(quantity.getText());
            OrderItem existing = null;
            for (OrderItem item : cart) if (item.product.equalsIgnoreCase(product.name)) { existing = item; break; }
            if (existing == null) cart.add(new OrderItem(product.name, q, product.price));
            else {
                if (existing.quantity + q > OrderController.MAX_QUANTITY)
                    throw new IllegalArgumentException("Maximum quantity for one product is " + OrderController.MAX_QUANTITY + ".");
                existing.quantity += q;
                existing.lineTotal = existing.quantity * existing.unitPrice;
            }
            refreshCart();
        } catch (RuntimeException ex) { UI.info(this, ex.getMessage()); }
    }

    private void removeSelectedFromCart() {
        int index = cartList.getSelectedIndex();
        if (index < 0) { UI.info(this, "Select a cart item to remove."); return; }
        cart.remove(index);
        refreshCart();
    }

    private void refreshCart() {
        cartDisplay.clear();
        int total = 0;
        for (OrderItem item : cart) {
            cartDisplay.addElement(item.product + " x " + item.quantity + "  = Rs. " + item.lineTotal);
            total += item.lineTotal;
        }
        totalLabel.setText("Cart total: Rs. " + total);
    }

    private void placeOrder(boolean advance) {
        String name = customer.getText();
        Object selectedArea = deliveryArea.getSelectedItem();
        String area = deliveryArea.getSelectedIndex() > 0 && selectedArea != null ? selectedArea.toString() : "";
        try {
            OrderController.validateCustomerName(name);
            OrderController.validateAddress(area);
            if (cart.isEmpty()) throw new IllegalArgumentException("Your cart is empty. Add products first.");
            String bookingDate = null;
            if (advance) {
                bookingDate = UI.ask(this, "Enter booking date (e.g. 20-12-2026):");
                if (bookingDate == null || bookingDate.trim().isEmpty()) return;
                OrderController.parseBookingDate(bookingDate);
            }
            String pay = (String) payment.getSelectedItem();
            String txn = null;
            if (OrderController.PAY_ONLINE.equals(pay)) {
                txn = UI.ask(this, "Demo online payment: enter transaction/reference ID:");
                if (txn == null || txn.trim().isEmpty()) return;
                OrderController.validateReference(txn);
            }
            BakeryOrder order = OrderController.placeCartOrder(new ArrayList<OrderItem>(cart), name, area, pay, txn, bookingDate);
            UI.info(this, "Order submitted successfully!\nOrder ID: " + order.id + "\nItems: " + cart.size() + "\nTotal: Rs. " + order.total);
            cart.clear();
            refreshCart();
        } catch (RuntimeException ex) { UI.info(this, ex.getMessage()); }
    }

    private void showOrders() {
        try {
            List<BakeryOrder> orders = OrderController.ordersForCurrentCustomer();
            if (orders.isEmpty()) { UI.info(this, "You have no orders yet."); return; }
            String[] choices = new String[orders.size()];
            for (int i = 0; i < orders.size(); i++) {
                BakeryOrder o = orders.get(i);
                choices[i] = "Order #" + o.id + " | " + o.product + " | Rs. " + o.total + " | " + o.status;
            }
            String selected = (String) JOptionPane.showInputDialog(this, "Select an order to view:", "My Orders",
                    JOptionPane.QUESTION_MESSAGE, null, choices, choices[0]);
            if (selected == null) return;
            int index = java.util.Arrays.asList(choices).indexOf(selected);
            BakeryOrder order = orders.get(index);
            String details = order + "\nDelivery area: " + order.address + "\nPayment: " + order.payment;
            boolean canCancel = DeliveryController.PLACED.equals(order.status)
                    || (order.status != null && order.status.startsWith(DeliveryController.ADVANCE_PREFIX));
            if (canCancel) {
                int action = JOptionPane.showConfirmDialog(this, details + "\n\nWould you like to cancel this order?",
                        "Order Details", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
                if (action == JOptionPane.YES_OPTION) {
                    OrderController.cancelCurrentCustomerOrder(order.id);
                    UI.info(this, "Order #" + order.id + " has been cancelled.");
                }
            } else UI.info(this, details + "\n\nCancellation is no longer available after preparation starts.");
        } catch (RuntimeException ex) { UI.info(this, ex.getMessage()); }
    }
}
