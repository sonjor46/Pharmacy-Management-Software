package dao;

import database.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
public class DashboardDAO {
    public int countCustomers() {
        return count("SELECT COUNT(*) FROM customers");
    }
    public int countMedicines() {
        return count("SELECT COUNT(*) FROM medicines");
    }
    public int countOutOfStock() {
        return count("SELECT COUNT(*) FROM medicines WHERE quantity <= 0");
    }
    public double todaySalesTotal() {
        String sql = "SELECT COALESCE(SUM(total_amount),0) FROM sales WHERE sale_date=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, java.time.LocalDate.now().toString());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
    public Map<String, Double> topSellingMedicines(int limit) {
        Map<String, Double> map = new LinkedHashMap<>();
        String sql = "SELECT m.name, SUM(s.total_amount) AS amt FROM sales s " +
            "JOIN medicines m ON s.medicine_id = m.id GROUP BY m.name ORDER BY amt DESC LIMIT ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                map.put(rs.getString("name"), rs.getDouble("amt"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }
    public double[] monthlyRevenueExpense() {
        double[] revenue = new double[12];
        double[] expense = new double[12];
        fillMonthly("SELECT sale_date, total_amount FROM sales", revenue);
        fillMonthly("SELECT purchase_date, paid_amount FROM purchases", expense);
        return new double[]{sum(revenue), sum(expense)};
    }
    public List<double[]> monthlyChartData() {
        double[] revenue = new double[12];
        double[] expense = new double[12];
        fillMonthly("SELECT sale_date, total_amount FROM sales", revenue);
        fillMonthly("SELECT purchase_date, paid_amount FROM purchases", expense);
        List<double[]> list = new ArrayList<>();
        list.add(revenue);
        list.add(expense);
        return list;
    }
    private void fillMonthly(String sql, double[] months) {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                String date = rs.getString(1);
                if (date != null && date.length() >= 7) {
                    try {
                        int month = Integer.parseInt(date.substring(5, 7)) - 1;
                        if (month >= 0 && month < 12) {
                            months[month] += rs.getDouble(2);
                        }
                    } catch (NumberFormatException ignored) {}
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    private double sum(double[] arr) {
        double s = 0;
        for (double v : arr) s += v;
        return s;
    }
    private int count(String sql) {
        try (Connection conn = DatabaseConnection.getConnection();
             ResultSet rs = conn.createStatement().executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}