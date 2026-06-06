package dao;

import database.DatabaseConnection;
import model.Sale;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
public class SaleDAO {
    public boolean add(Sale s) {
        String sql = "INSERT INTO sales (medicine_id, customer_id, quantity, total_amount, sale_date) VALUES (?,?,?,?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, s.getMedicineId());
            if (s.getCustomerId() == null) ps.setNull(2, Types.INTEGER);
            else ps.setInt(2, s.getCustomerId());
            ps.setInt(3, s.getQuantity());
            ps.setDouble(4, s.getTotalAmount());
            ps.setString(5, s.getSaleDate());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public List<Object[]> getAllWithDetails() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT s.id, m.name, c.name, s.quantity, s.total_amount, s.sale_date " +
            "FROM sales s JOIN medicines m ON s.medicine_id = m.id " +
            "LEFT JOIN customers c ON s.customer_id = c.id ORDER BY s.id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             ResultSet rs = conn.createStatement().executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Object[]{
                    rs.getInt("id"), rs.getString(2),
                    rs.getString(3) != null ? rs.getString(3) : "Walk-in",
                    rs.getInt("quantity"), rs.getDouble("total_amount"), rs.getString("sale_date")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    public double getTotalSalesAmount() {
        try (Connection conn = DatabaseConnection.getConnection();
             ResultSet rs = conn.createStatement().executeQuery("SELECT COALESCE(SUM(total_amount),0) FROM sales")) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
