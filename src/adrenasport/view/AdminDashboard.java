package adrenasport.view;

import adrenasport.dao.AnalyticsDAO;
import adrenasport.model.User;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.LinearGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

public class AdminDashboard extends JFrame {

public static final Color RED = new Color(232, 32, 32);
public static final Color DARK = new Color(10, 10, 10);
public static final Color CARD = new Color(18, 18, 18, 220);
public static final Color TEXT = new Color(240, 240, 240);
public static final Color BORDER = new Color(70, 20, 20);
private static final Color MUTED = new Color(165, 165, 170);
private static final Color SOFT_LINE = new Color(232, 32, 32, 120);
private static final Image RUNNER_ICON = loadImage("runner-icon.png");

private final User user;
private final LocalDateTime loginTime = LocalDateTime.now();
private final AnalyticsDAO analyticsDAO = new AnalyticsDAO();
private final CardLayout contentLayout = new CardLayout();
private final JPanel contentPanel = new JPanel(contentLayout);
private final List<SidebarButton> sidebarButtons = new ArrayList<>();
private AnalyticsDAO.DashboardStats dashboardStats = new AnalyticsDAO.DashboardStats();
private Timer statsTimer;
private EmployeeManagementPanel employeePage;
private JobApplicationsPanel jobApplicationsPage;
private AnalyticsDashboardPanel analyticsPage;

public AdminDashboard(User user) {
    this.user = user;
    if (!isRole(user, "admin")) {
        buildAccessDenied();
        return;
    }

    setTitle("AdrenaSport - Admin Dashboard");
    setExtendedState(JFrame.MAXIMIZED_BOTH);
setMinimumSize(new Dimension(1400, 850));
setLocationRelativeTo(null);
setResizable(true);
setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
addWindowListener(new WindowAdapter() {
@Override
public void windowClosing(WindowEvent e) {
SessionExitScreen.showExit(AdminDashboard.this);
}
});

    DashboardRoot root = new DashboardRoot();
    root.setLayout(new BorderLayout());
    root.add(new Sidebar(), BorderLayout.WEST);

    contentPanel.setOpaque(false);
    contentPanel.add(createDashboardPage(), "Dashboard");
    contentPanel.add(createEmployeePage(), "Employee Management");
    contentPanel.add(createProductPage(), "Product Management");
    contentPanel.add(createOrderPage(), "Order Management");
    contentPanel.add(createPaymentPage(), "Payment Management");
    contentPanel.add(createCustomerPage(), "Customer Management");
    contentPanel.add(createJobApplicationsPage(), "Job Applications");
    contentPanel.add(createAnalyticsPage(), "Analytics Dashboard");
    contentPanel.add(createReportPage(), "Report");

    root.add(contentPanel, BorderLayout.CENTER);
    setContentPane(root);
    refreshDashboardStats();
    statsTimer = new Timer(10000, e -> refreshDashboardStats());
    statsTimer.start();
    showPage("Dashboard");
}

@Override
public void dispose() {
    if (statsTimer != null) {
        statsTimer.stop();
    }
    super.dispose();
}

private void buildAccessDenied() {
    setTitle("AdrenaSport - Access Denied");
    setSize(520, 230);
    setLocationRelativeTo(null);
    setResizable(false);
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

    JPanel panel = new JPanel(new BorderLayout(0, 12));
    panel.setBackground(DARK);
    panel.setBorder(new EmptyBorder(30, 34, 30, 34));

    JLabel title = new JLabel("Admin access only", SwingConstants.CENTER);
    title.setForeground(RED);
    title.setFont(new Font("Segoe UI", Font.BOLD, 24));

    JLabel text = new JLabel("This dashboard can be opened only by users with Admin role.", SwingConstants.CENTER);
    text.setForeground(TEXT);
    text.setFont(new Font("Segoe UI", Font.PLAIN, 14));

    JButton back = new JButton("Back to Login");
    back.setFocusPainted(false);
    back.addActionListener(e -> {
        new LoginFrame().setVisible(true);
        dispose();
    });

    panel.add(title, BorderLayout.NORTH);
    panel.add(text, BorderLayout.CENTER);
    panel.add(back, BorderLayout.SOUTH);
    setContentPane(panel);
}

private static boolean isRole(User user, String expectedRole) {
    String role = user == null || user.getRole() == null ? "" : user.getRole().trim();
    return role.equalsIgnoreCase(expectedRole);
}

private void showPage(String page) {
    if ("Employee Management".equals(page) && employeePage != null) {
        employeePage.refreshData();
    }
    if ("Job Applications".equals(page) && jobApplicationsPage != null) {
        jobApplicationsPage.refreshData();
    }
    if ("Analytics Dashboard".equals(page) && analyticsPage != null) {
        analyticsPage.refreshData();
    }
    if ("Dashboard".equals(page)) {
        refreshDashboardStats();
    }
    contentLayout.show(contentPanel, page);
    for (SidebarButton button : sidebarButtons) {
        button.setSelected(button.getText().equals(page));
    }
}

private void refreshDashboardStats() {
    dashboardStats = analyticsDAO.loadStats();
    contentPanel.repaint();
}

private JPanel createDashboardPage() {
    JPanel page = new JPanel(new BorderLayout(0, 0));
    page.setOpaque(false);
    page.setBorder(new EmptyBorder(8, 20, 18, 20));

    

    JPanel center = new JPanel(new GridBagLayout());
    center.setOpaque(false);
JPanel topWrapper = new JPanel(new GridBagLayout());
topWrapper.setOpaque(false);

HeaderPanel header = new HeaderPanel();
header.setPreferredSize(new Dimension(700, 120));

topWrapper.add(header);
JPanel leftStack = new JPanel(new GridBagLayout());
leftStack.setOpaque(false);

    JPanel cardsGrid = new JPanel(new GridLayout(4, 2, 18, 14));
    cardsGrid.setOpaque(false);
    cardsGrid.setPreferredSize(new Dimension(720, 426));

    addDashboardCard(cardsGrid,
            new DashboardCard("Employee Management", "Manage employee records\nand job applications", IconKind.USERS,
                    () -> showPage("Employee Management")));
    addDashboardCard(cardsGrid,
            new DashboardCard("Product Management", "Add, update and delete\nproducts", IconKind.BOX,
                    () -> showPage("Product Management")));
    addDashboardCard(cardsGrid,
            new DashboardCard("Order Management", "Handle customer orders\nand processing", IconKind.CART,
                    () -> showPage("Order Management")));
    addDashboardCard(cardsGrid,
            new DashboardCard("Payment Management", "Manage payment transactions\nand records", IconKind.CARD,
                    () -> showPage("Payment Management")));
    addDashboardCard(cardsGrid,
            new DashboardCard("Customer Management", "Manage customer records\nand information", IconKind.USER,
                    () -> showPage("Customer Management")));
    addDashboardCard(cardsGrid,
            new DashboardCard("Job Applications", "Review applicants\nand hire employees", IconKind.BRIEFCASE,
                    () -> showPage("Job Applications")));
    addDashboardCard(cardsGrid,
            new DashboardCard("Analytics Dashboard", "Track profit, loss\nand store performance", IconKind.ANALYTICS,
                    () -> showPage("Analytics Dashboard")));
    addDashboardCard(cardsGrid,
            new DashboardCard("Report", "Generate and view\nstore reports", IconKind.REPORT,
                    () -> showPage("Report")));

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.insets = new Insets(0, 0, 16, 0);
    gbc.anchor = GridBagConstraints.NORTH;
    leftStack.add(cardsGrid, gbc);

    DashboardCard logoutCard = new DashboardCard("Logout", "Log out of the system", IconKind.LOGOUT, this::backToLogin);
    logoutCard.setPreferredSize(new Dimension(390, 96));
    JPanel logoutWrap = new JPanel(new GridBagLayout());
    logoutWrap.setOpaque(false);
    logoutWrap.setBorder(new EmptyBorder(0, 0, 0, 0));
    logoutWrap.add(logoutCard);

    gbc.gridy = 1;
    gbc.insets = new Insets(0, 0, 0, 0);
    leftStack.add(logoutWrap, gbc);

    GridBagConstraints main = new GridBagConstraints();
    main.gridx = 0;
    main.gridy = 0;
    main.weightx = 1;
    main.weighty = 1;
    main.anchor = GridBagConstraints.NORTH;
    main.insets = new Insets(0, 0, 0, 12);
    center.add(leftStack, main);

    AdminOverviewPanel overview = new AdminOverviewPanel();
    overview.setPreferredSize(new Dimension(280, 538));
    main.gridx = 1;
    main.weightx = 0;
    main.insets = new Insets(0, 0, 0, 0);
    center.add(overview, main);

    JPanel contentWrapper = new JPanel(new BorderLayout());
contentWrapper.setOpaque(false);

contentWrapper.add(topWrapper, BorderLayout.NORTH);
contentWrapper.add(center, BorderLayout.CENTER);

page.add(contentWrapper, BorderLayout.CENTER);
return page;
}

private void addDashboardCard(JPanel panel, DashboardCard card) {
    card.setPreferredSize(new Dimension(360, 96));
    panel.add(card);
}

private JPanel createEmployeePage() {
    employeePage = new EmployeeManagementPanel(() -> showPage("Dashboard"));
    return employeePage;
}

private JPanel createProductPage() {
    return new ProductManagementPanel(() -> showPage("Dashboard"));
}

private JPanel createOrderPage() {
    return new OrderManagementPanel(() -> showPage("Dashboard"));
}

private JPanel createPaymentPage() {
    return new PaymentManagementPanel(() -> showPage("Dashboard"));
}

private JPanel createCustomerPage() {
    return new CustomerManagementPanel(() -> showPage("Dashboard"));
}

private JPanel createJobApplicationsPage() {
    jobApplicationsPage = new JobApplicationsPanel(() -> showPage("Dashboard"),
            () -> {
                if (employeePage != null) {
                    employeePage.refreshData();
                }
            });
    return jobApplicationsPage;
}

private JPanel createAnalyticsPage() {
    analyticsPage = new AnalyticsDashboardPanel(() -> showPage("Dashboard"));
    return analyticsPage;
}

private JPanel createReportPage() {
    return new ReportManagementPanel(() -> showPage("Dashboard"));
}

private JPanel createPlaceholderPage(String title, String subtitle) {
    JPanel page = createPageShell(title, subtitle);

    JPanel grid = new JPanel(new GridLayout(2, 2, 18, 18));
    grid.setOpaque(false);
    grid.setBorder(new EmptyBorder(26, 0, 0, 0));
    grid.add(new AdminMiniCard("Overview", "Quick summary and status", IconKind.REPORT));
    grid.add(new AdminMiniCard("Records", "View and manage records", IconKind.BOX));
    grid.add(new AdminMiniCard("Analytics", "Performance and insights", IconKind.CARD));
    grid.add(new AdminMiniCard("Actions", "Create, update, or review", IconKind.LOGOUT));
    page.add(grid, BorderLayout.CENTER);
    return page;
}

private JPanel createPageShell(String title, String subtitle) {
    JPanel page = new JPanel(new BorderLayout());
    page.setOpaque(false);
    page.setBorder(new EmptyBorder(54, 60, 54, 64));

    JPanel header = new JPanel(new BorderLayout(0, 8));
    header.setOpaque(false);

    JLabel section = new JLabel(title);
    section.setForeground(TEXT);
    section.setFont(new Font("Segoe UI", Font.BOLD, 34));

    JLabel sub = new JLabel(subtitle);
    sub.setForeground(MUTED);
    sub.setFont(new Font("Segoe UI", Font.PLAIN, 15));

    JButton dashboardButton = new NeonButton("Back to Dashboard");
    dashboardButton.addActionListener(e -> showPage("Dashboard"));

    JPanel text = new JPanel(new BorderLayout(0, 6));
    text.setOpaque(false);
    text.add(section, BorderLayout.NORTH);
    text.add(sub, BorderLayout.SOUTH);

    header.add(text, BorderLayout.WEST);
    header.add(dashboardButton, BorderLayout.EAST);
    page.add(header, BorderLayout.NORTH);
    return page;
}

private void backToLogin() {
    if (LogoutConfirmDialog.confirm(this)) {
        SessionExitScreen.showLogout(this);
    }
}

private static Graphics2D quality(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    return g2;
}

private class HeaderPanel extends JPanel {

    HeaderPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(900, 132));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = quality(g);
        int centerX = getWidth() / 2;

        Font titleFont = new Font("Segoe UI", Font.BOLD, 46);
        g2.setFont(titleFont);
        FontMetrics titleMetrics = g2.getFontMetrics();
        int titleGap = 18;
        int adrenaWidth = titleMetrics.stringWidth("ADRENA");
        int sportWidth = titleMetrics.stringWidth("SPORT");
        int titleWidth = adrenaWidth + titleGap + sportWidth;
        int titleX = centerX - titleWidth / 2;

        int glowWidth = Math.min(getWidth() - 80, Math.max(420, titleWidth + 90));
        int glowX = centerX - glowWidth / 2;

        GradientPaint gp = new GradientPaint(
                glowX, 0,
                new Color(255, 0, 70),
                glowX + glowWidth, 0,
                new Color(255, 70, 70)
        );
        g2.setPaint(gp);
        g2.fillRoundRect(glowX, 18, glowWidth, 4, 10, 10);

        drawGlowText(g2, "ADRENA", titleX, 78, Color.WHITE);
        drawGlowText(g2, "SPORT", titleX + adrenaWidth + titleGap, 78, new Color(255, 40, 40));

        String subtitle = "ADMIN CONTROL PANEL";
        Font subtitleFont = new Font("Segoe UI", Font.BOLD, 16);
        g2.setFont(subtitleFont);
        FontMetrics subtitleMetrics = g2.getFontMetrics();
        int subtitleX = centerX - subtitleMetrics.stringWidth(subtitle) / 2;
        g2.setColor(new Color(255, 70, 70));
        g2.drawString(subtitle, subtitleX, 108);

