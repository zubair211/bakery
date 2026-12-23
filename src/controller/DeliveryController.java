package controller;

import dao.OrderDAO;
import model.BakeryOrder;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** BUSINESS TIER - the delivery flow: Order Placed -> Out for Delivery -> Delivered (supplier only). */
public class DeliveryController {
    public static final String PLACED = "Order Placed";
    public static final String PREPARING = "Preparing";
    public static final String READY = "Ready for Delivery";
    public static final String OUT = "Out for Delivery";
    public static final String DELIVERED = "Delivered";
    public static final String ADVANCE_PREFIX = "Advance Booking: ";

    private static final DateTimeFormatter DATE_IN =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);

    public static void updateStatus(BakeryOrder order, String newStatus) {
        AuthController.requireRole("supplier");
        if (order == null) throw new IllegalArgumentException("Order not found.");
        if (!PREPARING.equals(newStatus) && !READY.equals(newStatus) && !OUT.equals(newStatus) && !DELIVERED.equals(newStatus))
            throw new IllegalArgumentException("Invalid delivery status.");
        BakeryOrder saved = OrderDAO.findById(order.id);
        if (saved == null) throw new IllegalArgumentException("Order not found.");
        String current = saved.status;
        if (DELIVERED.equals(current)) throw new IllegalArgumentException("Order #" + order.id + " is already delivered and cannot be changed.");
        if (newStatus.equals(current)) throw new IllegalArgumentException("Order #" + order.id + " is already marked as: " + current + ".");

        boolean advance = current != null && current.startsWith(ADVANCE_PREFIX);
        if (advance) {
            LocalDate date = bookingDateOf(current);
            if (date != null && date.isAfter(LocalDate.now()))
                throw new IllegalArgumentException("This order is booked for " + current.substring(ADVANCE_PREFIX.length()) + ". It cannot be prepared before that date.");
            current = PLACED;
        }
        String expected;
        if (PREPARING.equals(newStatus)) expected = PLACED;
        else if (READY.equals(newStatus)) expected = PREPARING;
        else if (OUT.equals(newStatus)) expected = READY;
        else expected = OUT;
        if (!expected.equals(current))
            throw new IllegalArgumentException("Order #" + order.id + " must be \"" + expected + "\" before it can be changed to \"" + newStatus + "\".");
        OrderDAO.updateStatus(order.id, newStatus);
        order.status = newStatus;
    }

    private static LocalDate bookingDateOf(String status) {
        try {
            return LocalDate.parse(status.substring(ADVANCE_PREFIX.length()).trim(), DATE_IN);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }
}
