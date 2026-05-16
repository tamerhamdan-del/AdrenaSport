package adrenasport.view;

import adrenasport.database.DBConnection;
import adrenasport.dao.PaymentDAO;
import adrenasport.model.User;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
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
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

public class CustomerDashboard extends JFrame {

    private static final Color RED = new Color(232, 32, 32);
    private static final Color HOT_RED = new Color(255, 54, 72);
    private static final Color DARK = new Color(7, 8, 11);
    private static final Color CARD = new Color(17, 18, 22, 232);
    private static final Color TEXT = new Color(242, 244, 248);
    private static final Color MUTED = new Color(168, 172, 184);
    private static final DecimalFormat MONEY = new DecimalFormat("$#,##0.00");
    private static final Image RUNNER_ICON = loadImage("runner-icon.png");
    private static final Image HERO_IMAGE = loadImage("customer-hero.png");

    private final User user;
    private final LocalDateTime loginTime = LocalDateTime.now();
    private final LocalDate openingDate;
    private final CardLayout pageLayout = new CardLayout();
    private final List<NavButton> navButtons = new ArrayList<>();
    private CustomerStats stats = new CustomerStats();
    private JPanel mainPanel;
    private JPanel pages;
    private CustomerProductsFrame productsPage;
    private CustomerCartPanel cartPage;
    private CustomerOrdersPanel ordersPage;
    private CustomerPaymentsPanel paymentsPage;
    private Timer refreshTimer;