        int bottomLineWidth = 280;
        g2.fillRoundRect(centerX - bottomLineWidth / 2, 121, bottomLineWidth, 3, 10, 10);

        g2.dispose();
    }
}

private class AdminOverviewPanel extends JPanel {

    AdminOverviewPanel() {
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = quality(g);
        int w = getWidth();
        int h = getHeight();

        g2.setColor(new Color(5, 6, 8, 170));
        g2.fillRoundRect(0, 0, w - 1, h - 1, 22, 22);
        g2.setPaint(new LinearGradientPaint(0, 0, w, h,
                new float[]{0f, 1f},
                new Color[]{new Color(255, 255, 255, 12), new Color(232, 32, 32, 24)}));
        g2.fillRoundRect(0, 0, w - 1, h - 1, 22, 22);
        g2.setColor(SOFT_LINE);
        g2.drawRoundRect(0, 0, w - 1, h - 1, 22, 22);

        g2.setFont(new Font("Segoe UI", Font.BOLD, 17));
        g2.setColor(Color.WHITE);
        g2.drawString("Notifications", 22, 34);

        int y = 58;
        drawAlert(g2, 22, y, "Pending Jobs", dashboardStats.pendingApplications, IconKind.BRIEFCASE,
                new Color(255, 176, 38));
        y += 78;
        drawAlert(g2, 22, y, "Low Stock", dashboardStats.lowStockCount, IconKind.BOX, RED);
        y += 78;
        drawAlert(g2, 22, y, "Pending Orders", pendingOrdersCount(), IconKind.CART, new Color(255, 176, 38));
        y += 96;

        g2.setFont(new Font("Segoe UI", Font.BOLD, 17));
        g2.setColor(Color.WHITE);
        g2.drawString("Recent Activity", 22, y);
        y += 28;

        if (dashboardStats.recentActivity == null || dashboardStats.recentActivity.isEmpty()) {
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.setColor(MUTED);
            g2.drawString("No activity yet.", 22, y + 20);
        } else {
            int limit = Math.min(4, dashboardStats.recentActivity.size());
            for (int i = 0; i < limit; i++) {
                drawActivity(g2, 22, y + i * 54, dashboardStats.recentActivity.get(i));
            }
        }

        g2.dispose();
        super.paintComponent(g);
    }

