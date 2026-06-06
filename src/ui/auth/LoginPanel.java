package ui.auth;

import dao.UserDAO;
import model.User;
import util.SessionManager;
import util.UiTheme;

import javax.swing.*;
import java.awt.*;

public class LoginPanel extends JPanel {

    public interface LoginListener {
        void onLoginSuccess(User user);
        void showRegister();
    }

    private final LoginListener listener;
    private final UserDAO userDAO = new UserDAO();
    private final JTextField userField = new JTextField(18);
    private final JPasswordField passField = new JPasswordField(18);

    public LoginPanel(LoginListener listener) {
        this.listener = listener;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        putClientProperty("ui.role", "login-right");
        setBackground(UiTheme.LOGIN_RIGHT);
        setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JLabel title = new JLabel("Welcome Back");
        title.putClientProperty("ui.role", "text");
        title.setForeground(UiTheme.TEXT);
        title.setFont(UiTheme.titleFont());
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Login with your username or email");
        sub.putClientProperty("ui.role", "muted");
        sub.setForeground(UiTheme.MUTED);
        sub.setFont(UiTheme.bodyFont());
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        add(title);
        add(Box.createVerticalStrut(6));
        add(sub);
        add(Box.createVerticalStrut(24));
        add(labeled("Username or Email", userField));
        add(Box.createVerticalStrut(12));
        add(labeled("Password", passField));
        add(Box.createVerticalStrut(20));

        JButton loginBtn = UiTheme.primaryButton("Login");
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginBtn.addActionListener(e -> doLogin());
        add(loginBtn);
        add(Box.createVerticalStrut(14));

        JButton regLink = new JButton("New user? Register fast");
        regLink.putClientProperty("ui.role", "link-btn");
        regLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        regLink.setAlignmentX(Component.LEFT_ALIGNMENT);
        regLink.addActionListener(e -> listener.showRegister());
        add(regLink);

        passField.addActionListener(e -> doLogin());
    }

    private JPanel labeled(String label, JComponent field) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel l = new JLabel(label);
        l.putClientProperty("ui.role", "text");
        l.setForeground(UiTheme.TEXT);
        l.setFont(UiTheme.bodyFont());
        field.setMaximumSize(new Dimension(320, 32));
        p.add(l);
        p.add(Box.createVerticalStrut(4));
        p.add(field);
        return p;
    }

    private void doLogin() {
        String user = userField.getText().trim();
        String pass = new String(passField.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter username/email and password.");
            return;
        }
        User logged = userDAO.login(user, pass);
        if (logged != null) {
            SessionManager.login(logged);
            listener.onLoginSuccess(logged);
        } else {
            JOptionPane.showMessageDialog(this, "Invalid login. Enter correct username/email and password you have registered with.");
        }
    }
}
