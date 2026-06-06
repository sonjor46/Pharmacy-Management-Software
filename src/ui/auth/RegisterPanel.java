package ui.auth;

import dao.UserDAO;
import model.User;
import util.UiTheme;

import javax.swing.*;
import java.awt.*;

public class RegisterPanel extends JPanel {

    public interface RegisterListener {
        void onRegistered();
        void showLogin();
    }

    private final RegisterListener listener;
    private final UserDAO userDAO = new UserDAO();
    private final JTextField usernameField = new JTextField(16);
    private final JTextField emailField = new JTextField(16);
    private final JTextField fullNameField = new JTextField(16);
    private final JTextField phoneField = new JTextField(16);
    private final JPasswordField passField = new JPasswordField(16);
    private final JPasswordField confirmField = new JPasswordField(16);

    public RegisterPanel(RegisterListener listener) {
        this.listener = listener;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        putClientProperty("ui.role", "login-right");
        setBackground(UiTheme.LOGIN_RIGHT);
        setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JLabel title = new JLabel("Fast Register");
        title.putClientProperty("ui.role", "text");
        title.setForeground(UiTheme.TEXT);
        title.setFont(UiTheme.titleFont());
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(title);
        add(Box.createVerticalStrut(4));
        JLabel sub = new JLabel("Create account — same data works for login");
        sub.putClientProperty("ui.role", "muted");
        sub.setForeground(UiTheme.MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        add(sub);
        add(Box.createVerticalStrut(16));

        add(field("Username *", usernameField));
        add(field("Gmail / Email *", emailField));
        add(field("Full Name", fullNameField));
        add(field("Phone", phoneField));
        add(field("Password *", passField));
        add(field("Confirm Password *", confirmField));
        add(Box.createVerticalStrut(12));

        JButton regBtn = UiTheme.primaryButton("Register");
        regBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        regBtn.addActionListener(e -> register());
        add(regBtn);
        add(Box.createVerticalStrut(10));

        JButton loginLink = new JButton("Already registered? Login");
        loginLink.putClientProperty("ui.role", "link-btn");
        loginLink.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginLink.addActionListener(e -> listener.showLogin());
        add(loginLink);
    }

    private Component field(String label, JComponent c) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel l = new JLabel(label);
        l.putClientProperty("ui.role", "text");
        l.setForeground(UiTheme.TEXT);
        p.add(l);
        c.setMaximumSize(new Dimension(300, 30));
        p.add(c);
        p.add(Box.createVerticalStrut(8));
        return p;
    }

    private void register() {
        String pass = new String(passField.getPassword());
        String confirm = new String(confirmField.getPassword());
        if (!pass.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.");
            return;
        }

        User u = new User();
        u.setUsername(usernameField.getText().trim());
        u.setEmail(emailField.getText().trim());
        u.setFullName(fullNameField.getText().trim());
        u.setPhone(phoneField.getText().trim());

        String error = userDAO.register(u, pass);
        if (error == null) {
            JOptionPane.showMessageDialog(this, "Registration successful! Please login with the same username/email and password.");
            listener.onRegistered();
        } else {
            JOptionPane.showMessageDialog(this, error);
        }
    }
}
