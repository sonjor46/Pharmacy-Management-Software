package ui;

import dao.PurchaseDAO;
import dao.SupplierDAO;
import model.Purchase;
import model.Supplier;
import util.UiTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

public class PurchasePanel extends JPanel {

    private static final String PLACEHOLDER = "-- Select supplier --";

    private final PurchaseDAO dao = new PurchaseDAO();
    private final SupplierDAO supplierDAO = new SupplierDAO();
    private final JTextField invoiceField = new JTextField(10);
    private final JTextField payableField = new JTextField(8);
    private final JTextField paidField = new JTextField(8);
    private final JComboBox<String> supplierCombo = new JComboBox<>();
    private final DefaultTableModel tableModel;

    public PurchasePanel() {
        setLayout(new BorderLayout(10, 10));
        UiTheme.markBg(this);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        supplierCombo.setPreferredSize(new Dimension(240, 32));
        supplierCombo.setMinimumSize(new Dimension(200, 32));
        supplierCombo.setFont(UiTheme.bodyFont());

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        UiTheme.markCard(form);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(229, 231, 235)),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        row1.setOpaque(false);
        row1.add(new JLabel("Invoice ID:"));
        row1.add(invoiceField);
        row1.add(new JLabel("Supplier:"));
        row1.add(supplierCombo);
        JButton addSupplierBtn = new JButton("+ Add Supplier");
        addSupplierBtn.setPreferredSize(new Dimension(130, 32));
        addSupplierBtn.addActionListener(e -> quickAddSupplier());
        row1.add(addSupplierBtn);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        row2.setOpaque(false);
        row2.add(new JLabel("Payable:"));
        row2.add(payableField);
        row2.add(new JLabel("Paid:"));
        row2.add(paidField);
        JButton add = UiTheme.primaryButton("Add Purchase");
        add.setPreferredSize(new Dimension(130, 34));
        JButton refresh = new JButton("Refresh");
        refresh.setPreferredSize(new Dimension(90, 34));
        row2.add(add);
        row2.add(refresh);
        add.addActionListener(e -> addPurchase());
        refresh.addActionListener(e -> {
            loadSuppliers();
            loadTable();
        });

        form.add(row1);
        form.add(Box.createVerticalStrut(6));
        form.add(row2);

        String[] cols = {"ID", "Invoice", "Date", "Supplier", "Payable", "Paid", "Due"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(tableModel)), BorderLayout.CENTER);
        loadSuppliers();
        loadTable();
    }

    public void loadSuppliers() {
        supplierCombo.removeAllItems();
        supplierCombo.addItem(PLACEHOLDER);
        for (Supplier s : supplierDAO.getAll()) {
            supplierCombo.addItem(s.getId() + " - " + s.getName());
        }
        supplierCombo.setSelectedIndex(0);
        supplierCombo.revalidate();
        supplierCombo.repaint();
    }

    public void loadTable() {
        tableModel.setRowCount(0);
        for (Object[] row : dao.getAllWithSupplier()) {
            tableModel.addRow(row);
        }
    }

    private void quickAddSupplier() {
        JTextField nameField = new JTextField(20);
        JTextField phoneField = new JTextField(15);
        JTextField addressField = new JTextField(25);
        JPanel panel = new JPanel(new GridLayout(0, 1, 6, 6));
        panel.add(new JLabel("Supplier name:"));
        panel.add(nameField);
        panel.add(new JLabel("Phone:"));
        panel.add(phoneField);
        panel.add(new JLabel("Address:"));
        panel.add(addressField);

        int ok = JOptionPane.showConfirmDialog(this, panel, "Add Supplier", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) {
            return;
        }
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Supplier name is required.");
            return;
        }
        Supplier s = new Supplier();
        s.setName(name);
        s.setPhone(phoneField.getText().trim());
        s.setAddress(addressField.getText().trim());
        if (supplierDAO.add(s)) {
            JOptionPane.showMessageDialog(this, "Supplier added.");
            loadSuppliers();
            if (supplierCombo.getItemCount() > 1) {
                supplierCombo.setSelectedIndex(supplierCombo.getItemCount() - 1);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Could not save supplier.");
        }
    }

    private void addPurchase() {
        Object selected = supplierCombo.getSelectedItem();
        if (selected == null || PLACEHOLDER.equals(selected.toString())) {
            JOptionPane.showMessageDialog(this,
                "Please select a supplier.\nUse '+ Add Supplier' if the list is empty.",
                "Supplier required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int supplierId = Integer.parseInt(selected.toString().split(" - ")[0]);
            double payable = Double.parseDouble(payableField.getText().trim());
            double paid = Double.parseDouble(paidField.getText().trim());
            Purchase p = new Purchase();
            p.setInvoiceId(invoiceField.getText().trim().isEmpty()
                ? "P-" + System.currentTimeMillis() : invoiceField.getText().trim());
            p.setPurchaseDate(LocalDate.now().toString());
            p.setSupplierId(supplierId);
            p.setPayableAmount(payable);
            p.setPaidAmount(paid);
            p.setDueAmount(Math.max(0, payable - paid));
            if (dao.add(p)) {
                JOptionPane.showMessageDialog(this, "Purchase saved.");
                invoiceField.setText("");
                payableField.setText("");
                paidField.setText("");
                loadTable();
            } else {
                JOptionPane.showMessageDialog(this, "Could not save purchase.");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter valid payable and paid amounts.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid supplier selection.");
        }
    }
}