    private void drawAlert(Graphics2D g2, int x, int y, String title, int value, IconKind icon, Color accent) {
        int bw = getWidth() - 44;
        g2.setColor(new Color(14, 15, 19, 220));
        g2.fillRoundRect(x, y, bw, 58, 16, 16);
        g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 120));
        g2.drawRoundRect(x, y, bw, 58, 16, 16);
        drawIcon(g2, icon, x + 34, y + 31, accent, 0.72);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
        g2.setColor(Color.WHITE);
        g2.drawString(title, x + 66, y + 25);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 24));
        g2.setColor(accent);
        g2.drawString(String.valueOf(value), x + bw - 58, y + 37);
    }

    private void drawActivity(Graphics2D g2, int x, int y, AnalyticsDAO.Activity activity) {
        g2.setColor(new Color(255, 255, 255, 12));
        g2.fillRoundRect(x, y, getWidth() - 44, 44, 12, 12);
        g2.setColor(RED);
        g2.fillOval(x + 12, y + 15, 10, 10);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g2.setColor(Color.WHITE);
        g2.drawString(shortText(activity.title, 28), x + 34, y + 17);
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        g2.setColor(MUTED);
        g2.drawString(shortText(activity.subtitle + " | " + activity.timeLabel(), 35), x + 34, y + 34);
    }
}
private void drawGlowText(
Graphics2D g2,
String text,
int x,
int y,
Color color
) {

g2.setColor(new Color(
        color.getRed(),
        color.getGreen(),
        color.getBlue(),
        70
));

g2.drawString(text, x + 2, y + 2);

g2.setColor(color);

g2.drawString(text, x, y);
}

