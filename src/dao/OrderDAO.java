package dao;

import model.BakeryOrder;
import model.OrderItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** DATA TIER - reads and writes the orders table. No business rules here, only SQL. */
public class OrderDAO {
    private static final String COLUMNS =
            "id, customer, product, quantity, total, address, payment, status, username";

    private static BakeryOrder read(ResultSet rs) throws SQLException {
        BakeryOrder o = new BakeryOrder(rs.getInt("id"), rs.getString("customer"), rs.getString("product"),
                rs.getInt("quantity"), rs.getInt("total"), rs.getString("address"), rs.getString("payment"));
        o.status = rs.getString("status");
        String username = rs.getString("username");
        o.username = username == null ? "" : username;
        return o;
    }

    private static List<BakeryOrder> query(String sql, String param) {
        List<BakeryOrder> list = new ArrayList<BakeryOrder>();
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (param != null) ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(read(rs));
            }
            for (BakeryOrder order : list) order.items = findItems(order.id);
        } catch (SQLException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
        return list;
    }

    public static List<BakeryOrder> findAll() {
        return query("SELECT " + COLUMNS + " FROM orders ORDER BY id", null);
    }

    public static List<BakeryOrder> findByUsername(String username) {
        return query("SELECT " + COLUMNS + " FROM orders WHERE LOWER(username) = LOWER(?) ORDER BY id", username);
    }

    public static BakeryOrder findById(int id) {
        List<BakeryOrder> result = new ArrayList<BakeryOrder>();
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT " + COLUMNS + " FROM orders WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) result.add(read(rs));
            }
            if (!result.isEmpty()) result.get(0).items = findItems(id);
        } catch (SQLException e) { throw new DataAccessException(e.getMessage(), e); }
        return result.isEmpty() ? null : result.get(0);
    }

    /** Id of an order whose payment text contains this text (not case sensitive), or -1. */
    public static int findIdByPaymentText(String text) {
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT id FROM orders WHERE LOCATE(LOWER(?), LOWER(payment)) > 0 LIMIT 1")) {
            ps.setString(1, text);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }

    /** Id of an order for this product whose status is not the given one, or -1. */
    public static int findIdByProductNotStatus(String product, String status) {
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT id FROM orders WHERE LOWER(product) = LOWER(?) AND status <> ? LIMIT 1")) {
            ps.setString(1, product);
            ps.setString(2, status);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }

    public static int count() {
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM orders");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }

    public static long sumTotal() {
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COALESCE(SUM(total), 0) FROM orders");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getLong(1) : 0;
        } catch (SQLException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }

    /** Saves a legacy single-product order. */
    public static int insert(BakeryOrder o) {
        return insert(o, java.util.Collections.<OrderItem>emptyList());
    }

    /** Saves an order and all its product lines atomically. */
    public static int insert(BakeryOrder o, List<OrderItem> items) {
        String sql = "INSERT INTO orders (customer, product, quantity, total, address, payment, status, username) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DB.getConnection()) {
            c.setAutoCommit(false);
            try {
                int orderId;
                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, o.customer); ps.setString(2, o.product); ps.setInt(3, o.quantity);
                    ps.setInt(4, o.total); ps.setString(5, o.address); ps.setString(6, o.payment);
                    ps.setString(7, o.status); ps.setString(8, o.username);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("No order id was returned.");
                        orderId = keys.getInt(1);
                    }
                }
                if (items != null && !items.isEmpty()) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO order_items (order_id, product, quantity, unit_price, line_total) VALUES (?, ?, ?, ?, ?)")) {
                        for (OrderItem item : items) {
                            ps.setInt(1, orderId); ps.setString(2, item.product); ps.setInt(3, item.quantity);
                            ps.setInt(4, item.unitPrice); ps.setInt(5, item.lineTotal); ps.addBatch();
                        }
                        ps.executeBatch();
                    }
                }
                c.commit();
                return orderId;
            } catch (SQLException ex) {
                c.rollback(); throw ex;
            } finally { c.setAutoCommit(true); }
        } catch (SQLException e) { throw new DataAccessException(e.getMessage(), e); }
    }

    private static List<OrderItem> findItems(int orderId) {
        List<OrderItem> items = new ArrayList<OrderItem>();
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT product, quantity, unit_price FROM order_items WHERE order_id = ? ORDER BY id")) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) items.add(new OrderItem(rs.getString("product"), rs.getInt("quantity"), rs.getInt("unit_price")));
            }
        } catch (SQLException e) { throw new DataAccessException(e.getMessage(), e); }
        return items;
    }

    public static void updateStatus(int id, String status) {
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE orders SET status = ? WHERE id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }
}
