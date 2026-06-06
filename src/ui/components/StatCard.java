package ui.components;

import util.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class StatCard extends JPanel {

    private final JLabel titleLabel;
    private final JLabel valueLabel = new JLabel("0");

    public StatCard(String title, String accentColor) {
        putClientProperty("ui.role", "stat-card");
        setLayout(new BorderLayout());
        setBackground(UiTheme.CARD);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UiTheme.BORDER),
            new EmptyBorder(12, 14, 12, 14)
        ));

        titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.putClientProperty("ui.role", "muted");
        titleLabel.setFont(UiTheme.bodyFont());
        titleLabel.setForeground(UiTheme.MUTED);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        valueLabel.putClientProperty("ui.role", "text");
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(UiTheme.TEXT);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel accent = new JPanel();
        accent.setPreferredSize(new Dimension(4, 36));
        accent.setBackground(Color.decode(accentColor));

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);
        center.add(titleLabel);
        center.add(Box.createVerticalStrut(6));
        center.add(valueLabel);

        add(accent, BorderLayout.WEST);
        add(center, BorderLayout.CENTER);
    }

    public void setValue(String value) {
        valueLabel.setText(value);
    }

    public void refreshTheme() {
        setBackground(UiTheme.CARD);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UiTheme.BORDER),
            new EmptyBorder(12, 14, 12, 14)
        ));
        titleLabel.setForeground(UiTheme.MUTED);
        valueLabel.setForeground(UiTheme.TEXT);
        repaint();
    }
}
