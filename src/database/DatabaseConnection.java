package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
public class DatabaseConnection {
    private static final String URL = "jdbc:h2:file:./data/pharmacy;AUTO_SERVER=TRUE";
    private static final String USER = "sa";
    private static final String PASSWORD = "";
    private static Connection connection;
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return connection;
    }
    public static void initTables() {
        String[] sql = {
            "CREATE TABLE IF NOT EXISTS users (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "username VARCHAR(50) NOT NULL UNIQUE, " +
                "email VARCHAR(100) NOT NULL UNIQUE, " +
                "password_hash VARCHAR(64) NOT NULL, " +
                "full_name VARCHAR(100), " +
                "phone VARCHAR(20))",
            "CREATE TABLE IF NOT EXISTS medicines (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "name VARCHAR(100) NOT NULL, " +
                "company VARCHAR(100), " +
                "category VARCHAR(50), " +
                "price DOUBLE NOT NULL, " +
                "quantity INT NOT NULL, " +
                "expiry_date VARCHAR(20))",
            "CREATE TABLE IF NOT EXISTS customers (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "name VARCHAR(100) NOT NULL, " +
                "phone VARCHAR(20), " +
                "address VARCHAR(200))",
            "CREATE TABLE IF NOT EXISTS suppliers (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "name VARCHAR(100) NOT NULL, " +
                "phone VARCHAR(20), " +
                "address VARCHAR(200))",
            "CREATE TABLE IF NOT EXISTS sales (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "medicine_id INT NOT NULL, " +
                "customer_id INT, " +
                "quantity INT NOT NULL, " +
                "total_amount DOUBLE NOT NULL, " +
                "sale_date VARCHAR(20) NOT NULL)",
            "CREATE TABLE IF NOT EXISTS purchases (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "invoice_id VARCHAR(30) NOT NULL, " +
                "purchase_date VARCHAR(20) NOT NULL, " +
                "supplier_id INT NOT NULL, " +
                "payable_amount DOUBLE NOT NULL, " +
                "paid_amount DOUBLE NOT NULL, " +
                "due_amount DOUBLE NOT NULL)",
            "CREATE TABLE IF NOT EXISTS orders (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "customer_id INT NOT NULL, " +
                "medicine_id INT NOT NULL, " +
                "quantity INT NOT NULL, " +
                "status VARCHAR(30) NOT NULL, " +
                "order_date VARCHAR(20) NOT NULL)"
        };
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            for (String s : sql) {
                st.execute(s);
            }
        } catch (SQLException e) {
            System.err.println("Database setup error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
