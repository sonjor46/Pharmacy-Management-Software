package util;

import javax.swing.*;
import javax.swing.table.JTableHeader;
import javax.swing.text.JTextComponent;
import java.awt.*;

public final class ThemeSupport {

    private ThemeSupport() {}

    public static void refreshTree(Component root) {
        if (root == null) {
            return;
        }
        applyRole(root);
        if (root instanceof Container container) {
            for (Component child : container.getComponents()) {
                refreshTree(child);
            }
        }
        if (root instanceof JMenuBar bar) {
            for (Component child : bar.getComponents()) {
                refreshTree(child);
            }
        }
    }

    private static void applyRole(Component c) {
        if (!(c instanceof JComponent jc)) {
            return;
        }
        Object role = jc.getClientProperty("ui.role");
        if (role != null) {
            applyNamedRole(jc, role.toString());
        } else {
            applyDefaultTheming(jc);
        }
        applyStructuralTheming(jc);
    }

    private static void applyNamedRole(JComponent jc, String role) {
        switch (role) {
            case "bg" -> jc.setBackground(UiTheme.BG);
            case "card" -> jc.setBackground(UiTheme.CARD);
            case "sidebar" -> jc.setBackground(UiTheme.SIDEBAR);
            case "text" -> {
                if (jc instanceof JLabel label) {
                    label.setForeground(UiTheme.TEXT);
                } else if (jc instanceof JTextComponent text) {
                    text.setForeground(UiTheme.TEXT);
                    text.setBackground(UiTheme.CARD);
                    text.setCaretColor(UiTheme.TEXT);
                }
            }
            case "muted" -> {
                if (jc instanceof JLabel label) {
                    label.setForeground(UiTheme.MUTED);
                }
            }
            case "primary-btn" -> UiTheme.stylePrimaryButton((JButton) jc);
            case "secondary-btn" -> styleSecondaryButton((JButton) jc);
            case "card-border" -> jc.setBorder(UiTheme.cardBorder());
            case "theme-chart" -> {
                jc.setBackground(UiTheme.CARD);
                jc.setBorder(UiTheme.cardBorder());
            }
            case "stat-card" -> {
                if (jc instanceof JPanel panel) {
                    panel.setBackground(UiTheme.CARD);
                    panel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UiTheme.BORDER),
                        BorderFactory.createEmptyBorder(14, 16, 14, 16)
                    ));
                }
            }
            case "today-panel" -> refreshTodayPanel(jc);
            case "sidebar-menu" -> refreshSidebarMenu(jc);
            case "sidebar-scroll" -> {
                if (jc instanceof JScrollPane scrollPane) {
                    scrollPane.getViewport().setBackground(UiTheme.SIDEBAR);
                }
            }
            case "sidebar-chrome", "sidebar-bottom" -> jc.setBackground(UiTheme.SIDEBAR);
            case "sidebar-action" -> styleSidebarAction((JButton) jc, UiTheme.TEXT);
            case "danger-action" -> styleSidebarAction((JButton) jc, UiTheme.DANGER);
            case "danger-btn" -> {
                if (jc instanceof AbstractButton btn) {
                    btn.setForeground(UiTheme.DANGER);
                }
            }
            case "topbar", "settings-card" -> {
                jc.setBackground(UiTheme.CARD);
                if ("settings-card".equals(role)) {
                    jc.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UiTheme.BORDER),
                        BorderFactory.createEmptyBorder(20, 20, 20, 20)
                    ));
                }
            }
            case "login-left" -> jc.setBackground(UiTheme.LOGIN_LEFT);
            case "login-right" -> jc.setBackground(UiTheme.LOGIN_RIGHT);
            case "primary-text" -> {
                if (jc instanceof JLabel label) {
                    label.setForeground(UiTheme.PRIMARY);
                }
            }
            case "link-btn" -> styleLinkButton((JButton) jc);
            case "theme-box" -> {
                jc.setBackground(UiTheme.BG);
                jc.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(UiTheme.BORDER),
                        "Light / Dark Theme"
                    ),
                    BorderFactory.createEmptyBorder(8, 10, 10, 10)
                ));
            }
            case "theme-choice" -> refreshThemeChoiceButton((JButton) jc);
            default -> { }
        }
    }

    private static void refreshThemeChoiceButton(JButton btn) {
        Object darkProp = btn.getClientProperty("theme.dark");
        boolean isDarkBtn = Boolean.TRUE.equals(darkProp);
        boolean active = isDarkBtn == UiTheme.isDark();
        btn.setFont(UiTheme.bodyFont());
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(active ? UiTheme.PRIMARY : UiTheme.BORDER),
            BorderFactory.createEmptyBorder(8, 16, 8, 16)
        ));
        if (active) {
            btn.setBackground(UiTheme.PRIMARY);
            btn.setForeground(Color.WHITE);
        } else {
            btn.setBackground(UiTheme.CARD);
            btn.setForeground(UiTheme.TEXT);
        }
    }

    private static void applyDefaultTheming(JComponent jc) {
        if (jc instanceof JLabel label) {
            label.setForeground(UiTheme.TEXT);
        } else if (jc instanceof JTextComponent text) {
            text.setForeground(UiTheme.TEXT);
            text.setBackground(UiTheme.CARD);
            text.setCaretColor(UiTheme.TEXT);
        } else if (jc instanceof JComboBox<?> combo) {
            combo.setForeground(UiTheme.TEXT);
            combo.setBackground(UiTheme.CARD);
        } else if (jc instanceof AbstractButton btn) {
            String roleStr = btn.getClientProperty("ui.role") == null
                ? "" : btn.getClientProperty("ui.role").toString();
            if (roleStr.isEmpty()) {
                btn.setForeground(UiTheme.TEXT);
                if (btn instanceof JButton jbtn) {
                    UiTheme.styleSecondaryButton(jbtn);
                    jbtn.putClientProperty("ui.role", "secondary-btn");
                }
            }
        } else if (jc instanceof JMenu menu) {
            menu.setForeground(UiTheme.TEXT);
            menu.setBackground(UiTheme.BG);
        } else if (jc instanceof JMenuItem item) {
            item.setForeground(UiTheme.TEXT);
            item.setBackground(UiTheme.CARD);
        }
    }

    private static void styleLinkButton(JButton btn) {
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setForeground(UiTheme.PRIMARY);
    }

    private static void styleSecondaryButton(JButton btn) {
        UiTheme.styleSecondaryButton(btn);
    }

    private static void styleSidebarAction(JButton btn, Color fg) {
        btn.setFont(UiTheme.bodyFont());
        btn.setBackground(UiTheme.SIDEBAR);
        btn.setForeground(fg);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
    }

    private static void applyStructuralTheming(JComponent jc) {
        if (jc instanceof JTable table) {
            table.setBackground(UiTheme.CARD);
            table.setForeground(UiTheme.TEXT);
            table.setGridColor(UiTheme.BORDER);
            JTableHeader header = table.getTableHeader();
            if (header != null) {
                header.setBackground(UiTheme.BG);
                header.setForeground(UiTheme.TEXT);
            }
        }
        if (jc instanceof JScrollPane scroll) {
            Component view = scroll.getViewport().getView();
            if (view instanceof JComponent viewComp) {
                Object viewRole = viewComp.getClientProperty("ui.role");
                if (viewRole == null || "card".equals(viewRole.toString())) {
                    scroll.getViewport().setBackground(UiTheme.CARD);
                } else if ("sidebar-scroll".equals(String.valueOf(scroll.getClientProperty("ui.role")))) {
                    scroll.getViewport().setBackground(UiTheme.SIDEBAR);
                } else {
                    scroll.getViewport().setBackground(UiTheme.CARD);
                }
            } else {
                scroll.getViewport().setBackground(UiTheme.CARD);
            }
            scroll.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));
        }
    }

    private static void refreshTodayPanel(JComponent jc) {
        jc.setBackground(UiTheme.CARD);
        jc.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));
    }

    private static void refreshSidebarMenu(JComponent jc) {
        if (jc instanceof ui.components.SidebarMenuButton btn) {
            btn.refreshTheme();
        }
    }
}
