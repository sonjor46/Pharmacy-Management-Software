package ui;

import dao.CustomerDAO;
import dao.MedicineDAO;
import dao.OrderDAO;
import model.Customer;
import model.Medicine;
import model.PharmacyOrder;
import util.UiTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

public class OrderPanel extends JPanel {

    private final OrderDAO orderDAO = new OrderDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final MedicineDAO medicineDAO = new MedicineDAO();
    private final JComboBox<String> customerCombo = new JComboBox<>();
    private final JComboBox<String> medicineCombo = new JComboBox<>();
    private final JTextField qtyField = new JTextField(6);
    private final JComboBox<String> statusCombo = new JComboBox<>(new String[]{"Pending", "Processing", "Delivered", "Cancelled"});
    private final DefaultTableModel tableModel;
    private JTable table;

    public OrderPanel() {
        setLayout(new BorderLayout(10, 10));
        UiTheme.markBg(this);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        UiTheme.markCard(form);
        form.add(new JLabel("Customer:")); form.add(customerCombo);
        form.add(new JLabel("Medicine:")); form.add(medicineCombo);
        form.add(new JLabel("Qty:")); form.add(qtyField);
        form.add(new JLabel("Status:")); form.add(statusCombo);
        JButton add = UiTheme.primaryButton("Add Order");
        JButton complete = new JButton("Mark Delivered");
        form.add(add); form.add(complete);
        add.addActionListener(e -> addOrder());
        complete.addActionListener(e -> updateSelectedStatus("Delivered"));

        String[] cols = {"ID", "Customer", "Medicine", "Qty", "Status", "Date"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(tableModel);

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        this.table = table;
        reloadCombos();
        loadTable();
    }

    public void reloadCombos() {
        customerCombo.removeAllItems();
        medicineCombo.removeAllItems();
        for (Customer c : customerDAO.getAll()) customerCombo.addItem(c.getId() + " - " + c.getName());
        for (Medicine m : medicineDAO.getAll()) medicineCombo.addItem(m.getId() + " - " + m.getName());
    }

    public void loadTable() {
        tableModel.setRowCount(0);
        for (Object[] row : orderDAO.getAllDetailed()) tableModel.addRow(row);
    }

    private void addOrder() {
        try {
            if (customerCombo.getSelectedItem() == null || medicineCombo.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "Add customer and medicine first.");
                return;
            }
            PharmacyOrder o = new PharmacyOrder();
            o.setCustomerId(Integer.parseInt(customerCombo.getSelectedItem().toString().split(" - ")[0]));
            o.setMedicineId(Integer.parseInt(medicineCombo.getSelectedItem().toString().split(" - ")[0]));
            o.setQuantity(Integer.parseInt(qtyField.getText().trim()));
            o.setStatus((String) statusCombo.getSelectedItem());
            o.setOrderDate(LocalDate.now().toString());
            if (orderDAO.add(o)) { qtyField.setText(""); loadTable(); }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid order data.");
        }
    }

    private void updateSelectedStatus(String status) {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an order from the table.");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        if (orderDAO.updateStatus(id, status)) loadTable();
    }
}
