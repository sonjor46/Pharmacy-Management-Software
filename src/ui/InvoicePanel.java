package ui;

import dao.SaleDAO;
import util.UiTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class InvoicePanel extends JPanel {

    private final SaleDAO saleDAO = new SaleDAO();
    private final DefaultTableModel tableModel;
    private final JLabel totalLabel = new JLabel("Total Invoices Amount: $0.00");

    public InvoicePanel() {
        setLayout(new BorderLayout(10, 10));
        UiTheme.markBg(this);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        UiTheme.markText(totalLabel);
        totalLabel.setFont(UiTheme.headingFont());
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setOpaque(false);
        top.add(totalLabel);
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> loadTable());
        top.add(refresh);

        String[] cols = {"Invoice #", "Medicine", "Customer", "Qty", "Amount", "Date"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(tableModel)), BorderLayout.CENTER);
        loadTable();
    }

    public void loadTable() {
        tableModel.setRowCount(0);
        for (Object[] row : saleDAO.getAllWithDetails()) {
            tableModel.addRow(new Object[]{"INV-" + row[0], row[1], row[2], row[3], row[4], row[5]});
        }
        totalLabel.setText(String.format("Total Invoices Amount: $%.2f", saleDAO.getTotalSalesAmount()));
    }
}
