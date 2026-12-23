package dao;

import model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** DATA TIER - reads and writes the products table. No business rules here, only SQL. */
public class ProductDAO {

    private static Product read(ResultSet rs) throws SQLException {
        return new Product(rs.getString("name"), rs.getString("category"), rs.getInt("price"));
    }

    /** All products in the order they were added. */
    public static List<Product> findAll() {
        List<Product> list = new ArrayList<Product>();
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT name, category, price FROM products ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(read(rs));
        } catch (SQLException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
        return list;
    }

    /** The product with this name (not case sensitive), or null. */
    public static Product findByName(String name) {
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT name, category, price FROM products WHERE LOWER(name) = LOWER(?)")) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? read(rs) : null;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }

    public static int count() {
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM products");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }

    public static void insert(Product product) {
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO products (name, category, price) VALUES (?, ?, ?)")) {
            ps.setString(1, product.name);
            ps.setString(2, product.category);
            ps.setInt(3, product.price);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }


    public static void updateByName(String oldName, Product product) {
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE products SET name = ?, category = ?, price = ? WHERE LOWER(name) = LOWER(?)")) {
            ps.setString(1, product.name);
            ps.setString(2, product.category);
            ps.setInt(3, product.price);
            ps.setString(4, oldName);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }

    public static void deleteByName(String name) {
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM products WHERE LOWER(name) = LOWER(?)")) {
            ps.setString(1, name);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }
}
