package util;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
public final class UiTheme {

    public enum Mode { LIGHT, DARK }

    public interface ThemeChangeListener {
        void onThemeChanged(Mode mode);
    }

    private static final List<ThemeChangeListener> LISTENERS = new ArrayList<>();

    private static Mode mode = Mode.LIGHT;

    public static Color PRIMARY = new Color(37, 99, 235);
    public static Color PRIMARY_DARK = new Color(29, 78, 216);
    public static Color BG = new Color(243, 244, 246);
    public static Color CARD = Color.WHITE;
    public static Color TEXT = Color.BLACK;
    public static Color MUTED = new Color(75, 85, 99);
    public static Color SIDEBAR = Color.WHITE;
    public static Color BORDER = new Color(229, 231, 235);
    public static Color SIDEBAR_SELECTED = new Color(239, 246, 255);
    public static Color SIDEBAR_HOVER = new Color(248, 250, 252);
    public static Color SUCCESS = new Color(16, 185, 129);
    public static Color WARNING = new Color(245, 158, 11);
    public static Color DANGER = new Color(239, 68, 68);
    public static Color LOGIN_LEFT = new Color(224, 242, 254);
    public static Color LOGIN_RIGHT = Color.WHITE;

    private static final Color[] LIGHT = {
        new Color(37, 99, 235), new Color(29, 78, 216),
        new Color(243, 244, 246), color(255, 255, 255),
        Color.BLACK, new Color(75, 85, 99),
        color(255, 255, 255), new Color(229, 231, 235),
        new Color(239, 246, 255), new Color(248, 250, 252),
        new Color(224, 242, 254), color(255, 255, 255)
    };

    private static final Color[] DARK = {
        new Color(96, 165, 250), new Color(59, 130, 246),
        new Color(17, 24, 39), new Color(31, 41, 55),
        Color.WHITE, new Color(209, 213, 219),
        new Color(24, 33, 47), new Color(55, 65, 81),
        new Color(30, 58, 95), new Color(55, 65, 81),
        new Color(15, 23, 42), new Color(17, 24, 39)
    };

    private UiTheme() {}

    private static Color color(int r, int g, int b) {
        return new Color(r, g, b);
    }

    public static Mode getMode() {
        return mode;
    }

    public static boolean isDark() {
        return mode == Mode.DARK;
    }

    public static void addThemeChangeListener(ThemeChangeListener listener) {
        if (listener != null && !LISTENERS.contains(listener)) {
            LISTENERS.add(listener);
        }
    }

    public static void removeThemeChangeListener(ThemeChangeListener listener) {
        LISTENERS.remove(listener);
    }

    public static void toggleTheme(Window window) {
        if (ThemeTransitionAnimator.isAnimating()) {
            return;
        }
        setMode(isDark() ? Mode.LIGHT : Mode.DARK, window, true);
    }

    public static void setMode(Mode newMode, Window window, boolean animate) {
        if (newMode == mode || ThemeTransitionAnimator.isAnimating()) {
            return;
        }
        Mode target = newMode;
        if (animate && window != null) {
            ThemeTransitionAnimator.play(window, target, () -> applyMode(target, window));
        } else {
            applyMode(target, window);
        }
    }

    private static void applyMode(Mode newMode, Window window) {
        mode = newMode;
        applyPalette(newMode == Mode.DARK ? DARK : LIGHT);
        applyGlobal();
        fireThemeChanged();
        refreshWindowTree(window);
    }

    static void applyPalette(Color[] palette) {
        PRIMARY = palette[0];
        PRIMARY_DARK = palette[1];
        BG = palette[2];
        CARD = palette[3];
        TEXT = palette[4];
        MUTED = palette[5];
        SIDEBAR = palette[6];
        BORDER = palette[7];
        SIDEBAR_SELECTED = palette[8];
        SIDEBAR_HOVER = palette[9];
        LOGIN_LEFT = palette[10];
        LOGIN_RIGHT = palette[11];
    }

    static Color[] snapshotPalette() {
        return new Color[]{
            PRIMARY, PRIMARY_DARK, BG, CARD, TEXT, MUTED, SIDEBAR, BORDER,
            SIDEBAR_SELECTED, SIDEBAR_HOVER, LOGIN_LEFT, LOGIN_RIGHT
        };
    }

    static Color[] lightPalette() {
        return copyPalette(LIGHT);
    }

    static Color[] darkPalette() {
        return copyPalette(DARK);
    }

    private static Color[] copyPalette(Color[] src) {
        Color[] copy = new Color[src.length];
        for (int i = 0; i < src.length; i++) {
            copy[i] = new Color(src[i].getRGB());
        }
        return copy;
    }

    static Color[] blendPalettes(Color[] from, Color[] to, float t) {
        Color[] blended = new Color[from.length];
        for (int i = 0; i < from.length; i++) {
            blended[i] = blend(from[i], to[i], t);
        }
        return blended;
    }