private int pendingOrdersCount() {
    if (dashboardStats.orderStatuses == null) {
        return 0;
    }
    int total = 0;
    for (AnalyticsDAO.NameValue row : dashboardStats.orderStatuses) {
        String name = row.name == null ? "" : row.name.toLowerCase();
        if (name.contains("pending") || name.contains("preparation") || name.contains("binding")) {
            total += (int) Math.round(row.value);
        }
    }
    return total;
}

private static String shortText(String text, int max) {
    if (text == null) {
        return "";
    }
    return text.length() <= max ? text : text.substring(0, Math.max(0, max - 3)) + "...";
}

private class Sidebar extends JPanel {
    Sidebar() {
        setOpaque(false);
        setPreferredSize(new Dimension(280, 850));
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(70, 18, 18, 18));

        JPanel nav = new JPanel(new GridLayout(10, 1, 0, 7));
        nav.setOpaque(false);

        addNav(nav, "Dashboard", IconKind.HOME);
        addNav(nav, "Employee Management", IconKind.USERS);
        addNav(nav, "Product Management", IconKind.BOX);
        addNav(nav, "Order Management", IconKind.CART);
        addNav(nav, "Payment Management", IconKind.CARD);
        addNav(nav, "Customer Management", IconKind.USER);
        addNav(nav, "Job Applications", IconKind.BRIEFCASE);
        addNav(nav, "Analytics Dashboard", IconKind.ANALYTICS);
        addNav(nav, "Report", IconKind.REPORT);

        SidebarButton logout = new SidebarButton("Logout", IconKind.LOGOUT);
        logout.addActionListener(e -> backToLogin());
        nav.add(logout);

        JPanel bottom = new JPanel(new BorderLayout(0, 10));
bottom.setOpaque(false);
bottom.add(new SidebarLogo(), BorderLayout.CENTER);

add(nav, BorderLayout.NORTH);
add(bottom, BorderLayout.SOUTH);
    }

    private void addNav(JPanel nav, String text, IconKind icon) {
        SidebarButton button = new SidebarButton(text, icon);
        button.addActionListener(e -> showPage(text));
        sidebarButtons.add(button);
        nav.add(button);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = quality(g);
        int w = getWidth();
        int h = getHeight();

        g2.setPaint(new LinearGradientPaint(0, 0, w, h,
                new float[]{0f, 0.72f, 1f},
                new Color[]{new Color(7, 8, 11, 245), new Color(9, 10, 13, 238), new Color(15, 4, 7, 245)}));
        g2.fillRect(0, 0, w, h);

        Path2D edge = new Path2D.Double();
        edge.moveTo(w - 62, 0);
        edge.lineTo(w - 1, 64);
        edge.lineTo(w - 1, h - 76);
        edge.lineTo(w - 74, h);
        g2.setColor(new Color(232, 32, 32, 170));
        g2.setStroke(new BasicStroke(2f));
        g2.draw(edge);

        g2.setColor(new Color(232, 32, 32, 42));
        for (int y = h - 225; y < h - 40; y += 9) {
            for (int x = 38; x < w - 52; x += 12) {
                g2.fillRect(x, y, 1, 1);
            }
        }
        g2.dispose();
        super.paintComponent(g);
    }
}

