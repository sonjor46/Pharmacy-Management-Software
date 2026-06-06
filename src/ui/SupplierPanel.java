package ui;

import dao.SupplierDAO;
import model.Supplier;
import util.UiTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class SupplierPanel extends JPanel {

    private final SupplierDAO dao = new SupplierDAO();
    private final JTextField nameField = new JTextField(14);
    private final JTextField phoneField = new JTextField(12);
    private final JTextField addressField = new JTextField(20);
    private final DefaultTableModel tableModel;
    private int selectedId = -1;

    public SupplierPanel() {
        setLayout(new BorderLayout(10, 10));
        UiTheme.markBg(this);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        UiTheme.markCard(form);
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        form.add(new JLabel("Name:")); form.add(nameField);
        form.add(new JLabel("Phone:")); form.add(phoneField);
        form.add(new JLabel("Address:")); form.add(addressField);
        JButton add = UiTheme.primaryButton("Add");
        JButton update = new JButton("Update");
        JButton delete = new JButton("Delete");
        JButton clear = new JButton("Clear");
        form.add(add); form.add(update); form.add(delete); form.add(clear);

        String[] cols = {"ID", "Name", "Phone", "Address"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(tableModel);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                selectedId = (int) tableModel.getValueAt(row, 0);
                nameField.setText(tableModel.getValueAt(row, 1).toString());
                phoneField.setText(tableModel.getValueAt(row, 2).toString());
                addressField.setText(tableModel.getValueAt(row, 3).toString());
            }
        });

        addBtn(add, false); addBtn(update, true); delete.addActionListener(e -> deleteRow()); clear.addActionListener(e -> clearForm());

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        loadTable();
    }

    private void addBtn(JButton btn, boolean update) {
        btn.addActionListener(e -> save(update));
    }

    public void loadTable() {
        tableModel.setRowCount(0);
        for (Supplier s : dao.getAll()) {
            tableModel.addRow(new Object[]{s.getId(), s.getName(), s.getPhone(), s.getAddress()});
        }
    }

    private void save(boolean isUpdate) {
        Supplier s = new Supplier();
        s.setName(nameField.getText().trim());
        s.setPhone(phoneField.getText().trim());
        s.setAddress(addressField.getText().trim());
        if (s.getName().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Supplier name required.");
            return;
        }
        boolean ok;
        if (isUpdate) {
            if (selectedId < 0) { JOptionPane.showMessageDialog(this, "Select a row."); return; }
            s.setId(selectedId);
            ok = dao.update(s);
        } else {
            ok = dao.add(s);
        }
        if (ok) { clearForm(); loadTable(); }
    }

    private void deleteRow() {
        if (selectedId < 0) return;
        if (dao.delete(selectedId)) { clearForm(); loadTable(); }
    }

    private void clearForm() {
        selectedId = -1;
        nameField.setText(""); phoneField.setText(""); addressField.setText("");
    }
}
