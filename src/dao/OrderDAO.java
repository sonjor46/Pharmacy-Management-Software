package dao;

import database.DatabaseConnection;
import model.PharmacyOrder;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
public class OrderDAO {
    public boolean add(PharmacyOrder o) {
        String sql = "INSERT INTO orders (customer_id, medicine_id, quantity, status, order_date) VALUES (?,?,?,?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, o.getCustomerId());
            ps.setInt(2, o.getMedicineId());
            ps.setInt(3, o.getQuantity());
            ps.setString(4, o.getStatus());
            ps.setString(5, o.getOrderDate());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public boolean updateStatus(int id, String status) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE orders SET status=? WHERE id=?")) {
            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public boolean delete(int id) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM orders WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public List<Object[]> getAllDetailed() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT o.id, c.name, m.name, o.quantity, o.status, o.order_date " +
            "FROM orders o " +
            "JOIN customers c ON o.customer_id = c.id " +
            "JOIN medicines m ON o.medicine_id = m.id ORDER BY o.id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getInt("id"),
                    rs.getString(2),
                    rs.getString(3),
                    rs.getInt("quantity"),
                    rs.getString("status"),
                    rs.getString("order_date")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
