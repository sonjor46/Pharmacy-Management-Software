package ui;

import dao.UserDAO;
import model.User;
import util.SessionManager;
import util.ThemeSupport;
import util.UiTheme;

import javax.swing.*;
import java.awt.*;

public class SettingsPanel extends JPanel {

    private final UserDAO userDAO = new UserDAO();
    private final JTextField fullNameField = new JTextField(20);
    private final JTextField emailField = new JTextField(20);
    private final JTextField phoneField = new JTextField(20);
    private final JPasswordField oldPass = new JPasswordField(16);
    private final JPasswordField newPass = new JPasswordField(16);
    private final JPanel card;
    private final JLabel headerLabel;

    public SettingsPanel() {
        setLayout(new BorderLayout());
        UiTheme.markBg(this);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        UiTheme.markCard(card);
        card.putClientProperty("ui.role", "settings-card");
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UiTheme.BORDER),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        User u = SessionManager.getCurrentUser();
        headerLabel = new JLabel("Settings - " + (u != null ? u.getUsername() : ""));
        headerLabel.putClientProperty("ui.role", "text");
        headerLabel.setForeground(UiTheme.TEXT);
        headerLabel.setFont(UiTheme.headingFont());
        card.add(headerLabel);
        card.add(Box.createVerticalStrut(16));

        card.add(row("Full Name", fullNameField));
        card.add(row("Email", emailField));
        card.add(row("Phone", phoneField));
        JButton saveProfile = UiTheme.primaryButton("Save Profile");
        saveProfile.addActionListener(e -> saveProfile());
        card.add(saveProfile);
        card.add(Box.createVerticalStrut(20));

        JLabel passTitle = new JLabel("Change Password");
        passTitle.putClientProperty("ui.role", "text");
        passTitle.setForeground(UiTheme.TEXT);
        passTitle.setFont(UiTheme.headingFont());
        card.add(passTitle);
        card.add(row("Old Password", oldPass));
        card.add(row("New Password", newPass));
        JButton changePass = UiTheme.secondaryButton("Update Password");
        changePass.addActionListener(e -> changePassword());
        card.add(changePass);

        tagField(fullNameField);
        tagField(emailField);
        tagField(phoneField);
        tagField(oldPass);
        tagField(newPass);

        if (u != null) {
            fullNameField.setText(u.getFullName() != null ? u.getFullName() : "");
            emailField.setText(u.getEmail());
            phoneField.setText(u.getPhone() != null ? u.getPhone() : "");
        }

        add(card, BorderLayout.NORTH);
    }

    private static void tagField(JTextField field) {
        field.putClientProperty("ui.role", "text");
        field.setForeground(UiTheme.TEXT);
        field.setBackground(UiTheme.CARD);
        field.setCaretColor(UiTheme.TEXT);
    }

    public void refreshTheme() {
        card.setBackground(UiTheme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UiTheme.BORDER),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        ThemeSupport.refreshTree(this);
        repaint();
    }

    private Component row(String label, JComponent field) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.setOpaque(false);
        JLabel l = new JLabel(label + ": ");
        l.putClientProperty("ui.role", "text");
        l.setForeground(UiTheme.TEXT);
        p.add(l);
        p.add(field);
        return p;
    }

    private void saveProfile() {
        User u = SessionManager.getCurrentUser();
        if (u == null) {
            return;
        }
        u.setFullName(fullNameField.getText().trim());
        u.setEmail(emailField.getText().trim());
        u.setPhone(phoneField.getText().trim());
        if (userDAO.updateProfile(u)) {
            SessionManager.login(userDAO.getById(u.getId()));
            JOptionPane.showMessageDialog(this, "Profile saved.");
        }
    }

    private void changePassword() {
        User u = SessionManager.getCurrentUser();
        if (u == null) {
            return;
        }
        String oldP = new String(oldPass.getPassword());
        String newP = new String(newPass.getPassword());
        if (userDAO.changePassword(u.getId(), oldP, newP)) {
            JOptionPane.showMessageDialog(this, "Password updated.");
            oldPass.setText("");
            newPass.setText("");
        } else {
            JOptionPane.showMessageDialog(this, "Old password is wrong.");
        }
    }
}
