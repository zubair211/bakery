package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DATA TIER - reads and writes the admin's text lists (categories, delivery areas,
 * discounts, deals). They all live in one table, told apart by a list type.
 */
public class ListDAO {
    public static final String CATEGORY = "category";
    public static final String AREA = "area";
    public static final String DISCOUNT = "discount";
    public static final String DEAL = "deal";

    public static List<String> findAll(String listType) {
        List<String> values = new ArrayList<String>();
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT item_value FROM list_items WHERE list_type = ? ORDER BY id")) {
            ps.setString(1, listType);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) values.add(rs.getString(1));
            }
        } catch (SQLException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
        return values;
    }

    public static void delete(String listType, String value) {
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM list_items WHERE list_type = ? AND item_value = ?")) {
            ps.setString(1, listType);
            ps.setString(2, value);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }

    public static void insert(String listType, String value) {
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO list_items (list_type, item_value) VALUES (?, ?)")) {
            ps.setString(1, listType);
            ps.setString(2, value);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }
}
