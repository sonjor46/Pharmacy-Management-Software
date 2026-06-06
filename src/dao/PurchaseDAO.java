package dao;

import database.DatabaseConnection;
import model.Purchase;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
public class PurchaseDAO {
    public boolean add(Purchase p) {
        String sql = "INSERT INTO purchases (invoice_id, purchase_date, supplier_id, payable_amount, paid_amount, due_amount) VALUES (?,?,?,?,?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getInvoiceId());
            ps.setString(2, p.getPurchaseDate());
            ps.setInt(3, p.getSupplierId());
            ps.setDouble(4, p.getPayableAmount());
            ps.setDouble(5, p.getPaidAmount());
            ps.setDouble(6, p.getDueAmount());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public boolean delete(int id) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM purchases WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public List<Object[]> getAllWithSupplier() {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT p.id, p.invoice_id, p.purchase_date, s.name, p.payable_amount, p.paid_amount, p.due_amount " +
            "FROM purchases p JOIN suppliers s ON p.supplier_id = s.id ORDER BY p.id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                rows.add(new Object[]{
                    rs.getInt("id"),
                    rs.getString("invoice_id"),
                    rs.getString("purchase_date"),
                    rs.getString("name"),
                    rs.getDouble("payable_amount"),
                    rs.getDouble("paid_amount"),
                    rs.getDouble("due_amount")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return rows;
    }
    public double getTotalExpense() {
        try (Connection conn = DatabaseConnection.getConnection();
             ResultSet rs = conn.createStatement().executeQuery("SELECT COALESCE(SUM(paid_amount),0) FROM purchases")) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    public double getTodayPurchaseTotal() {
        String today = java.time.LocalDate.now().toString();
        String sql = "SELECT COALESCE(SUM(paid_amount),0) FROM purchases WHERE purchase_date=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, today);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}