private static class DashboardRoot extends JPanel {
    private final Image bg = loadDashboardImage();

    DashboardRoot() {
        setBackground(DARK);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = quality(g);
        int w = getWidth();
        int h = getHeight();

        if (bg != null) {
            drawCover(g2, bg, 0, 0, w, h);
        } else {
            g2.setColor(DARK);
            g2.fillRect(0, 0, w, h);
        }

        g2.setPaint(new LinearGradientPaint(0, 0, w, h,
                new float[]{0f, 0.38f, 0.72f, 1f},
                new Color[]{
                    new Color(0, 0, 0, 232),
                    new Color(0, 0, 0, 132),
                    new Color(0, 0, 0, 126),
                    new Color(0, 0, 0, 226)
                }));
        g2.fillRect(0, 0, w, h);

        g2.setPaint(new GradientPaint(w, 0, new Color(232, 32, 32, 45),
                w / 2, h / 2, new Color(232, 32, 32, 0)));
        g2.fillRect(0, 0, w, h);

        g2.setColor(new Color(232, 32, 32, 20));
        for (int x = 280; x < w; x += 92) {
            g2.drawLine(x, 0, x + 120, h);
        }

        g2.dispose();
    }
}

private static class SidebarButton extends JButton {
    private final IconKind icon;
    private boolean selected;

    SidebarButton(String text, IconKind icon) {
        super(text);
        this.icon = icon;
        setPreferredSize(new Dimension(244, 52));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setForeground(TEXT);
        setFont(new Font("Segoe UI", Font.BOLD, 14));
        setHorizontalAlignment(SwingConstants.LEFT);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(0, 58, 0, 10));
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = quality(g);
        boolean hover = getModel().isRollover();
        int w = getWidth();
        int h = getHeight();

        if (selected || hover) {
            g2.setPaint(new LinearGradientPaint(0, 0, w, 0,
                    new float[]{0f, 1f},
                    selected
                            ? new Color[]{new Color(204, 20, 34, 215), new Color(82, 14, 18, 170)}
                            : new Color[]{new Color(35, 36, 42, 220), new Color(20, 21, 26, 190)}));
        } else {
            g2.setPaint(new LinearGradientPaint(0, 0, w, h,
                    new float[]{0f, 1f},
                    new Color[]{new Color(24, 25, 30, 205), new Color(12, 13, 16, 190)}));
        }
        g2.fillRoundRect(0, 0, w - 1, h - 1, 8, 8);
        g2.setColor(selected ? RED_HOT() : new Color(255, 255, 255, 20));
        g2.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);
        drawIcon(g2, icon, 30, h / 2, selected ? Color.WHITE : new Color(224, 226, 230), 0.78);
        g2.dispose();
        super.paintComponent(g);
    }
}

private static class DashboardCard extends JPanel {
    private final String title;
    private final String body;
    private final IconKind icon;
    private final Runnable action;
    private boolean hover;

    DashboardCard(String title, String body, IconKind icon, Runnable action) {
        this.title = title;
        this.body = body;
        this.icon = icon;
        this.action = action;
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (action != null) {
                    action.run();
                }
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = quality(g);
        int w = getWidth();
        int h = getHeight();

        g2.setColor(new Color(232, 32, 32, hover ? 58 : 28));
        g2.fillRoundRect(7, 9, w - 14, h - 12, 12, 12);

        g2.setColor(hover ? new Color(26, 26, 27, 235) : CARD);
        g2.fillRoundRect(0, 0, w - 1, h - 1, 10, 10);
        g2.setColor(hover ? RED_HOT() : new Color(232, 32, 32, 150));
        g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);

        drawIcon(g2, icon, 58, h / 2, RED, 1.25);

        g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
        g2.setColor(Color.WHITE);
        g2.drawString(title, 112, 36);

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        g2.setColor(new Color(190, 190, 195));
        int y = 59;
        for (String line : body.split("\\n")) {
            g2.drawString(line, 112, y);
            y += 18;
        }

        g2.setColor(RED);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(112, h - 18, 144, h - 18);
        g2.dispose();
    }
}

private static class AdminMiniCard extends JPanel {
    private final String title;
    private final String text;
    private final IconKind icon;

