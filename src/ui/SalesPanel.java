package ui;

import dao.MedicineDAO;
import dao.CustomerDAO;
import dao.SaleDAO;
import model.Customer;
import model.Medicine;
import model.Sale;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

public class SalesPanel extends JPanel {

    private final MedicineDAO medicineDAO = new MedicineDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final SaleDAO saleDAO = new SaleDAO();
    private final MedicinePanel medicinePanel;

    private final JComboBox<String> medicineCombo = new JComboBox<>();
    private final JComboBox<String> customerCombo = new JComboBox<>();
    private final JTextField qtyField = new JTextField(6);
    private final JLabel totalLabel = new JLabel("Total: 0.00");
    private final DefaultTableModel tableModel;

    public SalesPanel(MedicinePanel medicinePanel) {
        this.medicinePanel = medicinePanel;
        setLayout(new BorderLayout(10, 10));
        util.UiTheme.markBg(this);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        util.UiTheme.markText(totalLabel);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.setOpaque(false);
        form.add(new JLabel("Medicine:"));
        form.add(medicineCombo);
        form.add(new JLabel("Customer (optional):"));
        customerCombo.addItem("Walk-in (no customer)");
        form.add(customerCombo);
        form.add(new JLabel("Quantity:"));
        form.add(qtyField);
        form.add(totalLabel);

        JButton calcBtn = new JButton("Calculate");
        JButton sellBtn = new JButton("Record Sale");
        form.add(calcBtn);
        form.add(sellBtn);

        String[] cols = {"Sale ID", "Medicine", "Customer", "Qty", "Amount", "Date"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        calcBtn.addActionListener(e -> calculateTotal());
        sellBtn.addActionListener(e -> recordSale());

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(tableModel)), BorderLayout.CENTER);

        loadMedicines();
        loadCustomers();
        loadSalesTable();
    }

    public void loadMedicines() {
        medicineCombo.removeAllItems();
        for (Medicine m : medicineDAO.getAll()) {
            medicineCombo.addItem(m.getId() + " - " + m.getName() + " ($" + m.getPrice() + ", stock:" + m.getQuantity() + ")");
        }
    }

    public void loadCustomers() {
        customerCombo.removeAllItems();
        customerCombo.addItem("Walk-in (no customer)");
        for (Customer c : customerDAO.getAll()) {
            customerCombo.addItem(c.getId() + " - " + c.getName());
        }
    }

    public void loadSalesTable() {
        tableModel.setRowCount(0);
        for (Object[] row : saleDAO.getAllWithDetails()) {
            tableModel.addRow(row);
        }
    }

    private int getSelectedMedicineId() {
        String item = (String) medicineCombo.getSelectedItem();
        if (item == null || item.isEmpty()) {
            return -1;
        }
        return Integer.parseInt(item.split(" - ")[0]);
    }

    private Integer getSelectedCustomerId() {
        String item = (String) customerCombo.getSelectedItem();
        if (item == null || item.startsWith("Walk-in")) {
            return null;
        }
        return Integer.parseInt(item.split(" - ")[0]);
    }

    private void calculateTotal() {
        try {
            int medId = getSelectedMedicineId();
            int qty = Integer.parseInt(qtyField.getText().trim());
            Medicine m = medicineDAO.getById(medId);
            if (m == null) {
                totalLabel.setText("Total: invalid medicine");
                return;
            }
            double total = m.getPrice() * qty;
            totalLabel.setText(String.format("Total: %.2f", total));
        } catch (Exception ex) {
            totalLabel.setText("Total: enter valid quantity");
        }
    }

    private void recordSale() {
        try {
            int medId = getSelectedMedicineId();
            int qty = Integer.parseInt(qtyField.getText().trim());
            Medicine m = medicineDAO.getById(medId);

            if (m == null) {
                JOptionPane.showMessageDialog(this, "Select a medicine.");
                return;
            }
            if (qty <= 0) {
                JOptionPane.showMessageDialog(this, "Quantity must be greater than 0.");
                return;
            }
            if (m.getQuantity() < qty) {
                JOptionPane.showMessageDialog(this, "Not enough stock. Available: " + m.getQuantity());
                return;
            }

            double total = m.getPrice() * qty;
            Sale sale = new Sale();
            sale.setMedicineId(medId);
            sale.setCustomerId(getSelectedCustomerId());
            sale.setQuantity(qty);
            sale.setTotalAmount(total);
            sale.setSaleDate(LocalDate.now().toString());

            if (saleDAO.add(sale) && medicineDAO.reduceStock(medId, qty)) {
                JOptionPane.showMessageDialog(this, "Sale recorded. Total: " + total);
                qtyField.setText("");
                totalLabel.setText("Total: 0.00");
                loadMedicines();
                loadSalesTable();
                medicinePanel.loadTable();
            } else {
                JOptionPane.showMessageDialog(this, "Sale failed.");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter a valid quantity.");
        }
    }
}
