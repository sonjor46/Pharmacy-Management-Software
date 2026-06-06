package ui;

import database.DatabaseConnection;
import model.User;
import ui.auth.LoginPanel;
import ui.auth.RegisterPanel;
import ui.components.ThemeToggleSwitch;
import util.ImageLoader;
import util.ThemeSupport;
import util.UiTheme;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame implements UiTheme.ThemeChangeListener {

    private static final String LOGIN_IMAGE = "resources/images/pms_login.png";
    private static final String REGISTER_IMAGE = "resources/images/pms_register.png";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel rightPanel = new JPanel(cardLayout);
    private JPanel root;
    private JPanel left;
    private JLabel bannerLabel;
    private ThemeToggleSwitch themeToggle;
    private boolean themeToggledFromSwitch;
    public LoginFrame() {
        UiTheme.applyGlobal();
        UiTheme.addThemeChangeListener(this);
        DatabaseConnection.initTables();

        setTitle("New Pharma - Pharmacy Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 580);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        root = new JPanel(new BorderLayout());
        UiTheme.markCard(root);

        left = new JPanel(new BorderLayout());
        left.putClientProperty("ui.role", "login-left");
        left.setBackground(UiTheme.LOGIN_LEFT);
        left.setPreferredSize(new Dimension(480, 0));
        bannerLabel = new JLabel("", SwingConstants.CENTER);
        bannerLabel.putClientProperty("ui.role", "banner-image");
        left.add(bannerLabel, BorderLayout.CENTER);
        setBannerImage(false);
        root.add(left, BorderLayout.WEST);

        LoginPanel loginPanel = new LoginPanel(new LoginPanel.LoginListener() {
            @Override
            public void onLoginSuccess(User user) {
                openMainApp(user);
            }
            @Override
            public void showRegister() {
                setBannerImage(true);
                cardLayout.show(rightPanel, "register");
            }
        });

        RegisterPanel registerPanel = new RegisterPanel(new RegisterPanel.RegisterListener() {
            @Override
            public void onRegistered() {
                setBannerImage(false);
                cardLayout.show(rightPanel, "login");
            }
            @Override
            public void showLogin() {
                setBannerImage(false);
                cardLayout.show(rightPanel, "login");
            }
        });

        rightPanel.setBackground(UiTheme.LOGIN_RIGHT);
        rightPanel.putClientProperty("ui.role", "login-right");
        rightPanel.add(loginPanel, "login");
        rightPanel.add(registerPanel, "register");

        JPanel eastWrap = new JPanel(new BorderLayout());
        eastWrap.setOpaque(false);
        eastWrap.add(rightPanel, BorderLayout.CENTER);

        themeToggle = new ThemeToggleSwitch(this);
        themeToggle.setToggleListener(toDark -> themeToggledFromSwitch = true);
        JPanel themeBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        themeBar.setOpaque(false);
        themeBar.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 12));
        themeBar.add(themeToggle);
        eastWrap.add(themeBar, BorderLayout.NORTH);
        root.add(eastWrap, BorderLayout.CENTER);

        add(root);
    }

    private void setBannerImage(boolean register) {
        String path = register ? REGISTER_IMAGE : LOGIN_IMAGE;
        ImageIcon icon = ImageLoader.load(path, 460, 520);
        if (icon != null) {
            bannerLabel.setIcon(icon);
            bannerLabel.setText(null);
        } else {
            bannerLabel.setIcon(null);
            String title = register ? "Create Account" : "Pharmacy Management System";
            bannerLabel.setText("<html><center><h2>" + title + "</h2><p>Add "
                + (register ? "pms_register.png" : "pms_login.png")
                + " to resources/images/</p></center></html>");
            bannerLabel.putClientProperty("ui.role", "text");
            bannerLabel.setForeground(UiTheme.TEXT);
        }
    }

    private void openMainApp(User user) {
        UiTheme.removeThemeChangeListener(this);
        dispose();
        MainFrame main = new MainFrame(user);
        main.setVisible(true);
    }

    @Override
    public void onThemeChanged(UiTheme.Mode mode) {
        root.setBackground(UiTheme.LOGIN_RIGHT);
        left.setBackground(UiTheme.LOGIN_LEFT);
        rightPanel.setBackground(UiTheme.LOGIN_RIGHT);
        if (themeToggledFromSwitch) {
            themeToggle.syncFromTheme();
        } else {
            themeToggle.syncFromThemeAnimated();
        }
        themeToggledFromSwitch = false;
        themeToggle.setSwitchEnabled(true);
        ThemeSupport.refreshTree(root);
        if (bannerLabel.getIcon() == null) {
            bannerLabel.setForeground(UiTheme.TEXT);
        }
        repaint();
    }
}