    AdminMiniCard(String title, String text, IconKind icon) {
        this.title = title;
        this.text = text;
        this.icon = icon;
        setOpaque(false);
        setPreferredSize(new Dimension(260, 150));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = quality(g);
        int w = getWidth();
        int h = getHeight();

        g2.setColor(CARD);
        g2.fillRoundRect(0, 0, w - 1, h - 1, 16, 16);
        g2.setColor(SOFT_LINE);
        g2.drawRoundRect(0, 0, w - 1, h - 1, 16, 16);

        drawIcon(g2, icon, 48, 54, RED, 1.1);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 17));
        g2.setColor(Color.WHITE);
        g2.drawString(title, 92, 48);
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        g2.setColor(MUTED);
        g2.drawString(text, 92, 76);
        g2.setColor(RED);
        g2.drawLine(92, 103, 122, 103);
        g2.dispose();
    }
}

private static class GlassPanel extends JPanel {
    GlassPanel() {
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = quality(g);
        g2.setColor(new Color(18, 18, 18, 232));
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
        g2.setColor(SOFT_LINE);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
        g2.dispose();
        super.paintComponent(g);
    }
}

private static class SidebarLogo extends JPanel {
    SidebarLogo() {
        setOpaque(false);
        setPreferredSize(new Dimension(220, 88));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = quality(g);
        
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        g2.setColor(new Color(150, 150, 155));
        g2.drawString("GEAR UP. PERFORM MORE.", 24, 84);
        g2.dispose();
    }
}

private static class NeonButton extends JButton {
    NeonButton(String text) {
        super(text);
        setPreferredSize(new Dimension(170, 44));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setForeground(Color.WHITE);
        setFont(new Font("Segoe UI", Font.BOLD, 13));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = quality(g);
        GradientPaint gp = new GradientPaint(
                0, 0, new Color(255, 40, 40),
                getWidth(), 0, new Color(180, 0, 0)
        );
        g2.setPaint(gp);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 35, 35);
        g2.dispose();
        super.paintComponent(g);
    }
}

private enum IconKind {
    HOME, USERS, USER, BOX, CART, CARD, BRIEFCASE, ANALYTICS, REPORT, LOGOUT
}

private static void drawLogo(Graphics2D g2, int x, int y, double scale) {
    Graphics2D copy = (Graphics2D) g2.create();
    copy.translate(x, y);
    copy.scale(scale, scale);
    if (RUNNER_ICON != null) {
        copy.drawImage(RUNNER_ICON, -6, -6, 98, 116, null);
    } else {
        copy.setColor(RED);
        copy.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        copy.drawLine(8, 80, 38, 24);
        copy.drawLine(38, 24, 70, 48);
        copy.drawLine(36, 68, 16, 102);
        copy.drawLine(56, 68, 92, 78);
        copy.fillOval(58, 2, 18, 18);
    }

    copy.setFont(new Font("Segoe UI", Font.BOLD | Font.ITALIC, 48));
    copy.setColor(Color.WHITE);
    copy.drawString("ADRENA", 114, 48);
    copy.setColor(RED);
    copy.drawString("SPORT", 114, 98);
    copy.dispose();
}

