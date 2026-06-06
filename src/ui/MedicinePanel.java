package ui;

import dao.MedicineDAO;
import model.Medicine;
import util.UiTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MedicinePanel extends JPanel {

    private static final Dimension BTN_SIZE = new Dimension(95, 34);

    private final MedicineDAO dao = new MedicineDAO();
    private final JTextField nameField = new JTextField(12);
    private final JTextField companyField = new JTextField(12);
    private final JTextField categoryField = new JTextField(10);
    private final JTextField priceField = new JTextField(8);
    private final JTextField qtyField = new JTextField(6);
    private final JTextField expiryField = new JTextField(10);
    private final DefaultTableModel tableModel;
    private final JTable table;
    private int selectedId = -1;

    public MedicinePanel() {
        setLayout(new BorderLayout(10, 10));
        UiTheme.markBg(this);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = buildFormPanel();

        String[] cols = {"ID", "Name", "Company", "Category", "Price", "Qty", "Expiry"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                selectedId = (int) tableModel.getValueAt(row, 0);
                nameField.setText(tableModel.getValueAt(row, 1).toString());
                companyField.setText(tableModel.getValueAt(row, 2).toString());
                categoryField.setText(tableModel.getValueAt(row, 3).toString());
                priceField.setText(tableModel.getValueAt(row, 4).toString());
                qtyField.setText(tableModel.getValueAt(row, 5).toString());
                expiryField.setText(tableModel.getValueAt(row, 6).toString());
            }
        });

        add(form, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        loadTable();
    }

    private JPanel buildFormPanel() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        UiTheme.markCard(form);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UiTheme.BORDER),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JPanel fieldsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        fieldsRow.setOpaque(false);
        fieldsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        fieldsRow.add(new JLabel("Name:"));
        fieldsRow.add(nameField);
        fieldsRow.add(new JLabel("Company:"));
        fieldsRow.add(companyField);
        fieldsRow.add(new JLabel("Category:"));
        fieldsRow.add(categoryField);
        fieldsRow.add(new JLabel("Price:"));
        fieldsRow.add(priceField);
        fieldsRow.add(new JLabel("Qty:"));
        fieldsRow.add(qtyField);
        fieldsRow.add(new JLabel("Expiry (YYYY-MM-DD):"));
        fieldsRow.add(expiryField);

        JPanel buttonsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        buttonsRow.setOpaque(false);
        buttonsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonsRow.setPreferredSize(new Dimension(600, 44));
        buttonsRow.setMinimumSize(new Dimension(400, 44));

        JButton addBtn = styleButton(UiTheme.primaryButton("Add"), true);
        JButton updateBtn = styleButton(new JButton("Update"), false);
        JButton deleteBtn = styleButton(new JButton("Delete"), false);
        JButton clearBtn = styleButton(new JButton("Clear"), false);

        addBtn.addActionListener(e -> save(false));
        updateBtn.addActionListener(e -> save(true));
        deleteBtn.addActionListener(e -> deleteSelected());
        clearBtn.addActionListener(e -> clearForm());

        buttonsRow.add(addBtn);
        buttonsRow.add(updateBtn);
        buttonsRow.add(deleteBtn);
        buttonsRow.add(clearBtn);

        form.add(fieldsRow);
        form.add(Box.createVerticalStrut(8));
        form.add(buttonsRow);
        return form;
    }

    private JButton styleButton(JButton btn, boolean primary) {
        btn.setPreferredSize(BTN_SIZE);
        btn.setMinimumSize(BTN_SIZE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        if (!primary) {
            btn.putClientProperty("ui.role", "secondary-btn");
            UiTheme.styleSecondaryButton(btn);
        }
        return btn;
    }

    public void loadTable() {
        tableModel.setRowCount(0);
        for (Medicine m : dao.getAll()) {
            tableModel.addRow(new Object[]{
                m.getId(), m.getName(), m.getCompany(), m.getCategory(),
                m.getPrice(), m.getQuantity(), m.getExpiryDate()
            });
        }
    }

    private void save(boolean isUpdate) {
        try {
            Medicine m = new Medicine();
            m.setName(nameField.getText().trim());
            m.setCompany(companyField.getText().trim());
            m.setCategory(categoryField.getText().trim());
            m.setPrice(Double.parseDouble(priceField.getText().trim()));
            m.setQuantity(Integer.parseInt(qtyField.getText().trim()));
            m.setExpiryDate(expiryField.getText().trim());

            if (m.getName().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Medicine name is required.");
                return;
            }

            boolean ok;
            if (isUpdate) {
                if (selectedId < 0) {
                    JOptionPane.showMessageDialog(this, "Select a medicine from the table first.");
                    return;
                }
                m.setId(selectedId);
                ok = dao.update(m);
            } else {
                ok = dao.add(m);
            }

            if (ok) {
                JOptionPane.showMessageDialog(this, isUpdate ? "Updated." : "Added.");
                clearForm();
                loadTable();
            } else {
                JOptionPane.showMessageDialog(this, "Save failed.");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Price and quantity must be numbers.");
        }
    }

    private void deleteSelected() {
        if (selectedId < 0) {
            JOptionPane.showMessageDialog(this, "Select a medicine to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this medicine?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION && dao.delete(selectedId)) {
            clearForm();
            loadTable();
        }
    }

    private void clearForm() {
        selectedId = -1;
        nameField.setText("");
        companyField.setText("");
        categoryField.setText("");
        priceField.setText("");
        qtyField.setText("");
        expiryField.setText("");
        table.clearSelection();
    }
}
