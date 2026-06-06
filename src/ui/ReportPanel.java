package ui;

import dao.MedicineDAO;
import dao.CustomerDAO;
import dao.SaleDAO;
import model.Medicine;

import javax.swing.*;
import java.awt.*;

public class ReportPanel extends JPanel {

    private final JLabel totalSalesLabel = new JLabel();
    private final JLabel medicineCountLabel = new JLabel();
    private final JLabel customerCountLabel = new JLabel();
    private final JLabel lowStockLabel = new JLabel();
    private final JTextArea lowStockArea = new JTextArea(8, 40);

    public ReportPanel() {
        setLayout(new BorderLayout(10, 10));
        util.UiTheme.markBg(this);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        util.UiTheme.markText(totalSalesLabel);
        util.UiTheme.markText(medicineCountLabel);
        util.UiTheme.markText(customerCountLabel);
        util.UiTheme.markText(lowStockLabel);

        JPanel stats = new JPanel(new GridLayout(4, 1, 5, 5));
        stats.setOpaque(false);
        stats.setBorder(BorderFactory.createTitledBorder("Summary"));
        stats.add(totalSalesLabel);
        stats.add(medicineCountLabel);
        stats.add(customerCountLabel);
        stats.add(lowStockLabel);

        lowStockArea.setEditable(false);
        lowStockArea.putClientProperty("ui.role", "text");
        lowStockArea.setForeground(util.UiTheme.TEXT);
        lowStockArea.setBackground(util.UiTheme.CARD);
        lowStockArea.setCaretColor(util.UiTheme.TEXT);
        JPanel lowPanel = new JPanel(new BorderLayout());
        lowPanel.setOpaque(false);
        lowPanel.setBorder(BorderFactory.createTitledBorder("Low stock (quantity < 10)"));
        lowPanel.add(new JScrollPane(lowStockArea), BorderLayout.CENTER);

        JButton refreshBtn = new JButton("Refresh Report");
        refreshBtn.putClientProperty("ui.role", "secondary-btn");
        refreshBtn.addActionListener(e -> refresh());

        JPanel top = new JPanel(new BorderLayout());
        top.add(stats, BorderLayout.CENTER);
        top.add(refreshBtn, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(lowPanel, BorderLayout.CENTER);
        refresh();
    }

    public void refresh() {
        SaleDAO saleDAO = new SaleDAO();
        MedicineDAO medicineDAO = new MedicineDAO();
        CustomerDAO customerDAO = new CustomerDAO();

        totalSalesLabel.setText("Total sales amount: " + String.format("%.2f", saleDAO.getTotalSalesAmount()));
        medicineCountLabel.setText("Total medicines: " + medicineDAO.getAll().size());
        customerCountLabel.setText("Total customers: " + customerDAO.getAll().size());

        StringBuilder low = new StringBuilder();
        int lowCount = 0;
        for (Medicine m : medicineDAO.getAll()) {
            if (m.getQuantity() < 10) {
                lowCount++;
                low.append("- ").append(m.getName())
                   .append(" (ID ").append(m.getId()).append("): ")
                   .append(m.getQuantity()).append(" left\n");
            }
        }
        lowStockLabel.setText("Low stock items: " + lowCount);
        lowStockArea.setText(low.isEmpty() ? "No low stock medicines." : low.toString());
    }
}