private static void drawIcon(Graphics2D g2, IconKind kind, int cx, int cy, Color color, double scale) {
    Graphics2D copy = (Graphics2D) g2.create();
    copy.translate(cx, cy);
    copy.scale(scale, scale);
    copy.setColor(color);
    copy.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

    switch (kind) {
        case HOME -> {
            Path2D p = new Path2D.Double();
            p.moveTo(-14, -2);
            p.lineTo(0, -15);
            p.lineTo(14, -2);
            p.lineTo(14, 14);
            p.lineTo(4, 14);
            p.lineTo(4, 4);
            p.lineTo(-4, 4);
            p.lineTo(-4, 14);
            p.lineTo(-14, 14);
            p.closePath();
            copy.draw(p);
        }
        case USERS -> {
            copy.drawOval(-18, -11, 17, 17);
            copy.drawArc(-26, 6, 32, 22, 25, 130);
            copy.drawOval(6, -11, 17, 17);
            copy.drawArc(-2, 6, 32, 22, 25, 130);
        }
        case USER -> {
            copy.drawOval(-10, -18, 20, 20);
            copy.drawArc(-22, 4, 44, 30, 25, 130);
        }
        case BOX -> {
            Path2D p = new Path2D.Double();
            p.moveTo(0, -20);
            p.lineTo(18, -10);
            p.lineTo(18, 12);
            p.lineTo(0, 22);
            p.lineTo(-18, 12);
            p.lineTo(-18, -10);
            p.closePath();
            copy.draw(p);
            copy.drawLine(-18, -10, 0, 0);
            copy.drawLine(18, -10, 0, 0);
            copy.drawLine(0, 0, 0, 22);
        }
        case CART -> {
            copy.drawLine(-22, -16, -15, -16);
            copy.drawLine(-15, -16, -8, 10);
            copy.drawLine(-8, 10, 17, 10);
            copy.drawLine(-11, -6, 22, -6);
            copy.drawLine(22, -6, 15, 10);
            copy.fillOval(-7, 17, 5, 5);
            copy.fillOval(12, 17, 5, 5);
        }
        case CARD -> {
            copy.drawRoundRect(-22, -14, 44, 28, 3, 3);
            copy.drawLine(-22, -4, 22, -4);
            copy.drawLine(-14, 7, -5, 7);
            copy.drawLine(6, 7, 14, 7);
        }
        case BRIEFCASE -> {
            copy.drawRoundRect(-21, -10, 42, 26, 4, 4);
            copy.drawLine(-7, -10, -7, -18);
            copy.drawLine(7, -10, 7, -18);
            copy.drawLine(-7, -18, 7, -18);
            copy.drawLine(-21, 0, 21, 0);
            copy.drawLine(0, 0, 0, 5);
        }
        case REPORT -> {
            copy.drawRoundRect(-16, -20, 32, 40, 4, 4);
            copy.drawLine(-7, 9, -7, 15);
            copy.drawLine(0, 3, 0, 15);
            copy.drawLine(7, -5, 7, 15);
            copy.drawLine(-7, -11, 7, -11);
        }
        case ANALYTICS -> {
            copy.drawLine(-18, 16, -18, -14);
            copy.drawLine(-18, 16, 20, 16);
            copy.drawLine(-10, 7, -10, 16);
            copy.drawLine(0, 0, 0, 16);
            copy.drawLine(10, -11, 10, 16);
            copy.drawLine(-12, -1, -2, -8);
            copy.drawLine(-2, -8, 8, -18);
            copy.drawLine(8, -18, 18, -8);
        }
        case LOGOUT -> {
            copy.drawRoundRect(-20, -18, 24, 36, 4, 4);
            copy.drawLine(-1, 0, 24, 0);
            copy.drawLine(15, -10, 25, 0);
            copy.drawLine(15, 10, 25, 0);
        }
    }

    copy.dispose();
}

private static void drawCentered(Graphics2D g2, String text, int cx, int y) {
    FontMetrics fm = g2.getFontMetrics();
    g2.drawString(text, cx - fm.stringWidth(text) / 2, y);
}

private static String safeName(User user) {
    String first = user == null ? null : user.getFirstName();
    return first == null || first.isBlank() ? "Admin" : first;
}

private static Color RED_HOT() {
    return new Color(255, 54, 72);
}

private static Image loadDashboardImage() {
    Image image = loadImage("dashboard_bg.jpg");
    if (image == null) {
        image = loadImage("dashboard_bg.png");
    }
    if (image == null) {
        image = loadImage("signup-store.png");
    }
    return image;
}

private static Image loadImage(String name) {
    URL resource = AdminDashboard.class.getResource("/adrenasport/assets/" + name);
    if (resource != null) {
        return new ImageIcon(resource).getImage();
    }

    File file = new File("admin-top-banner.png" + name);
    return file.exists() ? new ImageIcon(file.getAbsolutePath()).getImage() : null;
}

private static void drawCover(Graphics2D g2, Image image, int x, int y, int w, int h) {
    int iw = image.getWidth(null);
    int ih = image.getHeight(null);
    if (iw <= 0 || ih <= 0) {
        return;
    }

    double scale = Math.max((double) w / iw, (double) h / ih);
    int sw = (int) Math.round(iw * scale);
    int sh = (int) Math.round(ih * scale);
    int sx = x + (w - sw) / 2;
    int sy = y + (h - sh) / 2;
    g2.drawImage(image, sx, sy, sw, sh, null);
}
}