    public CustomerDashboard(User user) {
        this.user = user;
        this.openingDate = new PaymentDAO().getOpeningDate();

        setTitle("AdrenaSport - Customer Dashboard");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                SessionExitScreen.showExit(CustomerDashboard.this);
            }
        });
        setSize(1450, 850);
        setMinimumSize(new Dimension(1180, 720));
        setLocationRelativeTo(null);
        setResizable(true);

        setContentPane(new CustomerRoot());
        buildUI();
        refreshStats();

        refreshTimer = new Timer(9000, e -> refreshStats());
        refreshTimer.start();
    }

    @Override
    public void dispose() {
        if (refreshTimer != null) {
            refreshTimer.stop();
        }
        super.dispose();
    }

    private void buildUI() {
        CustomerRoot root = (CustomerRoot) getContentPane();
        root.setLayout(new BorderLayout());
        root.add(new Sidebar(), BorderLayout.WEST);

        pages = new JPanel(pageLayout);
        pages.setOpaque(false);
        mainPanel = createDashboardPage();
        productsPage = new CustomerProductsFrame(user, () -> showPage("Dashboard"), this::refreshStats);
        cartPage = new CustomerCartPanel(user, () -> showPage("Dashboard"), this::refreshStats);
        ordersPage = new CustomerOrdersPanel(user, () -> showPage("Dashboard"), this::refreshStats);
        paymentsPage = new CustomerPaymentsPanel(user, () -> showPage("Dashboard"));
        pages.add(mainPanel, "Dashboard");
        pages.add(productsPage, "View Products");
        pages.add(cartPage, "My Cart");
        pages.add(ordersPage, "My Orders");
        pages.add(paymentsPage, "Payments");

        root.add(pages, BorderLayout.CENTER);
        showPage("Dashboard");
    }

    private JPanel createDashboardPage() {
        mainPanel = new JPanel(new BorderLayout(0, 12));
        mainPanel.setOpaque(false);
        mainPanel.setBorder(new EmptyBorder(18, 20, 20, 24));
        mainPanel.add(new HeaderBar(), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setOpaque(false);
        content.add(new HeroPanel(), BorderLayout.NORTH);

        JPanel middle = new JPanel(new BorderLayout(0, 10));
        middle.setOpaque(false);
        middle.add(new OpeningDiscountBanner(), BorderLayout.NORTH);
        middle.add(createActionCards(), BorderLayout.CENTER);
        content.add(middle, BorderLayout.CENTER);
        content.add(createStatsRow(), BorderLayout.SOUTH);
        mainPanel.add(content, BorderLayout.CENTER);

        return mainPanel;
    }

    private JPanel createActionCards() {
        JPanel row = new JPanel(new GridLayout(1, 5, 12, 0));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(900, 250));
        row.add(new ActionCard("VIEW PRODUCTS", "Browse latest gear\nand product details.", "EXPLORE NOW", IconKind.SHOE,
                this::openProducts));
        row.add(new ActionCard("MY CART", "Update quantities\nor checkout items.", "VIEW CART", IconKind.CART,
                this::openCart));
        row.add(new ActionCard("MY ORDERS", "Track order status\nand order history.", "VIEW ORDERS", IconKind.BOX,
                this::openOrders));
        row.add(new ActionCard("PAYMENTS", "Review payment history\nand transaction details.", "VIEW PAYMENTS", IconKind.CARD,
                this::openPayments));
        row.add(new ActionCard("LOGOUT", "Securely exit\nyour account.", "LOGOUT", IconKind.LOGOUT, this::backToLogin));
        return row;
    }

    private JPanel createStatsRow() {
        JPanel row = new JPanel(new GridLayout(1, 4, 0, 0));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(900, 106));
        row.add(new StatBox("Total Orders", () -> String.valueOf(stats.totalOrders), "All time", IconKind.BAG));
        row.add(new StatBox("Total Spent", () -> MONEY.format(stats.totalSpent), "All time", IconKind.MONEY));
        row.add(new StatBox("Wishlist Items", () -> String.valueOf(stats.wishlistItems), "Saved for later", IconKind.TAG));
        row.add(new StatBox("Cart Items", () -> String.valueOf(stats.cartItems), "Ready to checkout", IconKind.CART));
        return row;
    }

    private void refreshStats() {
        stats = loadStats();
        if (mainPanel != null) {
            mainPanel.repaint();
        }
        repaint();
    }

    private CustomerStats loadStats() {
        CustomerStats loaded = new CustomerStats();
        loaded.cartItems = 0;
        loaded.wishlistItems = 0;

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                return loaded;
            }

            if (tableExists(con, "orders")) {
                String sql = """
                    SELECT COUNT(*) AS orders_count,
                           COALESCE(SUM(CASE
                               WHEN LOWER(COALESCE(status, '')) NOT IN ('cancelled', 'canceled')
                               THEN COALESCE(NULLIF(final_amount, 0), total_amount, 0)
                               ELSE 0
                           END), 0) AS spent
                    FROM Orders
                    WHERE user_id = ?
                    """;
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, user.getUserId());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            loaded.totalOrders = rs.getInt("orders_count");
                            loaded.totalSpent = rs.getDouble("spent");
                        }
                    }
                }
            }

            if (tableExists(con, "payments") && tableExists(con, "orders")) {
                String sql = """
                    SELECT COUNT(*) AS total
                    FROM Payments p
                    JOIN Orders o ON o.order_id = p.order_id
                    WHERE o.user_id = ?
                      AND LOWER(COALESCE(p.payment_status, '')) IN ('approved', 'completed', 'paid')
                    """;
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, user.getUserId());
                    try (ResultSet rs = ps.executeQuery()) {
                        loaded.paymentCount = rs.next() ? rs.getInt("total") : 0;
                    }
                }
            }

            if (tableExists(con, "carts") && tableExists(con, "cart_items")) {
                String sql = """
                    SELECT COALESCE(SUM(ci.quantity), COUNT(ci.cart_item_id), 0) AS total
                    FROM Carts c
                    LEFT JOIN Cart_Items ci ON ci.cart_id = c.cart_id
                    WHERE c.user_id = ?
                    """;
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, user.getUserId());
                    try (ResultSet rs = ps.executeQuery()) {
                        loaded.cartItems = rs.next() ? rs.getInt("total") : 0;
                    }
                } catch (SQLException e) {
                    loaded.cartItems = 0;
                }
            }

            if (tableExists(con, "wishlists")) {
                String sql = "SELECT COUNT(*) FROM Wishlists WHERE user_id = ?";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, user.getUserId());
                    try (ResultSet rs = ps.executeQuery()) {
                        loaded.wishlistItems = rs.next() ? rs.getInt(1) : 0;
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Customer stats error: " + e.getMessage());
        }

        return loaded;
    }

    private boolean tableExists(Connection con, String tableName) throws SQLException {
        String sql = """
            SELECT 1
            FROM information_schema.tables
            WHERE table_schema = 'public' AND table_name = ?
            """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tableName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private String loyaltyName() {
        if (stats.totalSpent >= 1000 || stats.totalOrders >= 10) {
            return "Gold Member";
        }
        if (stats.totalSpent >= 400 || stats.totalOrders >= 5) {
            return "Silver Member";
        }
        return "Starter Member";
    }

    private void showFeature(String title, String message) {
        JOptionPane.showMessageDialog(this, message, "AdrenaSport - " + title, JOptionPane.INFORMATION_MESSAGE);
    }

    private void backToLogin() {
        if (LogoutConfirmDialog.confirm(this)) {
            SessionExitScreen.showLogout(this);
        }
    }

    private void openProducts() {
        showPage("View Products");
    }

    private void openCart() {
        showPage("My Cart");
    }

    private void openOrders() {
        showPage("My Orders");
    }

    private void openPayments() {
        showPage("Payments");
    }

    private void showPage(String page) {
        if ("View Products".equals(page) && productsPage != null) {
            productsPage.refreshData();
        }
        if ("My Cart".equals(page) && cartPage != null) {
            cartPage.refreshData();
        }
        if ("My Orders".equals(page) && ordersPage != null) {
            ordersPage.refreshData();
        }
        if ("Payments".equals(page) && paymentsPage != null) {
            paymentsPage.refreshData();
        }
        if ("Dashboard".equals(page)) {
            refreshStats();
        }
        pageLayout.show(pages, page);
        setSelected(page);
    }

    private void setSelected(String text) {
        for (NavButton button : navButtons) {
            button.setSelected(button.getText().equals(text));
        }
    }

    private String fullName() {
        String first = user == null ? "" : user.getFirstName();
        String last = user == null ? "" : user.getLastName();
        String value = (first == null ? "" : first.trim()) + " " + (last == null ? "" : last.trim());
        value = value.trim();
        return value.isEmpty() ? "Customer" : value;
    }

    private String firstName() {
        String first = user == null ? "" : user.getFirstName();
        first = first == null ? "" : first.trim();
        return first.isEmpty() ? "Customer" : first;
    }

    private double loyaltyProgress() {
        if (stats.totalSpent >= 1000 || stats.totalOrders >= 10) {
            return 1.0;
        }
        if (stats.totalSpent >= 400 || stats.totalOrders >= 5) {
            return Math.max(0.0, Math.min(1.0, (stats.totalSpent - 400.0) / 600.0));
        }
        return Math.max(0.0, Math.min(1.0, stats.totalSpent / 400.0));
    }

    private String loyaltyNextLabel() {
        if (stats.totalSpent >= 1000 || stats.totalOrders >= 10) {
            return "Top loyalty level";
        }
        if (stats.totalSpent >= 400 || stats.totalOrders >= 5) {
            return MONEY.format(Math.max(0, 1000 - stats.totalSpent)) + " to Gold";
        }
        return MONEY.format(Math.max(0, 400 - stats.totalSpent)) + " to Silver";
    }

    private static String clipText(String text, int max) {
        if (text == null) {
            return "";
        }
        return text.length() <= max ? text : text.substring(0, Math.max(0, max - 3)) + "...";
    }

    private static Graphics2D quality(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g2;
    }

    private class Sidebar extends JPanel {
        Sidebar() {
            setOpaque(false);
            setPreferredSize(new Dimension(258, 850));
            setLayout(new BorderLayout(0, 12));
            setBorder(new EmptyBorder(24, 16, 16, 16));

            JPanel top = new JPanel(new BorderLayout(0, 12));
            top.setOpaque(false);
            top.add(new SidebarBrand(), BorderLayout.NORTH);
            top.add(new ProfilePanel(), BorderLayout.CENTER);

            JPanel nav = new JPanel(new GridLayout(6, 1, 0, 7));
            nav.setOpaque(false);
            addNav(nav, "Dashboard", IconKind.HOME, () -> showPage("Dashboard"));
            addNav(nav, "View Products", IconKind.SHOE,
                    CustomerDashboard.this::openProducts);
            addNav(nav, "My Cart", IconKind.CART,
                    CustomerDashboard.this::openCart);
            addNav(nav, "My Orders", IconKind.BOX,
                    CustomerDashboard.this::openOrders);
            addNav(nav, "Payments", IconKind.CARD,
                    CustomerDashboard.this::openPayments);
            addNav(nav, "Logout", IconKind.LOGOUT, CustomerDashboard.this::backToLogin);

            JPanel north = new JPanel(new BorderLayout(0, 14));
            north.setOpaque(false);
            north.add(top, BorderLayout.NORTH);
            north.add(nav, BorderLayout.CENTER);

            add(north, BorderLayout.NORTH);
            add(new SidebarPromo(), BorderLayout.SOUTH);
        }

        private void addNav(JPanel nav, String text, IconKind icon, Runnable action) {
            NavButton button = new NavButton(text, icon, action);
            navButtons.add(button);
            nav.add(button);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();

            g2.setColor(new Color(5, 6, 8, 246));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 12, 12);
            g2.setPaint(new LinearGradientPaint(0, 0, w, h,
                    new float[]{0f, 0.70f, 1f},
                    new Color[]{new Color(255, 255, 255, 12), new Color(255, 255, 255, 3), new Color(232, 32, 32, 22)}));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 12, 12);
            g2.setColor(new Color(255, 255, 255, 22));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);

            g2.setColor(new Color(232, 32, 32, 32));
            for (int y = h - 255; y < h - 60; y += 10) {
                for (int x = 34; x < w - 34; x += 14) {
                    g2.fillRect(x, y, 2, 2);
                }
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private class HeaderBar extends JPanel {
        HeaderBar() {
            setOpaque(false);
            setPreferredSize(new Dimension(900, 86));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();

            paintGlass(g2, 0, 0, w - 1, h - 1, 14, new Color(11, 12, 16, 226));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 30));
            String first = "CUSTOMER ";
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(Color.WHITE);
            g2.drawString(first, 22, 38);
            g2.setColor(RED);
            g2.drawString("DASHBOARD", 22 + fm.stringWidth(first), 38);

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            g2.setColor(MUTED);
            String session = "Welcome back, " + fullName()
                    + "  |  Role: Customer"
                    + "  |  Last login: " + loginTime.format(DateTimeFormatter.ofPattern("MMM dd, yyyy  hh:mm a"));
            g2.drawString(clipText(session, 96), 22, 62);

            int dateW = 170;
            int dateX = w - dateW - 18;
            paintGlass(g2, dateX, 16, dateW, 54, 10, new Color(19, 20, 25, 210));
            drawIcon(g2, IconKind.CALENDAR, dateX + 32, 43, Color.WHITE, 0.70);
            LocalDateTime now = LocalDateTime.now();
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2.setColor(RED);
            g2.drawString(now.format(DateTimeFormatter.ofPattern("MMM dd, yyyy")), dateX + 62, 36);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g2.setColor(new Color(215, 218, 224));
            g2.drawString(now.format(DateTimeFormatter.ofPattern("hh:mm a")), dateX + 62, 55);

            drawIcon(g2, IconKind.BELL, dateX - 42, 43, new Color(205, 226, 242), 0.75);
            drawBadge(g2, dateX - 24, 24, Math.max(0, stats.cartItems + stats.paymentCount));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private class OpeningDiscountBanner extends JPanel {
        OpeningDiscountBanner() {
            setOpaque(false);
            setPreferredSize(new Dimension(900, 52));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();
            LocalDate today = LocalDate.now();
            boolean active = today.equals(openingDate);
            boolean upcoming = today.isBefore(openingDate);

            paintGlass(g2, 0, 0, w - 1, h - 1, 12,
                    active ? new Color(32, 10, 14, 230) : new Color(14, 15, 19, 225));
            g2.setPaint(new LinearGradientPaint(0, 0, w, 0,
                    new float[]{0f, 0.48f, 1f},
                    new Color[]{new Color(232, 32, 32, active ? 110 : 45),
                        new Color(232, 32, 32, active ? 22 : 10),
                        new Color(255, 255, 255, 7)}));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 12, 12);

            drawIcon(g2, IconKind.TAG, 34, h / 2, active ? HOT_RED : RED, 0.62);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g2.setColor(active ? HOT_RED : Color.WHITE);
            String title = active
                    ? "10% opening discount active today"
                    : upcoming ? "Opening discount scheduled" : "Opening discount completed";
            g2.drawString(title.toUpperCase(), 66, 23);

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.setColor(new Color(218, 221, 228));
            String subtitle = active
                    ? "Your eligible orders receive the launch offer automatically."
                    : upcoming
                    ? "The 10% launch offer starts on " + openingDate + "."
                    : "Opening-day payments keep their discount history in your invoices.";
            g2.drawString(subtitle, 66, 40);

            int pillW = 144;
            int pillX = w - pillW - 18;
            g2.setColor(active ? new Color(15, 94, 43, 190) : new Color(34, 35, 40, 210));
            g2.fillRoundRect(pillX, 12, pillW, 28, 16, 16);
            g2.setColor(active ? new Color(51, 230, 108) : new Color(232, 32, 32, 145));
            g2.drawRoundRect(pillX, 12, pillW, 28, 16, 16);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2.setColor(Color.WHITE);
            drawCentered(g2, active ? "ACTIVE NOW" : openingDate.toString(), pillX + pillW / 2, 31);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private class HeroPanel extends JPanel {
        HeroPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(900, 260));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();

            Shape clip = new RoundRectangle2D.Double(0, 0, w - 1, h - 1, 16, 16);
            g2.setClip(clip);
            g2.setPaint(new LinearGradientPaint(0, 0, w, 0,
                    new float[]{0f, 0.56f, 1f},
                    new Color[]{new Color(0, 0, 0), new Color(20, 5, 6), new Color(55, 11, 14)}));
            g2.fillRect(0, 0, w, h);
            if (HERO_IMAGE != null) {
                drawHeroCover(g2, HERO_IMAGE, 0, 0, w, h);
            } else {
                g2.setColor(DARK);
                g2.fillRect(0, 0, w, h);
            }

            g2.setPaint(new LinearGradientPaint(0, 0, w, 0,
                    new float[]{0f, 0.32f, 0.62f, 1f},
                    new Color[]{new Color(0, 0, 0, 245), new Color(0, 0, 0, 205),
                        new Color(0, 0, 0, 50), new Color(0, 0, 0, 145)}));
            g2.fillRect(0, 0, w, h);

            int leftWidth = Math.min(590, w);
            g2.setPaint(new LinearGradientPaint(0, 0, leftWidth, 0,
                    new float[]{0f, 0.72f, 1f},
                    new Color[]{new Color(0, 0, 0, 252), new Color(0, 0, 0, 244), new Color(0, 0, 0, 0)}));
            g2.fillRect(0, 0, leftWidth, h);
            g2.setPaint(new LinearGradientPaint(0, 0, 0, h,
                    new float[]{0f, 0.58f, 1f},
                    new Color[]{new Color(0, 0, 0, 220), new Color(0, 0, 0, 30), new Color(232, 32, 32, 34)}));
            g2.fillRect(0, 0, leftWidth + 80, h);

            g2.setColor(new Color(232, 32, 32, 85));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 16, 16);

            paintHeroBrand(g2, 58, 42);
            String first = firstName();
            if (first.length() > 12) {
                first = first.substring(0, 12);
            }
            g2.setFont(new Font("Segoe UI", Font.BOLD, 28));
            g2.setColor(new Color(235, 238, 242));
            g2.drawString("READY, " + first.toUpperCase() + "?", 58, 136);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 24));
            g2.setColor(RED);
            g2.drawString("LIVE YOUR SPORT", 58, 171);
            g2.setColor(RED);
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(58, 192, 116, 192);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 17));
            g2.setColor(new Color(218, 220, 226));
            g2.drawString("Browse premium sports gear", 58, 224);
            g2.drawString("made for your next win.", 58, 248);
            g2.setClip(null);
            g2.dispose();
        }
    }

    private class ActionCard extends JPanel {
        private final String title;
        private final String buttonText;
        private final IconKind icon;
        private final Runnable action;
        private boolean hover;

        ActionCard(String title, String text, String buttonText, IconKind icon, Runnable action) {
            this.title = title;
            this.buttonText = buttonText;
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
            paintGlass(g2, 0, 0, w - 1, h - 1, 14, hover ? new Color(25, 25, 30, 238) : CARD);

            int cx = w / 2;
            int iconY = 66;
            g2.setColor(new Color(232, 32, 32, 26));
            g2.fillOval(cx - 48, iconY - 48, 96, 96);
            g2.setStroke(new BasicStroke(1.6f));
            g2.setColor(new Color(232, 32, 32, 150));
            g2.drawOval(cx - 43, iconY - 43, 86, 86);
            g2.setColor(new Color(232, 32, 32, 70));
            g2.drawOval(cx - 57, iconY - 57, 114, 114);
            drawIcon(g2, icon, cx, iconY, Color.WHITE, 1.25);
            if (icon == IconKind.CART && stats.cartItems > 0) {
                drawBadge(g2, cx + 31, iconY - 42, stats.cartItems);
            }

            g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
            g2.setColor(Color.WHITE);
            drawCentered(g2, title, cx, 133);

            int bx = 20;
            int by = h - 56;
            int bw = w - 40;
            g2.setColor(hover ? new Color(105, 21, 30, 188) : new Color(18, 19, 23, 210));
            g2.fillRoundRect(bx, by, bw, 38, 9, 9);
            g2.setColor(hover ? HOT_RED : new Color(232, 32, 32, 170));
            g2.drawRoundRect(bx, by, bw, 38, 9, 9);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2.setColor(Color.WHITE);
            g2.drawString(buttonText, bx + 30, by + 24);
            g2.setColor(RED);
            g2.setStroke(new BasicStroke(2f));
            g2.drawLine(bx + bw - 34, by + 19, bx + bw - 17, by + 19);
            g2.drawLine(bx + bw - 23, by + 13, bx + bw - 17, by + 19);
            g2.drawLine(bx + bw - 23, by + 25, bx + bw - 17, by + 19);
            g2.dispose();
        }
    }

    private class StatBox extends JPanel {
        private final String title;
        private final TextValue value;
        private final String caption;
        private final IconKind icon;

        StatBox(String title, TextValue value, String caption, IconKind icon) {
            this.title = title;
            this.value = value;
            this.caption = caption;
            this.icon = icon;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();
            paintGlass(g2, 0, 0, w, h - 1, 0, CARD);
            drawIcon(g2, icon, 56, h / 2, RED, 0.95);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
            g2.setColor(Color.WHITE);
            g2.drawString(value.text(), 104, 42);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            g2.setColor(MUTED);
            g2.drawString(title, 104, 66);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.setColor(RED);
            g2.drawString(caption, 104, 88);
            g2.dispose();
        }
    }

    private class NavButton extends JButton {
        private final IconKind icon;
        private final Runnable action;
        private boolean selected;

        NavButton(String text, IconKind icon, Runnable action) {
            super(text);
            this.icon = icon;
            this.action = action;
            setPreferredSize(new Dimension(226, 48));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setForeground(TEXT);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(new EmptyBorder(0, 54, 0, 12));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addActionListener(e -> {
                if (!"Logout".equals(getText())) {
                    CustomerDashboard.this.setSelected(getText());
                }
                if (action != null) {
                    action.run();
                }
            });
        }

        @Override
        public void setSelected(boolean selected) {
            this.selected = selected;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();
            boolean hover = getModel().isRollover();
            g2.setPaint(new LinearGradientPaint(0, 0, w, 0,
                    new float[]{0f, 1f},
                    selected
                            ? new Color[]{new Color(203, 20, 34, 225), new Color(83, 13, 19, 190)}
                            : hover
                            ? new Color[]{new Color(37, 38, 44, 225), new Color(18, 19, 23, 205)}
                            : new Color[]{new Color(23, 24, 29, 220), new Color(12, 13, 16, 205)}));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 8, 8);
            g2.setColor(selected ? HOT_RED : new Color(255, 255, 255, 20));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);
            drawIcon(g2, icon, 28, h / 2, selected ? Color.WHITE : new Color(214, 218, 226), 0.74);
            if ("My Cart".equals(getText()) && stats.cartItems > 0) {
                drawBadge(g2, w - 22, h / 2 - 10, stats.cartItems);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private class ProfilePanel extends JPanel {
        ProfilePanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(226, 150));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int cx = getWidth() / 2;
            g2.setColor(new Color(232, 32, 32, 40));
            g2.fillOval(cx - 40, 0, 80, 80);
            g2.setColor(new Color(13, 14, 18));
            g2.fillOval(cx - 33, 7, 66, 66);
            g2.setColor(RED);
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval(cx - 35, 5, 70, 70);
            drawInitials(g2, cx, 47);

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.setColor(new Color(230, 232, 236));
            drawCentered(g2, "Welcome Back,", cx, 96);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
            g2.setColor(RED);
            drawCentered(g2, fullName(), cx, 121);
            drawPill(g2, "ADRENASPORT MEMBER", cx, 132);
            g2.dispose();
        }
    }

    private static class SidebarBrand extends JPanel {
        SidebarBrand() {
            setOpaque(false);
            setPreferredSize(new Dimension(226, 70));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            drawBrand(g2, 18, 6, 0.50);
            g2.dispose();
        }
    }

    private static class SidebarPromo extends JPanel {
        SidebarPromo() {
            setOpaque(false);
            setPreferredSize(new Dimension(226, 150));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();
            Shape clip = new RoundRectangle2D.Double(0, 0, w - 1, h - 1, 12, 12);
            g2.setClip(clip);
            g2.setPaint(new LinearGradientPaint(0, 0, w, h,
                    new float[]{0f, 0.58f, 1f},
                    new Color[]{new Color(15, 16, 20), new Color(8, 9, 12), new Color(48, 9, 13)}));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 12, 12);
            g2.setPaint(new LinearGradientPaint(0, 0, w, 0,
                    new float[]{0f, 0.72f, 1f},
                    new Color[]{new Color(232, 32, 32, 25), new Color(232, 32, 32, 0), new Color(232, 32, 32, 60)}));
            g2.fillRect(0, 0, w, h);
            g2.setColor(new Color(232, 32, 32, 42));
            for (int y = 14; y < h - 12; y += 12) {
                for (int x = 14; x < w - 14; x += 16) {
                    g2.fillRect(x, y, 2, 2);
                }
            }
            g2.setClip(null);
            g2.setColor(new Color(232, 32, 32, 105));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);

            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(RED);
            g2.drawLine(20, 24, 58, 24);
            g2.drawLine(w - 45, 18, w - 25, 18);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g2.setColor(RED);
            g2.drawString("ADRENASPORT STORE", 20, 50);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 19));
            g2.setColor(Color.WHITE);
            g2.drawString("Premium Gear", 20, 78);
            g2.setColor(RED);
            g2.drawString("For Every Sport", 20, 104);

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.setColor(new Color(224, 226, 232));
            g2.drawString("Shoes, apparel, and essentials", 20, 128);
            g2.setColor(new Color(232, 32, 32, 190));
            g2.drawLine(20, 138, 80, 138);
            g2.dispose();
        }
    }

    private static class CustomerRoot extends JPanel {
        CustomerRoot() {
            setBackground(DARK);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();

            g2.setPaint(new LinearGradientPaint(0, 0, w, h,
                    new float[]{0f, 0.45f, 1f},
                    new Color[]{new Color(4, 5, 7), new Color(8, 9, 12), new Color(14, 3, 6)}));
            g2.fillRect(0, 0, w, h);

            g2.setPaint(new GradientPaint(w, 0, new Color(232, 32, 32, 46), w / 2, h / 2, new Color(232, 32, 32, 0)));
            g2.fillRect(0, 0, w, h);

            g2.setColor(new Color(232, 32, 32, 18));
            for (int x = 260; x < w; x += 92) {
                g2.drawLine(x, 0, x + 115, h);
            }
            g2.dispose();
        }
    }

    private void drawInitials(Graphics2D g2, int cx, int cy) {
        String first = user == null || user.getFirstName() == null || user.getFirstName().isBlank()
                ? "C" : user.getFirstName().substring(0, 1);
        String last = user == null || user.getLastName() == null || user.getLastName().isBlank()
                ? "" : user.getLastName().substring(0, 1);
        String initials = (first + last).toUpperCase();
        g2.setFont(new Font("Segoe UI", Font.BOLD, 30));
        g2.setColor(Color.WHITE);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(initials, cx - fm.stringWidth(initials) / 2, cy + fm.getAscent() / 2 - 6);
    }

    private static void paintHeroBrand(Graphics2D g2, int x, int y) {
        drawBrand(g2, x, y - 18, 0.58);
    }

    private static void drawBrand(Graphics2D g2, int x, int y, double scale) {
        Graphics2D copy = (Graphics2D) g2.create();
        copy.translate(x, y);
        copy.scale(scale, scale);
        if (RUNNER_ICON != null) {
            copy.drawImage(RUNNER_ICON, -4, -6, 84, 102, null);
        } else {
            copy.setColor(RED);
            copy.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            copy.drawLine(12, 82, 38, 28);
            copy.drawLine(38, 28, 72, 52);
            copy.fillOval(60, 4, 16, 16);
        }
        copy.setFont(new Font("Segoe UI", Font.BOLD | Font.ITALIC, 45));
        copy.setColor(Color.WHITE);
        copy.drawString("ADRENA", 98, 46);
        copy.setColor(RED);
        copy.drawString("SPORT", 98, 92);
        copy.dispose();
    }

    private static void paintGlass(Graphics2D g2, int x, int y, int w, int h, int arc, Color color) {
        g2.setColor(new Color(232, 32, 32, 35));
        g2.fillRoundRect(x + 5, y + 6, Math.max(1, w - 8), Math.max(1, h - 8), arc, arc);
        g2.setColor(color);
        g2.fillRoundRect(x, y, w, h, arc, arc);
        g2.setColor(new Color(255, 255, 255, 20));
        g2.drawRoundRect(x, y, w, h, arc, arc);
        g2.setColor(new Color(232, 32, 32, 98));
        g2.drawRoundRect(x, y, w, h, arc, arc);
    }

    private static void drawPill(Graphics2D g2, String text, int cx, int y) {
        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
        FontMetrics fm = g2.getFontMetrics();
        int w = fm.stringWidth(text) + 22;
        int x = cx - w / 2;
        g2.setColor(new Color(232, 32, 32, 42));
        g2.fillRoundRect(x, y, w, 26, 8, 8);
        g2.setColor(new Color(232, 32, 32, 165));
        g2.drawRoundRect(x, y, w, 26, 8, 8);
        g2.setColor(RED);
        g2.drawString(text, x + 11, y + 17);
    }

    private static void drawBadge(Graphics2D g2, int x, int y, int value) {
        if (value <= 0) {
            return;
        }
        String text = String.valueOf(Math.min(99, value));
        g2.setColor(RED);
        g2.fillOval(x, y, 22, 22);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, x + (22 - fm.stringWidth(text)) / 2, y + 15);
    }

    private static void drawCentered(Graphics2D g2, String text, int cx, int y) {
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, cx - fm.stringWidth(text) / 2, y);
    }

    private static void drawIcon(Graphics2D g2, IconKind icon, int cx, int cy, Color color, double scale) {
        Graphics2D copy = (Graphics2D) g2.create();
        copy.translate(cx, cy);
        copy.scale(scale, scale);
        copy.setColor(color);
        copy.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (icon) {
            case HOME -> {
                Path2D p = new Path2D.Double();
                p.moveTo(-14, -2);
                p.lineTo(0, -16);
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
            case SHOE -> {
                copy.drawArc(-18, -12, 34, 24, 210, 120);
                copy.drawLine(-20, 9, 18, 9);
                copy.drawLine(-18, 9, -10, -3);
                copy.drawLine(-10, -3, 0, 5);
                copy.drawLine(0, 5, 15, 5);
                copy.drawLine(-6, 0, 3, 0);
                copy.drawLine(-2, 4, 7, 4);
            }
            case CART -> {
                copy.drawLine(-20, -15, -12, -15);
                copy.drawLine(-12, -15, -6, 10);
                copy.drawLine(-6, 10, 17, 10);
                copy.drawLine(-8, -5, 22, -5);
                copy.drawLine(22, -5, 15, 10);
                copy.fillOval(-5, 17, 5, 5);
                copy.fillOval(12, 17, 5, 5);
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
            case CARD -> {
                copy.drawRoundRect(-22, -14, 44, 28, 3, 3);
                copy.drawLine(-22, -4, 22, -4);
                copy.drawLine(-14, 7, -5, 7);
                copy.drawLine(6, 7, 14, 7);
            }
            case LOGOUT -> {
                copy.drawRoundRect(-20, -18, 24, 36, 4, 4);
                copy.drawLine(-1, 0, 24, 0);
                copy.drawLine(15, -10, 25, 0);
                copy.drawLine(15, 10, 25, 0);
            }
            case BAG -> {
                copy.drawRoundRect(-15, -8, 30, 25, 4, 4);
                copy.drawLine(-7, -8, -7, -16);
                copy.drawLine(7, -8, 7, -16);
                copy.drawArc(-7, -20, 14, 12, 0, 180);
            }
            case MONEY -> {
                copy.drawOval(-17, -17, 34, 34);
                copy.setFont(new Font("Segoe UI", Font.BOLD, 26));
                copy.drawString("$", -7, 10);
            }
            case TAG -> {
                Path2D p = new Path2D.Double();
                p.moveTo(-15, -17);
                p.lineTo(8, -17);
                p.lineTo(20, -5);
                p.lineTo(-2, 18);
                p.lineTo(-20, 0);
                p.closePath();
                copy.draw(p);
                copy.fillOval(3, -10, 4, 4);
            }
            case BADGE -> {
                copy.drawOval(-17, -17, 34, 34);
                copy.drawLine(0, -20, 5, -8);
                copy.drawLine(0, -20, -5, -8);
                copy.drawArc(-10, -6, 20, 20, 210, 120);
                copy.drawLine(-10, 17, -16, 27);
                copy.drawLine(10, 17, 16, 27);
            }
            case CALENDAR -> {
                copy.drawRoundRect(-17, -16, 34, 32, 4, 4);
                copy.drawLine(-17, -7, 17, -7);
                copy.drawLine(-8, -20, -8, -12);
                copy.drawLine(8, -20, 8, -12);
            }
            case BELL -> {
                copy.drawArc(-13, -16, 26, 26, 20, 140);
                copy.drawLine(-13, -1, -17, 12);
                copy.drawLine(13, -1, 17, 12);
                copy.drawLine(-17, 12, 17, 12);
                copy.drawArc(-5, 13, 10, 8, 200, 140);
            }
        }
        copy.dispose();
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
        int sy = y + (h - sh) / 2 + Math.max(160, h / 2);
        sy = Math.min(y, sy);
        g2.drawImage(image, sx, sy, sw, sh, null);
    }

    private static void drawHeroCover(Graphics2D g2, Image image, int x, int y, int w, int h) {
        int iw = image.getWidth(null);
        int ih = image.getHeight(null);
        if (iw <= 0 || ih <= 0) {
            return;
        }

        // The generated banner is very wide.
        // Scale by height so the athletes' faces and bodies stay visible,
        // then pin the image to the right side of the hero card.
        double scale = (double) h / ih;
        int sw = (int) Math.round(iw * scale);
        int sh = h;

        int sx = x + w - sw - 8;
        int sy = y;

        // If the window becomes small, keep the athletes inside the card.
        if (sx < x + 260) {
            sx = x + 260;
        }

        g2.drawImage(image, sx, sy, sw, sh, null);
    }

    private static Image loadImage(String name) {
        URL resource = CustomerDashboard.class.getResource("/adrenasport/assets/" + name);
        if (resource != null) {
            return new ImageIcon(resource).getImage();
        }

        File file = new File("src/adrenasport/assets/" + name);
        return file.exists() ? new ImageIcon(file.getAbsolutePath()).getImage() : null;
    }

    private enum IconKind {
        HOME, SHOE, CART, BOX, CARD, LOGOUT, BAG, MONEY, TAG, BADGE, CALENDAR, BELL
    }

    private interface TextValue {
        String text();
    }

    private static class CustomerStats {
        int totalOrders;
        int cartItems;
        int wishlistItems;
        int paymentCount;
        double totalSpent;
    }
}
