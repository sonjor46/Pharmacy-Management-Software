package dao;

import database.DatabaseConnection;
import model.Medicine;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
public class MedicineDAO {
    public boolean add(Medicine m) {
        String sql = "INSERT INTO medicines (name, company, category, price, quantity, expiry_date) VALUES (?,?,?,?,?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getName());
            ps.setString(2, m.getCompany());
            ps.setString(3, m.getCategory());
            ps.setDouble(4, m.getPrice());
            ps.setInt(5, m.getQuantity());
            ps.setString(6, m.getExpiryDate());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public boolean update(Medicine m) {
        String sql = "UPDATE medicines SET name=?, company=?, category=?, price=?, quantity=?, expiry_date=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getName());
            ps.setString(2, m.getCompany());
            ps.setString(3, m.getCategory());
            ps.setDouble(4, m.getPrice());
            ps.setInt(5, m.getQuantity());
            ps.setString(6, m.getExpiryDate());
            ps.setInt(7, m.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public boolean delete(int id) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM medicines WHERE id=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public List<Medicine> getAll() {
        List<Medicine> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM medicines ORDER BY id")) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    public Medicine getById(int id) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM medicines WHERE id=?")) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    public boolean reduceStock(int medicineId, int qty) {
        Medicine m = getById(medicineId);
        if (m == null || m.getQuantity() < qty) return false;
        m.setQuantity(m.getQuantity() - qty);
        return update(m);
    }
    private Medicine mapRow(ResultSet rs) throws SQLException {
        return new Medicine(
            rs.getInt("id"), rs.getString("name"), rs.getString("company"),
            rs.getString("category"), rs.getDouble("price"), rs.getInt("quantity"),
            rs.getString("expiry_date"));
    }
}