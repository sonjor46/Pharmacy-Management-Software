package ui;

import database.DatabaseConnection;
import model.User;
import ui.components.SidebarMenuButton;
import ui.components.ThemeToggleSwitch;
import util.SessionManager;
import util.ThemeSupport;
import util.UiTheme;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame implements UiTheme.ThemeChangeListener {

    private final User user;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Map<String, SidebarMenuButton> menuMap = new LinkedHashMap<>();
    private String currentPageKey = "dashboard";

    private final DashboardPanel dashboardPanel;
    private final MedicinePanel medicinePanel;
    private final MedicinePanel productMedicinePanel;
    private final CustomerPanel customerPanel;
    private final SalesPanel salesPanel;
    private final ReportPanel reportPanel;
    private final SupplierPanel supplierPanel;
    private final PurchasePanel purchasePanel;
    private final OrderPanel orderPanel;
    private final InvoicePanel invoicePanel;
    private final SettingsPanel settingsPanel;
    private final HelpPanel helpPanel;
    private final ProductPanel productPanel;

    private JPanel sidebarPanel;
    private JPanel topBarPanel;
    private JLabel topGreetLabel;
    private JLabel topEmailLabel;
    private JLabel sidebarLogo;
    private JPanel sidebarBottom;
    private ThemeToggleSwitch themeToggle;
    private boolean themeToggledFromSwitch;

    public MainFrame(User user) {
        this.user = user;
        SessionManager.login(user);
        UiTheme.applyGlobal();
        UiTheme.addThemeChangeListener(this);
        DatabaseConnection.initTables();

        setTitle("New Pharma - Dashboard");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1280, 760);
        setMinimumSize(new Dimension(1000, 600));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                exitApplication();
            }
        });

        medicinePanel = new MedicinePanel();
        productMedicinePanel = new MedicinePanel();
        customerPanel = new CustomerPanel();
        salesPanel = new SalesPanel(medicinePanel);
        reportPanel = new ReportPanel();
        supplierPanel = new SupplierPanel();
        purchasePanel = new PurchasePanel();
        orderPanel = new OrderPanel();
        invoicePanel = new InvoicePanel();
        settingsPanel = new SettingsPanel();
        helpPanel = new HelpPanel();
        productPanel = new ProductPanel(productMedicinePanel);
        dashboardPanel = new DashboardPanel(user.getDisplayName());

        UiTheme.markBg(contentPanel);
        addPanel("dashboard", dashboardPanel);
        addPanel("purchase", purchasePanel);
        addPanel("sale", salesPanel);
        addPanel("product", productPanel);
        addPanel("suppliers", supplierPanel);
        addPanel("customer", customerPanel);
        addPanel("medicine", medicinePanel);
        addPanel("invoice", invoicePanel);
        addPanel("orders", orderPanel);
        addPanel("report", reportPanel);
        addPanel("help", helpPanel);
        addPanel("settings", settingsPanel);

        setJMenuBar(buildMenuBar());
        sidebarPanel = buildSidebar();
        topBarPanel = buildTopBar();
        add(sidebarPanel, BorderLayout.WEST);
        add(topBarPanel, BorderLayout.NORTH);
        add(contentPanel, BorderLayout.CENTER);

        showPage("dashboard", "Dashboard");
    }

    private void addPanel(String key, JComponent panel) {
        JPanel wrap = new JPanel(new BorderLayout());
        UiTheme.markBg(wrap);
        wrap.add(panel, BorderLayout.CENTER);
        contentPanel.add(wrap, key);
    }

    private JMenuBar buildMenuBar() {
        JMenuBar bar = new JMenuBar();
        bar.putClientProperty("ui.role", "bg");
        JMenu file = new JMenu("File");
        JMenuItem themeItem = new JMenuItem("Toggle Light / Dark Theme");
        themeItem.addActionListener(e -> {
            themeToggledFromSwitch = false;
            UiTheme.toggleTheme(this);
        });
        JMenuItem exitItem = new JMenuItem("Exit Application");
        exitItem.addActionListener(e -> exitApplication());
        JMenuItem logoutItem = new JMenuItem("Logout");
        logoutItem.addActionListener(e -> logout());
        file.add(themeItem);
        file.add(logoutItem);
        file.addSeparator();
        file.add(exitItem);
        bar.add(file);
        return bar;
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel(new BorderLayout());
        UiTheme.markSidebar(side);
        side.setPreferredSize(new Dimension(240, 0));
        side.putClientProperty("ui.role", "sidebar-chrome");
        side.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, UiTheme.BORDER));

        sidebarLogo = new JLabel("  Pharma");
        sidebarLogo.putClientProperty("ui.role", "primary-text");
        sidebarLogo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        sidebarLogo.setForeground(UiTheme.PRIMARY);
        sidebarLogo.setBorder(BorderFactory.createEmptyBorder(20, 12, 16, 12));
        side.add(sidebarLogo, BorderLayout.NORTH);

        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        UiTheme.markSidebar(menu);
        menu.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));

        addMenu(menu, "Dashboard", "dashboard");
        addMenuLabel(menu, "MENU");
        addMenu(menu, "Purchase", "purchase");
        addMenu(menu, "Sale", "sale");
        addMenu(menu, "Product", "product");
        addMenu(menu, "Suppliers", "suppliers");
        addMenuLabel(menu, "OTHERS");
        addMenu(menu, "Customer", "customer");
        addMenu(menu, "Medicine", "medicine");
        addMenu(menu, "Invoice", "invoice");
        addMenu(menu, "Orders", "orders");
        addMenuLabel(menu, "PREFERENCES");
        addMenu(menu, "Sales Report", "report");
        addMenu(menu, "Help & Support", "help");
        addMenu(menu, "Settings", "settings");

        menu.add(Box.createVerticalGlue());

        JScrollPane scroll = new JScrollPane(menu);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getViewport().setBackground(UiTheme.SIDEBAR);
        scroll.putClientProperty("ui.role", "sidebar-scroll");
        scroll.setPreferredSize(new Dimension(240, 400));
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        side.add(scroll, BorderLayout.CENTER);

        sidebarBottom = new JPanel();
        sidebarBottom.setLayout(new BoxLayout(sidebarBottom, BoxLayout.Y_AXIS));
        UiTheme.markSidebar(sidebarBottom);
        sidebarBottom.putClientProperty("ui.role", "sidebar-bottom");
        sidebarBottom.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.BORDER),
            BorderFactory.createEmptyBorder(10, 12, 14, 12)
        ));

        JButton logoutBtn = createBottomButton("Logout", UiTheme.MUTED);
        logoutBtn.putClientProperty("ui.role", "sidebar-action");
        logoutBtn.addActionListener(e -> logout());
        JButton exitBtn = createBottomButton("Exit Application", UiTheme.DANGER);
        exitBtn.putClientProperty("ui.role", "danger-action");
        exitBtn.addActionListener(e -> exitApplication());

        sidebarBottom.add(logoutBtn);
        sidebarBottom.add(Box.createVerticalStrut(6));
        sidebarBottom.add(exitBtn);
        side.add(sidebarBottom, BorderLayout.SOUTH);

        return side;
    }

    private JButton createBottomButton(String text, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(UiTheme.bodyFont());
        btn.setForeground(fg);
        btn.setBackground(UiTheme.SIDEBAR);
        btn.setBorderPainted(true);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(true);
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UiTheme.BORDER),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void addMenuLabel(JPanel menu, String text) {
        JLabel l = new JLabel("  " + text);
        l.putClientProperty("ui.role", "muted");
        l.setFont(new Font("Segoe UI", Font.BOLD, 11));
        l.setForeground(UiTheme.MUTED);
        l.setBorder(BorderFactory.createEmptyBorder(14, 8, 4, 8));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        menu.add(l);
    }

    private void addMenu(JPanel menu, String label, String key) {
        SidebarMenuButton item = new SidebarMenuButton(label, () -> showPage(key, label));
        menu.add(item);
        menuMap.put(key, item);
    }

    private JPanel buildTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        UiTheme.markCard(top);
        top.putClientProperty("ui.role", "topbar");
        top.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.BORDER),
            BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));

        topGreetLabel = new JLabel("Hello, " + user.getDisplayName() + " !");
        topGreetLabel.putClientProperty("ui.role", "text");
        topGreetLabel.setFont(UiTheme.headingFont());
        topGreetLabel.setForeground(UiTheme.TEXT);
        top.add(topGreetLabel, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        topEmailLabel = new JLabel(user.getEmail());
        topEmailLabel.putClientProperty("ui.role", "muted");
        topEmailLabel.setForeground(UiTheme.MUTED);
        right.add(topEmailLabel);

        themeToggle = new ThemeToggleSwitch(this);
        themeToggle.setToggleListener(toDark -> themeToggledFromSwitch = true);
        right.add(themeToggle);

        JButton exitQuick = new JButton("Exit");
        exitQuick.putClientProperty("ui.role", "danger-btn");
        exitQuick.setForeground(UiTheme.DANGER);
        exitQuick.setBackground(UiTheme.CARD);
        exitQuick.setFocusPainted(false);
        exitQuick.setBorderPainted(false);
        exitQuick.setContentAreaFilled(false);
        exitQuick.addActionListener(e -> exitApplication());
        right.add(exitQuick);
        top.add(right, BorderLayout.EAST);
        return top;
    }

    private void showPage(String key, String label) {
        if (!menuMap.containsKey(key)) {
            return;
        }
        currentPageKey = key;
        cardLayout.show(contentPanel, key);
        contentPanel.revalidate();
        contentPanel.repaint();

        for (Map.Entry<String, SidebarMenuButton> e : menuMap.entrySet()) {
            e.getValue().setSelected(e.getKey().equals(key));
        }

        setTitle("Pharma - " + label);
        refreshPage(key);
    }

    private void refreshPage(String key) {
        try {
            switch (key) {
                case "dashboard":
                    dashboardPanel.refresh();
                    break;
                case "medicine":
                    medicinePanel.loadTable();
                    break;
                case "product":
                    productMedicinePanel.loadTable();
                    break;
                case "customer":
                    customerPanel.loadTable();
                    break;
                case "sale":
                    salesPanel.loadMedicines();
                    salesPanel.loadCustomers();
                    salesPanel.loadSalesTable();
                    break;
                case "report":
                    reportPanel.refresh();
                    break;
                case "suppliers":
                    supplierPanel.loadTable();
                    break;
                case "purchase":
                    purchasePanel.loadSuppliers();
                    purchasePanel.loadTable();
                    break;
                case "orders":
                    orderPanel.reloadCombos();
                    orderPanel.loadTable();
                    break;
                case "invoice":
                    invoicePanel.loadTable();
                    break;
                default:
                    break;
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Could not refresh page: " + ex.getMessage(),
                "Warning", JOptionPane.WARNING_MESSAGE);
        }
    }

    public void refreshAll() {
        refreshPage(currentPageKey);
    }

    @Override
    public void onThemeChanged(UiTheme.Mode mode) {
        refreshChrome();
        dashboardPanel.refreshTheme();
        settingsPanel.refreshTheme();
        ThemeSupport.refreshTree(getContentPane());
        ThemeSupport.refreshTree(getJMenuBar());
        if (themeToggle != null) {
            if (themeToggledFromSwitch) {
                themeToggle.syncFromTheme();
            } else {
                themeToggle.syncFromThemeAnimated();
            }
            themeToggle.setSwitchEnabled(true);
        }
        themeToggledFromSwitch = false;
        repaint();
    }

    private void refreshChrome() {
        sidebarPanel.setBackground(UiTheme.SIDEBAR);
        sidebarPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, UiTheme.BORDER));
        sidebarLogo.setForeground(UiTheme.PRIMARY);
        topBarPanel.setBackground(UiTheme.CARD);
        topBarPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.BORDER),
            BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));
        topGreetLabel.setForeground(UiTheme.TEXT);
        topEmailLabel.setForeground(UiTheme.MUTED);
        if (themeToggle != null) {
            themeToggle.syncFromTheme();
        }
        sidebarBottom.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.BORDER),
            BorderFactory.createEmptyBorder(10, 12, 14, 12)
        ));
        for (SidebarMenuButton btn : menuMap.values()) {
            btn.refreshTheme();
        }
        contentPanel.setBackground(UiTheme.BG);
    }

    private void logout() {
        int ok = JOptionPane.showConfirmDialog(this,
            "Logout and return to login screen?",
            "Logout", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            UiTheme.removeThemeChangeListener(this);
            SessionManager.logout();
            dispose();
            new LoginFrame().setVisible(true);
        }
    }

    private void exitApplication() {
        int ok = JOptionPane.showConfirmDialog(this,
            "Exit Pharmacy Management System?",
            "Exit", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            UiTheme.removeThemeChangeListener(this);
            SessionManager.logout();
            dispose();
            System.exit(0);
        }
    }
}
