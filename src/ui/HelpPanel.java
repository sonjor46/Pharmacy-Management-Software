package ui;

import util.UiTheme;

import javax.swing.*;
import java.awt.*;

public class HelpPanel extends JPanel {

    public HelpPanel() {
        UiTheme.markBg(this);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        setLayout(new BorderLayout());

        JTextArea text = new JTextArea(
            "Pharma - Pharmacy Management System Help\n\n" +
            "1. Register with username, email, password (remember these for login).\n" +
            "2. After login, Dashboard opens first with summary and charts.\n" +
            "3. Use sidebar: Purchase, Sale, Product, Suppliers, Customer, Medicine, Invoice, Orders.\n" +
            "4. Sales Report shows totals and low stock.\n" +
            "5. Settings: update profile and password.\n\n" +
            "Run Main.java to start the application."
        );
        text.setEditable(false);
        text.setFont(UiTheme.bodyFont());
        text.putClientProperty("ui.role", "text");
        text.setForeground(UiTheme.TEXT);
        text.setBackground(UiTheme.CARD);
        text.setCaretColor(UiTheme.TEXT);
        text.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        add(new JScrollPane(text), BorderLayout.CENTER);
    }
}
