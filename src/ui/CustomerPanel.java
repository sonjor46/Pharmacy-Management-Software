package ui;

import dao.CustomerDAO;
import model.Customer;
import util.UiTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class CustomerPanel extends JPanel {

    private final CustomerDAO dao = new CustomerDAO();
    private final JTextField nameField = new JTextField(15);
    private final JTextField phoneField = new JTextField(12);
    private final JTextField addressField = new JTextField(25);
    private final DefaultTableModel tableModel;
    private final JTable table;
    private int selectedId = -1;

    public CustomerPanel() {
        setLayout(new BorderLayout(10, 10));
        UiTheme.markBg(this);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        styleField(nameField);
        styleField(phoneField);
        styleField(addressField);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.setOpaque(false);
        form.add(UiTheme.formLabel("Name:"));
        form.add(nameField);
        form.add(UiTheme.formLabel("Phone:"));
        form.add(phoneField);
        form.add(UiTheme.formLabel("Address:"));
        form.add(addressField);

        JButton addBtn = UiTheme.secondaryButton("Add");
        JButton updateBtn = UiTheme.secondaryButton("Update");
        JButton deleteBtn = UiTheme.secondaryButton("Delete");
        JButton clearBtn = UiTheme.secondaryButton("Clear");
        form.add(addBtn);
        form.add(updateBtn);
        form.add(deleteBtn);
        form.add(clearBtn);

        String[] cols = {"ID", "Name", "Phone", "Address"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(26);
        table.putClientProperty("ui.role", "table");
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                selectedId = (int) tableModel.getValueAt(row, 0);
                nameField.setText(tableModel.getValueAt(row, 1).toString());
                phoneField.setText(tableModel.getValueAt(row, 2).toString());
                addressField.setText(tableModel.getValueAt(row, 3).toString());
            }
        });

        addBtn.addActionListener(e -> save(false));
        updateBtn.addActionListener(e -> save(true));
        deleteBtn.addActionListener(e -> deleteSelected());
        clearBtn.addActionListener(e -> clearForm());

        add(form, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(table);
        scroll.putClientProperty("ui.role", "table-scroll");
        add(scroll, BorderLayout.CENTER);
        loadTable();
    }

    private static void styleField(JTextField field) {
        field.putClientProperty("ui.role", "text");
        field.setForeground(UiTheme.TEXT);
        field.setBackground(UiTheme.CARD);
        field.setCaretColor(UiTheme.TEXT);
    }

    public void loadTable() {
        tableModel.setRowCount(0);
        for (Customer c : dao.getAll()) {
            tableModel.addRow(new Object[]{c.getId(), c.getName(), c.getPhone(), c.getAddress()});
        }
    }

    private void save(boolean isUpdate) {
        Customer c = new Customer();
        c.setName(nameField.getText().trim());
        c.setPhone(phoneField.getText().trim());
        c.setAddress(addressField.getText().trim());

        if (c.getName().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Customer name is required.");
            return;
        }

        boolean ok;
        if (isUpdate) {
            if (selectedId < 0) {
                JOptionPane.showMessageDialog(this, "Select a customer from the table first.");
                return;
            }
            c.setId(selectedId);
            ok = dao.update(c);
        } else {
            ok = dao.add(c);
        }

        if (ok) {
            JOptionPane.showMessageDialog(this, isUpdate ? "Updated." : "Added.");
            clearForm();
            loadTable();
        } else {
            JOptionPane.showMessageDialog(this, "Save failed.");
        }
    }

    private void deleteSelected() {
        if (selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Select a customer to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this customer?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION && dao.delete(selectedId)) {
            clearForm();
            loadTable();
        }
    }

    private void clearForm() {
        selectedId = -1;
        nameField.setText("");
        phoneField.setText("");
        addressField.setText("");
        table.clearSelection();
    }
}
