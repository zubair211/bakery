package dao;

import model.User;

import java.sql.*;

/** DATA TIER - reads and writes the users table. No business rules here, only SQL. */
public class UserDAO {

    /** Returns the user with this username (email column), or null if there is none. */
    public static User findByUsername(String username) {
        String sql = "SELECT email, password, role, name FROM users WHERE email = ?";
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(rs.getString("email"), rs.getString("password"),
                                    rs.getString("role"), rs.getString("name"));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
        return null;
    }

    public static boolean exists(String username) {
        return findByUsername(username) != null;
    }

    public static void updatePassword(String username, String passwordHash) {
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE users SET password = ? WHERE email = ?")) {
            ps.setString(1, passwordHash);
            ps.setString(2, username);
            ps.executeUpdate();
        } catch (SQLException e) { throw new DataAccessException(e.getMessage(), e); }
    }

    public static void insert(User user) {
        String sql = "INSERT INTO users (name, email, password, role) VALUES (?, ?, ?, ?)";
        try (Connection c = DB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, user.fullName);
            ps.setString(2, user.username);
            ps.setString(3, user.password);
            ps.setString(4, user.role);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException(e.getMessage(), e);
        }
    }
}
