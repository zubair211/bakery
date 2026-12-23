package controller;

import dao.ListDAO;
import dao.OrderDAO;
import dao.ProductDAO;
import model.BakeryOrder;
import model.Product;
import model.OrderItem;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.regex.Pattern;

/** BUSINESS TIER - placing orders (customer) and viewing them (customer and admin). */
public class OrderController {
    public static final String PAY_COD = "Cash on Delivery";
    public static final String PAY_ONLINE = "Online Payment";

    public static final int MAX_QUANTITY = 100;
    public static final int MAX_BOOKING_DAYS = 90;
    public static final int MAX_NAME = 50;
    public static final int MIN_ADDRESS = 5;
    public static final int MAX_ADDRESS = 120;

    /** Booking dates are typed like 20-12-2026 (a single digit day or month is accepted too). */
    private static final DateTimeFormatter DATE_IN =
            DateTimeFormatter.ofPattern("d-M-uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter DATE_OUT = DateTimeFormatter.ofPattern("dd-MM-uuuu");
    private static final Pattern REFERENCE = Pattern.compile("[A-Za-z0-9_-]{4,30}");
    private static final Pattern NAME_PATTERN = Pattern.compile("[\\p{L} .'-]+");

    /** Quantity must be a whole number from 1 to MAX_QUANTITY. */
    public static int parseQuantity(String text) {
        try {
            int q = Integer.parseInt(text == null ? "" : text.trim());
            if (q < 1 || q > MAX_QUANTITY) throw new NumberFormatException();
            return q;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Enter a valid quantity between 1 and " + MAX_QUANTITY + ".");
        }
    }

    public static int calculateTotal(Product product, int quantity) {
        return product.price * quantity;
    }

    public static String validateCustomerName(String name) {
        name = name == null ? "" : name.trim();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Enter the customer name.");
        }
        if (name.length() > MAX_NAME || !NAME_PATTERN.matcher(name).matches()) {
            throw new IllegalArgumentException("Enter a valid customer name (letters only, up to " + MAX_NAME + " characters).");
        }
        return name;
    }

    /** Delivery must be selected from the exact area list managed by the admin. */
    public static String validateAddress(String address) {
        address = address == null ? "" : address.trim();
        if (address.isEmpty()) throw new IllegalArgumentException("Select a delivery area.");
        List<String> areas = ListDAO.findAll(ListDAO.AREA);
        for (String area : areas) if (area.equalsIgnoreCase(address)) return area;
        throw new IllegalArgumentException(areas.isEmpty()
                ? "No delivery areas are available. Please contact the bakery."
                : "Choose one of the available delivery areas: " + String.join(", ", areas) + ".");
    }

    /** Parses an advance booking date. It must be after today and within MAX_BOOKING_DAYS days. */
    public static LocalDate parseBookingDate(String text) {
        LocalDate date;
        try {
            date = LocalDate.parse(text == null ? "" : text.trim(), DATE_IN);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Enter a real date like 20-12-2026 (day-month-year).");
        }
        LocalDate today = LocalDate.now();
        if (!date.isAfter(today)) {
            throw new IllegalArgumentException("The booking date must be after today.");
        }
        if (date.isAfter(today.plusDays(MAX_BOOKING_DAYS))) {
            throw new IllegalArgumentException("Advance bookings can be made up to " + MAX_BOOKING_DAYS + " days ahead.");
        }
        return date;
    }

    /** A demo online payment needs a 4 to 30 character reference that has not been used before. */
    public static String validateReference(String reference) {
        reference = reference == null ? "" : reference.trim();
        if (!REFERENCE.matcher(reference).matches()) {
            throw new IllegalArgumentException("The transaction reference must be 4 to 30 letters or numbers, without spaces.");
        }
        int usedBy = OrderDAO.findIdByPaymentText("(Ref: " + reference + ")");
        if (usedBy != -1) {
            throw new IllegalArgumentException("This transaction reference was already used for Order #" + usedBy + ".");
        }
        return reference;
    }

    /** Checks the product, customer name, quantity and address. Returns the validated quantity. */
    public static int validateBasics(Product product, String customerName, String quantityText, String address) {
        AuthController.requireRole("customer");
        if (product == null || ProductDAO.findByName(product.name) == null) {
            throw new IllegalArgumentException("This product is not available. Please select another one.");
        }
        validateCustomerName(customerName);
        int quantity = parseQuantity(quantityText);
        validateAddress(address);
        return quantity;
    }

