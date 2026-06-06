package ui.components;

import util.UiTheme;

import javax.swing.*;
import java.awt.*;

public class RevenueChart extends JPanel {

    private double[] revenue = new double[12];
    private double[] expense = new double[12];
    private static final String[] MONTHS = {"Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"};

    public RevenueChart() {
        putClientProperty("ui.role", "theme-chart");
        setBackground(UiTheme.CARD);
        setBorder(UiTheme.cardBorder());
    }

    public void setData(double[] revenue, double[] expense) {
        this.revenue = revenue != null ? revenue : new double[12];
        this.expense = expense != null ? expense : new double[12];
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(UiTheme.TEXT);
        g2.setFont(UiTheme.headingFont());
        g2.drawString("Revenue vs Expense", 12, 24);

        double max = 1;
        for (int i = 0; i < 12; i++) {
            max = Math.max(max, revenue[i]);
            max = Math.max(max, expense[i]);
        }

        int left = 40;
        int bottom = getHeight() - 28;
        int chartH = getHeight() - 70;
        int groupW = (getWidth() - left - 20) / 12;

        for (int i = 0; i < 12; i++) {
            int x = left + i * groupW + 4;
            int revH = (int) ((revenue[i] / max) * chartH);
            int expH = (int) ((expense[i] / max) * chartH);
            g2.setColor(UiTheme.PRIMARY);
            g2.fillRect(x, bottom - revH, groupW / 2 - 2, revH);
            g2.setColor(UiTheme.WARNING);
            g2.fillRect(x + groupW / 2, bottom - expH, groupW / 2 - 2, expH);
            g2.setColor(UiTheme.MUTED);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 9));
            g2.drawString(MONTHS[i], x, bottom + 14);
        }

        g2.setColor(UiTheme.PRIMARY);
        g2.fillRect(getWidth() - 150, 12, 12, 12);
        g2.drawString("Revenue", getWidth() - 132, 22);
        g2.setColor(UiTheme.WARNING);
        g2.fillRect(getWidth() - 70, 12, 12, 12);
        g2.drawString("Expense", getWidth() - 52, 22);
        g2.dispose();
    }
}