    private static Color blend(Color a, Color b, float t) {
        return new Color(
            clamp((int) (a.getRed() + (b.getRed() - a.getRed()) * t)),
            clamp((int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t)),
            clamp((int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t))
        );
    }

    private static int clamp(int v) {
        return Math.max(0, Math.min(255, v));
    }

    static void refreshWindowTree(Window window) {
        if (window == null) {
            return;
        }
        if (window instanceof RootPaneContainer rpc) {
            ThemeSupport.refreshTree(rpc.getRootPane());
        } else if (window instanceof java.awt.Container container) {
            ThemeSupport.refreshTree(container);
        }
        window.repaint();
    }

    private static void fireThemeChanged() {
        for (ThemeChangeListener listener : new ArrayList<>(LISTENERS)) {
            listener.onThemeChanged(mode);
        }
    }

    public static void applyGlobal() {
        UIManager.put("Panel.background", BG);
        UIManager.put("OptionPane.background", CARD);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("Table.background", CARD);
        UIManager.put("Table.foreground", TEXT);
        UIManager.put("Table.selectionBackground", PRIMARY);
        UIManager.put("Table.selectionForeground", Color.WHITE);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("TableHeader.background", BG);
        UIManager.put("TableHeader.foreground", TEXT);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Button.foreground", TEXT);
        UIManager.put("Button.background", CARD);
        UIManager.put("TextField.background", CARD);
        UIManager.put("TextField.foreground", TEXT);
        UIManager.put("TextField.caretForeground", TEXT);
        UIManager.put("PasswordField.background", CARD);
        UIManager.put("PasswordField.foreground", TEXT);
        UIManager.put("PasswordField.caretForeground", TEXT);
        UIManager.put("TextArea.background", CARD);
        UIManager.put("TextArea.foreground", TEXT);
        UIManager.put("TextArea.caretForeground", TEXT);
        UIManager.put("ComboBox.background", CARD);
        UIManager.put("ComboBox.foreground", TEXT);
        UIManager.put("ComboBox.selectionBackground", PRIMARY);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);
        UIManager.put("Menu.foreground", TEXT);
        UIManager.put("Menu.background", BG);
        UIManager.put("MenuItem.foreground", TEXT);
        UIManager.put("MenuItem.background", CARD);
        UIManager.put("MenuBar.background", BG);
        UIManager.put("ScrollPane.background", BG);
        UIManager.put("Viewport.background", CARD);
        UIManager.put("TitledBorder.titleColor", TEXT);
    }

    public static void markBg(JComponent c) {
        c.putClientProperty("ui.role", "bg");
        c.setBackground(BG);
    }

    public static void markCard(JComponent c) {
        c.putClientProperty("ui.role", "card");
        c.setBackground(CARD);
    }

    public static void markSidebar(JComponent c) {
        c.putClientProperty("ui.role", "sidebar");
        c.setBackground(SIDEBAR);
    }

    public static void markText(JLabel label) {
        label.putClientProperty("ui.role", "text");
        label.setForeground(TEXT);
    }

    public static void markMuted(JLabel label) {
        label.putClientProperty("ui.role", "muted");
        label.setForeground(MUTED);
    }

    public static Font titleFont() {
        return new Font("Segoe UI", Font.BOLD, 22);
    }

    public static Font headingFont() {
        return new Font("Segoe UI", Font.BOLD, 16);
    }

    public static Font bodyFont() {
        return new Font("Segoe UI", Font.PLAIN, 13);
    }

    public static JLabel formLabel(String text) {
        JLabel label = new JLabel(text);
        markText(label);
        label.setFont(bodyFont());
        return label;
    }

    public static JButton secondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.putClientProperty("ui.role", "secondary-btn");
        styleSecondaryButton(btn);
        return btn;
    }

    public static void styleSecondaryButton(JButton btn) {
        btn.setFont(bodyFont());
        btn.setBackground(CARD);
        btn.setForeground(TEXT);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            new EmptyBorder(6, 14, 6, 14)
        ));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static JButton primaryButton(String text) {
        JButton btn = new JButton(text);
        btn.putClientProperty("ui.role", "primary-btn");
        stylePrimaryButton(btn);
        return btn;
    }

    public static void stylePrimaryButton(JButton btn) {
        btn.setFont(bodyFont());
        btn.setBackground(PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(10, 18, 10, 18));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static JButton sidebarButton(String text) {
        JButton btn = new JButton(text);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(bodyFont());
        btn.setBackground(SIDEBAR);
        btn.setForeground(TEXT);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(12, 20, 12, 20));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static void styleSidebarSelected(JButton btn) {
        btn.setBackground(SIDEBAR_SELECTED);
        btn.setForeground(PRIMARY);
    }

    public static void styleSidebarNormal(JButton btn) {
        btn.setBackground(SIDEBAR);
        btn.setForeground(TEXT);
    }

    public static javax.swing.border.Border cardBorder() {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        );
    }
}