    /**
     * Validates everything again and then saves the order.
     * @param bookingDate null for a normal order, or the typed booking date for an advance booking
     * @param reference   the demo transaction reference, used only for online payment
     */
    public static BakeryOrder placeOrder(Product product, String customerName, String quantityText, String address,
                                         String paymentMethod, String reference, String bookingDate) {
        int quantity = validateBasics(product, customerName, quantityText, address);
        String name = validateCustomerName(customerName);
        String addr = validateAddress(address);

        String payment;
        if (PAY_COD.equals(paymentMethod)) {
            payment = PAY_COD;
        } else if (PAY_ONLINE.equals(paymentMethod)) {
            payment = PAY_ONLINE + " (Ref: " + validateReference(reference) + ")";
        } else {
            throw new IllegalArgumentException("Choose a payment method.");
        }

        String status = null;
        if (bookingDate != null) {
            status = DeliveryController.ADVANCE_PREFIX + parseBookingDate(bookingDate).format(DATE_OUT);
        }

        // Use the price saved in the database, in case the admin changed it after the menu was shown.
        Product current = ProductDAO.findByName(product.name);
        BakeryOrder order = new BakeryOrder(0, name, current.name, quantity,
                calculateTotal(current, quantity), addr, payment);
        order.username = AuthController.currentUsername();
        if (status != null) order.status = status;
        order.id = OrderDAO.insert(order);
        return order;
    }

    /** Places a cart containing one or more products as a single order. */
    public static BakeryOrder placeCartOrder(List<OrderItem> cart, String customerName, String area,
                                              String paymentMethod, String reference, String bookingDate) {
        AuthController.requireRole("customer");
        String name = validateCustomerName(customerName);
        String deliveryArea = validateAddress(area);
        if (cart == null || cart.isEmpty()) throw new IllegalArgumentException("Your cart is empty. Add products first.");

        List<OrderItem> checked = new java.util.ArrayList<OrderItem>();
        int total = 0, quantity = 0;
        for (OrderItem line : cart) {
            Product current = line == null ? null : ProductDAO.findByName(line.product);
            if (current == null) throw new IllegalArgumentException("A product in your cart is no longer available.");
            if (line.quantity < 1 || line.quantity > MAX_QUANTITY) throw new IllegalArgumentException("Each product quantity must be between 1 and " + MAX_QUANTITY + ".");
            OrderItem item = new OrderItem(current.name, line.quantity, current.price);
            checked.add(item);
            total = Math.addExact(total, item.lineTotal);
            quantity = Math.addExact(quantity, item.quantity);
        }

        String payment;
        if (PAY_COD.equals(paymentMethod)) payment = PAY_COD;
        else if (PAY_ONLINE.equals(paymentMethod)) payment = PAY_ONLINE + " (Ref: " + validateReference(reference) + ")";
        else throw new IllegalArgumentException("Choose a payment method.");

        String status = DeliveryController.PLACED;
        if (bookingDate != null) status = DeliveryController.ADVANCE_PREFIX + parseBookingDate(bookingDate).format(DATE_OUT);
        String productSummary = checked.size() == 1 ? checked.get(0).product : "Multiple items (" + checked.size() + ")";
        BakeryOrder order = new BakeryOrder(0, name, productSummary, quantity, total, deliveryArea, payment);
        order.username = AuthController.currentUsername();
        order.status = status;
        order.items = checked;
        order.id = OrderDAO.insert(order, checked);
        return order;
    }

    /** Only the logged-in customer's own orders. */
    public static List<BakeryOrder> ordersForCurrentCustomer() {
        AuthController.requireRole("customer");
        return OrderDAO.findByUsername(AuthController.currentUsername());
    }

    /** Customers may cancel only their own orders that have not entered preparation. */
    public static void cancelCurrentCustomerOrder(int orderId) {
        AuthController.requireRole("customer");
        BakeryOrder order = OrderDAO.findById(orderId);
        if (order == null || !AuthController.currentUsername().equalsIgnoreCase(order.username))
            throw new IllegalArgumentException("Order not found in your order history.");
        boolean cancellable = DeliveryController.PLACED.equals(order.status)
                || (order.status != null && order.status.startsWith(DeliveryController.ADVANCE_PREFIX));
        if (!cancellable) throw new IllegalArgumentException("This order can no longer be cancelled because preparation or delivery has started.");
        OrderDAO.updateStatus(orderId, "Cancelled");
    }

    /** Every order. Admin only. */
    public static List<BakeryOrder> allOrders() {
        AuthController.requireRole("admin");
        return OrderDAO.findAll();
    }

    /** Every order, for the delivery dashboard. Supplier only. */
    public static List<BakeryOrder> ordersForSupplier() {
        AuthController.requireRole("supplier");
        return OrderDAO.findAll();
    }

    public static int orderCount() {
        return OrderDAO.count();
    }

    public static long totalSales() {
        return OrderDAO.sumTotal();
    }
}
