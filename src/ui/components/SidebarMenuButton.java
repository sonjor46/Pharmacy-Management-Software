package ui.components;

import util.UiTheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Sidebar menu row — uses JPanel clicks (reliable inside JScrollPane).
 */
public class SidebarMenuButton extends JPanel {

    private final JLabel textLabel;
    private boolean selected;

    public SidebarMenuButton(String text, Runnable onSelect) {
        putClientProperty("ui.role", "sidebar-menu");
        setLayout(new BorderLayout());
        setOpaque(true);
        setBackground(UiTheme.SIDEBAR);
        setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setAlignmentX(Component.LEFT_ALIGNMENT);
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        setPreferredSize(new Dimension(200, 44));

        textLabel = new JLabel("  " + text);
        textLabel.setFont(UiTheme.bodyFont());
        textLabel.setForeground(UiTheme.TEXT);
        add(textLabel, BorderLayout.CENTER);

        MouseAdapter adapter = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    onSelect.run();
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                if (!selected) {
                    setBackground(UiTheme.SIDEBAR_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!selected) {
                    setBackground(UiTheme.SIDEBAR);
                }
            }
        };
        addMouseListener(adapter);
        textLabel.addMouseListener(adapter);
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
        applySelectedStyle();
        repaint();
    }

    private void applySelectedStyle() {
        if (selected) {
            setBackground(UiTheme.SIDEBAR_SELECTED);
            textLabel.setForeground(UiTheme.PRIMARY);
            textLabel.setFont(UiTheme.bodyFont().deriveFont(Font.BOLD));
        } else {
            setBackground(UiTheme.SIDEBAR);
            textLabel.setForeground(UiTheme.TEXT);
            textLabel.setFont(UiTheme.bodyFont());
        }
    }

    public void refreshTheme() {
        applySelectedStyle();
        repaint();
    }
}
