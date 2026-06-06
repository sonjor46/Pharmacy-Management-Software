package ui;

import dao.DashboardDAO;
import dao.PurchaseDAO;
import dao.SupplierDAO;
import ui.components.RevenueChart;
import ui.components.SimpleBarChart;
import ui.components.StatCard;
import util.UiTheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class DashboardPanel extends JPanel {

    private final String userName;
    private final DashboardDAO dashboardDAO = new DashboardDAO();
    private final PurchaseDAO purchaseDAO = new PurchaseDAO();
    private final SupplierDAO supplierDAO = new SupplierDAO();

    private final StatCard supplierCard = new StatCard("Total Supplier", "#10B981");
    private final StatCard customerCard = new StatCard("Total Customer", "#F59E0B");
    private final StatCard outOfStockCard = new StatCard("Out of Stock", "#EF4444");
    private final StatCard medicineCard = new StatCard("Total Medicine", "#2563EB");
    private final SimpleBarChart topSellingChart = new SimpleBarChart("Top Selling Medicine", new Color(37, 99, 235));
    private final RevenueChart revenueChart = new RevenueChart();
    private final JLabel todayEarningLabel = new JLabel("$0.00");
    private final JLabel helloLabel;
    private final JLabel purchaseTitle;
    private final DefaultTableModel purchaseTableModel;

    public DashboardPanel(String userName) {
        this.userName = userName;
        setLayout(new BorderLayout(0, 0));
        UiTheme.markBg(this);

        JPanel content = new JPanel(new GridBagLayout());
        UiTheme.markBg(content);
        content.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 10, 0);

        helloLabel = new JLabel("Hello Mr. " + userName + " !");
        helloLabel.putClientProperty("ui.role", "text");
        helloLabel.setFont(UiTheme.titleFont());
        helloLabel.setForeground(UiTheme.TEXT);
        content.add(helloLabel, gbc);

        gbc.gridy = 1;
        gbc.weighty = 0;
        gbc.insets = new Insets(0, 0, 10, 0);
        JPanel statsRow = new JPanel(new GridLayout(1, 4, 12, 0));
        statsRow.setOpaque(false);
        statsRow.setPreferredSize(new Dimension(0, 76));
        statsRow.add(supplierCard);
        statsRow.add(customerCard);
        statsRow.add(outOfStockCard);
        statsRow.add(medicineCard);
        content.add(statsRow, gbc);

        gbc.gridy = 2;
        gbc.weighty = 0.42;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 10, 0);
        JPanel chartsRow = new JPanel(new GridLayout(1, 3, 12, 0));
        chartsRow.setOpaque(false);
        chartsRow.add(topSellingChart);
        chartsRow.add(revenueChart);
        chartsRow.add(buildTodayPanel());
        content.add(chartsRow, gbc);

        gbc.gridy = 3;
        gbc.weighty = 0.58;
        JPanel purchaseSection = new JPanel(new BorderLayout(0, 6));
        purchaseSection.setOpaque(false);
        purchaseTitle = new JLabel("Purchase List");
        purchaseTitle.putClientProperty("ui.role", "text");
        purchaseTitle.setFont(UiTheme.headingFont());
        purchaseTitle.setForeground(UiTheme.TEXT);
        purchaseSection.add(purchaseTitle, BorderLayout.NORTH);

        String[] cols = {"ID", "Invoice", "Date", "Supplier", "Payable", "Paid", "Due"};
        purchaseTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable table = new JTable(purchaseTableModel);
        table.setRowHeight(26);
        table.putClientProperty("ui.role", "table");
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.putClientProperty("ui.role", "table-scroll");
        purchaseSection.add(tableScroll, BorderLayout.CENTER);
        content.add(purchaseSection, gbc);

        add(content, BorderLayout.CENTER);
        refresh();
    }

    private JPanel buildTodayPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.putClientProperty("ui.role", "today-panel");
        p.setBackground(UiTheme.CARD);
        p.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));
        JLabel t = new JLabel("Today's Report");
        t.putClientProperty("ui.role", "text");
        t.setFont(UiTheme.headingFont());
        t.setForeground(UiTheme.TEXT);
        t.setBorder(BorderFactory.createEmptyBorder(10, 12, 0, 12));
        p.add(t, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        JLabel lbl = new JLabel("Total Earning Today", SwingConstants.CENTER);
        lbl.putClientProperty("ui.role", "muted");
        lbl.setForeground(UiTheme.MUTED);
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        todayEarningLabel.setHorizontalAlignment(SwingConstants.CENTER);
        todayEarningLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        todayEarningLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        todayEarningLabel.setForeground(UiTheme.PRIMARY);
        center.add(lbl);
        center.add(Box.createVerticalStrut(4));
        center.add(todayEarningLabel);
        p.add(center, BorderLayout.CENTER);
        return p;
    }

    public void refreshTheme() {
        helloLabel.setForeground(UiTheme.TEXT);
        purchaseTitle.setForeground(UiTheme.TEXT);
        todayEarningLabel.setForeground(UiTheme.PRIMARY);
        topSellingChart.repaint();
        revenueChart.repaint();
        supplierCard.refreshTheme();
        customerCard.refreshTheme();
        outOfStockCard.refreshTheme();
        medicineCard.refreshTheme();
        repaint();
    }

    public void refresh() {
        supplierCard.setValue(String.valueOf(supplierDAO.count()));
        customerCard.setValue(String.valueOf(dashboardDAO.countCustomers()));
        outOfStockCard.setValue(String.valueOf(dashboardDAO.countOutOfStock()));
        medicineCard.setValue(String.valueOf(dashboardDAO.countMedicines()));
        topSellingChart.setData(dashboardDAO.topSellingMedicines(5));
        java.util.List<double[]> monthly = dashboardDAO.monthlyChartData();
        revenueChart.setData(monthly.get(0), monthly.get(1));
        todayEarningLabel.setText(String.format("$%.2f", dashboardDAO.todaySalesTotal()));

        purchaseTableModel.setRowCount(0);
        for (Object[] row : purchaseDAO.getAllWithSupplier()) {
            purchaseTableModel.addRow(row);
        }
    }
}
