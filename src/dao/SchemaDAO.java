package dao;

import java.sql.*;
import controller.PasswordUtil;

/**
 * DATA TIER - creates the tables on first run and fills them with starter data.
 * It never changes or deletes anything that already exists.
 * The same statements are in sql/schema.sql if you prefer to run them by hand.
 */
public class SchemaDAO {

    public static void ensureSchema() {
        try (Connection c = DB.getConnection(); Statement st = c.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS users ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "name VARCHAR(100), "
                    + "email VARCHAR(100) NOT NULL UNIQUE, "
                    + "password VARCHAR(255) NOT NULL, "
                    + "role VARCHAR(20) NOT NULL DEFAULT 'customer')");
            st.executeUpdate("ALTER TABLE users MODIFY password VARCHAR(255) NOT NULL");

            st.executeUpdate("CREATE TABLE IF NOT EXISTS products ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "name VARCHAR(100) NOT NULL UNIQUE, "
                    + "category VARCHAR(100) NOT NULL, "
                    + "price INT NOT NULL)");

            st.executeUpdate("CREATE TABLE IF NOT EXISTS orders ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "customer VARCHAR(100) NOT NULL, "
                    + "product VARCHAR(100) NOT NULL, "
                    + "quantity INT NOT NULL, "
                    + "total INT NOT NULL, "
                    + "address VARCHAR(255) NOT NULL, "
                    + "payment VARCHAR(100) NOT NULL, "
                    + "status VARCHAR(60) NOT NULL, "
                    + "username VARCHAR(100) NOT NULL) AUTO_INCREMENT = 1001");

            st.executeUpdate("CREATE TABLE IF NOT EXISTS order_items ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "order_id INT NOT NULL, "
                    + "product VARCHAR(100) NOT NULL, "
                    + "quantity INT NOT NULL, "
                    + "unit_price INT NOT NULL, "
                    + "line_total INT NOT NULL, "
                    + "INDEX idx_order_items_order (order_id), "
                    + "CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE)");

            st.executeUpdate("CREATE TABLE IF NOT EXISTS list_items ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY, "
                    + "list_type VARCHAR(20) NOT NULL, "
                    + "item_value VARCHAR(100) NOT NULL, "
                    + "UNIQUE KEY uq_list (list_type, item_value))");

            // Demo accounts (added only if missing).
            seedUser(c, "Admin", "admin", "admin123", "admin");
            seedUser(c, "Supplier", "supplier", "supplier123", "supplier");

            // Starter menu and lists (added only into empty tables).
            if (isEmpty(st, "products")) {
                seedProduct(c, "Chocolate Cake", "Cakes", 1500);
                seedProduct(c, "Vanilla Cake", "Cakes", 1200);
                seedProduct(c, "Cupcakes", "Cupcakes", 300);
                seedProduct(c, "Donuts", "Donuts", 150);
                seedProduct(c, "Cookies", "Cookies", 250);
                seedProduct(c, "Bread", "Bread", 200);
            }
            if (isEmpty(st, "list_items")) {
                for (String v : new String[]{"Cakes", "Cupcakes", "Donuts", "Cookies", "Bread"})
                    ListDAO.insert(ListDAO.CATEGORY, v);
                for (String v : new String[]{"Taxila", "Wah Cantt", "Islamabad", "Rawalpindi"})
                    ListDAO.insert(ListDAO.AREA, v);
                ListDAO.insert(ListDAO.DISCOUNT, "WELCOME10 - 10% off");
                ListDAO.insert(ListDAO.DEAL, "Weekend Bakery Deal");
            }
        } catch (SQLException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }

    private static boolean isEmpty(Statement st, String table) throws SQLException {
        try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table)) {
            return rs.next() && rs.getInt(1) == 0;
        }
    }

    private static void seedUser(Connection c, String name, String email, String password, String role)
            throws SQLException {
        String sql = "INSERT INTO users (name, email, password, role) "
                   + "SELECT ?, ?, ?, ? FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, PasswordUtil.hash(password));
            ps.setString(4, role);
            ps.setString(5, email);
            ps.executeUpdate();
        }
    }

    private static void seedProduct(Connection c, String name, String category, int price) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO products (name, category, price) VALUES (?, ?, ?)")) {
            ps.setString(1, name);
            ps.setString(2, category);
            ps.setInt(3, price);
            ps.executeUpdate();
        }
    }
}
