package ui.components;

import util.UiTheme;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class SimpleBarChart extends JPanel {

    private final String title;
    private Map<String, Double> data = new java.util.LinkedHashMap<>();
    private final Color barColor;

    public SimpleBarChart(String title, Color barColor) {
        this.title = title;
        this.barColor = barColor;
        putClientProperty("ui.role", "theme-chart");
        setBackground(UiTheme.CARD);
        setBorder(UiTheme.cardBorder());
    }

    public void setData(Map<String, Double> data) {
        this.data = data != null ? data : new java.util.LinkedHashMap<>();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(UiTheme.TEXT);
        g2.setFont(UiTheme.headingFont());
        g2.drawString(title, 12, 24);

        if (data.isEmpty()) {
            g2.setColor(UiTheme.MUTED);
            g2.setFont(UiTheme.bodyFont());
            g2.drawString("No data yet", 12, 60);
            g2.dispose();
            return;
        }

        double max = 1;
        for (double v : data.values()) {
            max = Math.max(max, v);
        }

        int x = 20;
        int baseY = getHeight() - 30;
        int barW = Math.max(30, (getWidth() - 40) / Math.max(1, data.size()) - 12);
        int i = 0;
        for (Map.Entry<String, Double> e : data.entrySet()) {
            int barH = (int) ((e.getValue() / max) * (getHeight() - 80));
            g2.setColor(barColor);
            g2.fillRoundRect(x, baseY - barH, barW, barH, 8, 8);
            g2.setColor(UiTheme.MUTED);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            String label = e.getKey().length() > 8 ? e.getKey().substring(0, 8) + ".." : e.getKey();
            g2.drawString(label, x, baseY + 14);
            g2.setColor(UiTheme.TEXT);
            g2.drawString(String.format("%.0f", e.getValue()), x, baseY - barH - 6);
            x += barW + 12;
            i++;
            if (i >= 5) {
                break;
            }
        }
        g2.dispose();
    }
}
