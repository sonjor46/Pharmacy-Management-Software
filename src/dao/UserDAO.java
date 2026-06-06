package dao;

import database.DatabaseConnection;
import model.User;
import util.PasswordUtil;
import java.sql.*;
public class UserDAO {
    public String register(User user, String rawPassword) {
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            return "Username is required.";
        }
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            return "Email is required.";
        }
        if (rawPassword == null || rawPassword.length() < 4) {
            return "Password must be at least 4 characters.";
        }
        if (existsByUsername(user.getUsername().trim())) {
            return "Username already exists. Please login.";
        }
        if (existsByEmail(user.getEmail().trim())) {
            return "Email already registered. Please login.";
        }

        String sql = "INSERT INTO users (username, email, password_hash, full_name, phone) VALUES (?,?,?,?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUsername().trim());
            ps.setString(2, user.getEmail().trim().toLowerCase());
            ps.setString(3, PasswordUtil.hash(rawPassword));
            ps.setString(4, user.getFullName() != null ? user.getFullName().trim() : "");
            ps.setString(5, user.getPhone() != null ? user.getPhone().trim() : "");
            return ps.executeUpdate() > 0 ? null : "Registration failed.";
        } catch (SQLException e) {
            e.printStackTrace();
            return "Database error: " + e.getMessage();
        }
    }
    public User login(String usernameOrEmail, String rawPassword) {
        String sql = "SELECT * FROM users WHERE username=? OR email=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String key = usernameOrEmail.trim();
            ps.setString(1, key);
            ps.setString(2, key.toLowerCase());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String hash = rs.getString("password_hash");
                if (PasswordUtil.matches(rawPassword, hash)) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    public User getById(int id) {
        String sql = "SELECT * FROM users WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    public boolean updateProfile(User user) {
        String sql = "UPDATE users SET full_name=?, phone=?, email=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getPhone());
            ps.setString(3, user.getEmail().trim().toLowerCase());
            ps.setInt(4, user.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        User u = getById(userId);
        if (u == null || !PasswordUtil.matches(oldPassword, u.getPasswordHash())) {
            return false;
        }
        String sql = "UPDATE users SET password_hash=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, PasswordUtil.hash(newPassword));
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    private boolean existsByUsername(String username) {
        return exists("SELECT id FROM users WHERE username=?", username);
    }
    private boolean existsByEmail(String email) {
        return exists("SELECT id FROM users WHERE email=?", email.toLowerCase());
    }

    private boolean exists(String sql, String value) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, value);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            return false;
        }
    }
    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setEmail(rs.getString("email"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setFullName(rs.getString("full_name"));
        u.setPhone(rs.getString("phone"));
        return u;
    }
}
