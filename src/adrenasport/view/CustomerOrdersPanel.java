package adrenasport.view;

import adrenasport.dao.CustomerOrderDAO;
import adrenasport.model.CustomerOrderSummary;
import adrenasport.model.User;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.LinearGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.net.URL;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class CustomerOrdersPanel extends JPanel {

    private static final Color RED = new Color(232, 32, 32);
    private static final Color HOT_RED = new Color(255, 54, 72);
    private static final Color GREEN = new Color(39, 215, 94);
    private static final Color GOLD = new Color(245, 170, 26);
    private static final Color BLUE = new Color(56, 178, 255);
    private static final Color DARK = new Color(7, 8, 11);
    private static final Color CARD = new Color(17, 18, 22, 232);
    private static final Color FIELD = new Color(14, 16, 19);
    private static final Color FIELD_LINE = new Color(62, 65, 74);
    private static final Color TEXT = new Color(242, 244, 248);
    private static final Color MUTED = new Color(168, 172, 184);
    private static final DecimalFormat MONEY = new DecimalFormat("$#,##0.00");
    private static final Image HERO_IMAGE = loadImage("customer-hero.png");
    private static final Image RUNNER_ICON = loadImage("runner-icon.png");

    private final User user;
    private final Runnable backAction;
    private final Runnable dataChangedAction;
    private final CustomerOrderDAO orderDAO = new CustomerOrderDAO();
    private final List<CustomerOrderSummary> currentOrders = new ArrayList<>();

    private final PlaceholderField searchField = new PlaceholderField("Enter order ID...");
    private final JComboBox<String> sortByBox =
            new JComboBox<>(new String[]{"Order Date", "Total Price", "Order ID", "Status"});
    private final JComboBox<String> sortDirectionBox =
            new JComboBox<>(new String[]{"Descending", "Ascending"});
    private final JComboBox<String> statusBox =
            new JComboBox<>(new String[]{"All Status", "Pending", "Completed", "Cancelled"});

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Order ID", "Total Price", "Order Date", "Status", "Payment Status", "Items", "Customer ID"},
            0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private JLabel countLabel;
    private JLabel balanceValue;
    private JLabel totalOrdersValue;
    private JLabel pendingValue;
    private JLabel completedValue;
    private JLabel cancelledValue;

    public CustomerOrdersPanel(User user, Runnable backAction, Runnable dataChangedAction) {
        this.user = user;
        this.backAction = backAction;
        this.dataChangedAction = dataChangedAction;
        setOpaque(false);
        buildUI();
        refreshData();
    }

    public void refreshData() {
        loadBalance();
        loadOrders();
        loadStats();
    }

    private void buildUI() {
        setLayout(new BorderLayout());

        JPanel main = new JPanel(new BorderLayout(10, 0));
        main.setOpaque(false);
        main.setBorder(new EmptyBorder(18, 20, 20, 24));

        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setOpaque(false);
        content.add(new OrdersHero(), BorderLayout.NORTH);
        content.add(createMiddlePanel(), BorderLayout.CENTER);
        content.add(createBottomBar(), BorderLayout.SOUTH);

        main.add(content, BorderLayout.CENTER);
        main.add(new OrdersSidePanel(), BorderLayout.EAST);
        add(main, BorderLayout.CENTER);
    }

    private JPanel createMiddlePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);
        panel.add(createBalanceAndStats(), BorderLayout.NORTH);
        panel.add(createTablePanel(), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createBalanceAndStats() {
        JPanel row = new JPanel(new GridLayout(1, 2, 10, 0));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(900, 92));

        GlassPanel balanceCard = new GlassPanel(12);
        balanceCard.setLayout(new BorderLayout(14, 0));
        balanceCard.setBorder(new EmptyBorder(14, 18, 14, 18));
        JPanel text = new JPanel(new GridLayout(2, 1, 0, 2));
        text.setOpaque(false);
        JLabel label = new JLabel("BALANCE");
        label.setForeground(MUTED);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        balanceValue = new JLabel("$0.00");
        balanceValue.setForeground(Color.WHITE);
        balanceValue.setFont(new Font("Segoe UI", Font.BOLD, 26));
        text.add(label);
        text.add(balanceValue);
        balanceCard.add(text, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new GridLayout(1, 2, 10, 0));
        buttons.setOpaque(false);
        JButton minus = new SquareButton("-", RED);
        minus.addActionListener(e -> changeBalance(-5));
        JButton plus = new SquareButton("+", GREEN);
        plus.addActionListener(e -> changeBalance(5));
        buttons.add(minus);
        buttons.add(plus);
        balanceCard.add(buttons, BorderLayout.EAST);

        GlassPanel statsCard = new GlassPanel(12);
        statsCard.setLayout(new GridLayout(1, 4, 0, 0));
        statsCard.setBorder(new EmptyBorder(12, 12, 12, 12));
        totalOrdersValue = statValue();
        pendingValue = statValue();
        completedValue = statValue();
        cancelledValue = statValue();
        statsCard.add(new MiniStat("Total Orders", totalOrdersValue, RED));
        statsCard.add(new MiniStat("Pending", pendingValue, GOLD));
        statsCard.add(new MiniStat("Completed", completedValue, GREEN));
        statsCard.add(new MiniStat("Cancelled", cancelledValue, HOT_RED));

        row.add(balanceCard);
        row.add(statsCard);
        return row;
    }

    private JPanel createTablePanel() {
        GlassPanel panel = new GlassPanel(14);
        panel.setLayout(new BorderLayout());

        table.setRowHeight(56);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowGrid(true);
        table.setGridColor(new Color(38, 40, 45));
        table.setBackground(new Color(8, 9, 11));
        table.setForeground(new Color(226, 228, 232));
        table.setSelectionBackground(new Color(104, 18, 25));
        table.setSelectionForeground(Color.WHITE);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setDefaultRenderer(Object.class, new OrdersTableRenderer());

        int[] widths = {86, 130, 150, 120, 130, 72, 90};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        JTableHeader header = table.getTableHeader();
        header.setDefaultRenderer(new HeaderRenderer());
        header.setPreferredSize(new Dimension(0, 42));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(new Color(8, 9, 11));
        scrollPane.setColumnHeaderView(null);
        styleScrollBar(scrollPane.getVerticalScrollBar());
        styleScrollBar(scrollPane.getHorizontalScrollBar());

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(header, BorderLayout.NORTH);
        wrap.add(scrollPane, BorderLayout.CENTER);
        panel.add(wrap, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(12, 16, 12, 16));
        countLabel = new JLabel("Showing orders");
        countLabel.setForeground(MUTED);
        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footer.add(countLabel, BorderLayout.WEST);
        panel.add(footer, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createBottomBar() {
        GlassPanel panel = new GlassPanel(12);
        panel.setLayout(new BorderLayout());
        panel.setPreferredSize(new Dimension(900, 68));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JButton back = new DarkButton("BACK TO DASHBOARD");
        back.setPreferredSize(new Dimension(190, 44));
        back.addActionListener(e -> backToDashboard());
        panel.add(back, BorderLayout.WEST);
        return panel;
    }

    private void loadOrders() {
        currentOrders.clear();
        currentOrders.addAll(orderDAO.findOrders(
                user,
                value(searchField),
                String.valueOf(sortByBox.getSelectedItem()),
                String.valueOf(sortDirectionBox.getSelectedItem()),
                String.valueOf(statusBox.getSelectedItem())
        ));

        tableModel.setRowCount(0);
        for (CustomerOrderSummary order : currentOrders) {
            tableModel.addRow(new Object[]{
                order.getOrderId(),
                MONEY.format(order.getTotalPrice()),
                order.getOrderDate(),
                order.getStatus(),
                order.getPaymentStatus(),
                order.getItemCount(),
                order.getCustomerId()
            });
        }

        if (countLabel != null) {
            int total = currentOrders.size();
            countLabel.setText(total == 0
                    ? "Showing 0 orders"
                    : "Showing 1 to " + total + " of " + total + " order(s)");
        }
    }

    private void loadBalance() {
        double balance = orderDAO.loadBalance(user);
        if (balanceValue != null) {
            balanceValue.setText(MONEY.format(balance));
        }
    }

    private void loadStats() {
        CustomerOrderDAO.CustomerOrderStats stats = orderDAO.loadStats(user);
        if (totalOrdersValue != null) {
            totalOrdersValue.setText(String.valueOf(stats.total()));
            pendingValue.setText(String.valueOf(stats.pending()));
            completedValue.setText(String.valueOf(stats.completed()));
            cancelledValue.setText(String.valueOf(stats.cancelled()));
        }
    }

    private CustomerOrderSummary selectedOrder() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an order first.");
            return null;
        }
        return currentOrders.get(table.convertRowIndexToModel(row));
    }

    private void paySelectedOrder() {
        CustomerOrderSummary order = selectedOrder();
        if (order == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(
                this,
                "Pay " + MONEY.format(order.getTotalPrice()) + " for order #" + order.getOrderId() + "?",
                "Payment",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        CustomerOrderDAO.OperationResult result = orderDAO.payOrder(user, order.getOrderId());
        JOptionPane.showMessageDialog(this, result.message);
        refreshAfterChange(result.success);
    }

    private void cancelSelectedOrder() {
        CustomerOrderSummary order = selectedOrder();
        if (order == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to completely delete this order?",
                "Cancel Order",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        CustomerOrderDAO.OperationResult result = orderDAO.cancelOrder(user, order.getOrderId());
        JOptionPane.showMessageDialog(this, result.message);
        refreshAfterChange(result.success);
    }

    private void changeBalance(double delta) {
        CustomerOrderDAO.OperationResult result = orderDAO.changeBalance(user, delta);
        if (!result.success) {
            JOptionPane.showMessageDialog(this, result.message);
        }
        refreshAfterChange(result.success);
    }

    private void refreshAfterChange(boolean changed) {
        refreshData();
        if (changed && dataChangedAction != null) {
            dataChangedAction.run();
        }
    }

    private void backToDashboard() {
        if (dataChangedAction != null) {
            dataChangedAction.run();
        }
        if (backAction != null) {
            backAction.run();
        }
    }

    private String value(JTextField field) {
        return field.getText() == null ? "" : field.getText().trim();
    }

    private String fullName() {
        String first = user == null || user.getFirstName() == null ? "" : user.getFirstName().trim();
        String last = user == null || user.getLastName() == null ? "" : user.getLastName().trim();
        String name = (first + " " + last).trim();
        return name.isEmpty() ? "Customer" : name;
    }

    private String initials() {
        String first = user == null || user.getFirstName() == null || user.getFirstName().isBlank()
                ? "C" : user.getFirstName().substring(0, 1);
        String last = user == null || user.getLastName() == null || user.getLastName().isBlank()
                ? "" : user.getLastName().substring(0, 1);
        return (first + last).toUpperCase();
    }

    private static Graphics2D quality(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g2;
    }

    private class OrdersHero extends JPanel {
        OrdersHero() {
            setOpaque(false);
            setPreferredSize(new Dimension(900, 178));
            setLayout(new BorderLayout(18, 0));
            setBorder(new EmptyBorder(22, 22, 22, 22));

            JPanel left = new JPanel(new BorderLayout(0, 8));
            left.setOpaque(false);
            JLabel title = new JLabel("<html><span style='color:white'>MY </span>"
                    + "<span style='color:#e82020'>ORDERS</span></html>");
            title.setFont(new Font("Segoe UI", Font.BOLD, 30));
            JLabel sub = new JLabel("Track and manage your AdrenaSport orders in one place.");
            sub.setForeground(new Color(218, 220, 226));
            sub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            left.add(title, BorderLayout.NORTH);
            left.add(sub, BorderLayout.CENTER);

            JPanel buttons = new JPanel(new GridLayout(1, 4, 12, 0));
            buttons.setOpaque(false);
            JButton pay = new GreenButton("PAYMENT");
            pay.addActionListener(e -> paySelectedOrder());
            JButton cancel = new RedButton("CANCEL ORDER");
            cancel.addActionListener(e -> cancelSelectedOrder());
            JButton refresh = new DarkButton("REFRESH");
            refresh.addActionListener(e -> refreshData());
            JButton back = new DarkButton("BACK");
            back.addActionListener(e -> backToDashboard());
            buttons.add(pay);
            buttons.add(cancel);
            buttons.add(refresh);
            buttons.add(back);
            left.add(buttons, BorderLayout.SOUTH);
            add(left, BorderLayout.CENTER);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();
            Shape clip = new RoundRectangle2D.Double(0, 0, w - 1, h - 1, 16, 16);
            g2.setClip(clip);
            if (HERO_IMAGE != null) {
                drawCover(g2, HERO_IMAGE, 0, 0, w, h);
            } else {
                g2.setColor(DARK);
                g2.fillRect(0, 0, w, h);
            }
            g2.setPaint(new LinearGradientPaint(0, 0, w, 0,
                    new float[]{0f, 0.45f, 0.78f, 1f},
                    new Color[]{new Color(0, 0, 0, 250), new Color(0, 0, 0, 215),
                        new Color(0, 0, 0, 80), new Color(0, 0, 0, 220)}));
            g2.fillRect(0, 0, w, h);
            g2.setClip(null);
            drawBrand(g2, w - 350, 34, 0.52);
            g2.setColor(new Color(232, 32, 32, 90));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private class OrdersSidePanel extends JPanel {
        OrdersSidePanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(258, 800));
            setLayout(new BorderLayout(0, 10));

            JPanel profile = new GlassPanel(12);
            profile.setPreferredSize(new Dimension(258, 72));
            profile.setLayout(new BorderLayout(10, 0));
            profile.setBorder(new EmptyBorder(10, 12, 10, 12));
            JLabel initials = new JLabel(initials(), SwingConstants.CENTER);
            initials.setPreferredSize(new Dimension(48, 48));
            initials.setForeground(Color.WHITE);
            initials.setFont(new Font("Segoe UI", Font.BOLD, 20));
            initials.setBorder(BorderFactory.createLineBorder(RED, 2));
            JPanel text = new JPanel(new GridLayout(2, 1));
            text.setOpaque(false);
            JLabel name = new JLabel(fullName());
            name.setForeground(Color.WHITE);
            name.setFont(new Font("Segoe UI", Font.BOLD, 14));
            JLabel status = new JLabel("AdrenaSport Member");
            status.setForeground(RED);
            status.setFont(new Font("Segoe UI", Font.BOLD, 11));
            text.add(name);
            text.add(status);
            profile.add(initials, BorderLayout.WEST);
            profile.add(text, BorderLayout.CENTER);

            JPanel controls = new JPanel();
            controls.setOpaque(false);
            controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));
            controls.add(sizedCard(searchCard(), 170));
            controls.add(Box.createVerticalStrut(10));
            controls.add(sizedCard(sortCard(), 166));
            controls.add(Box.createVerticalStrut(10));
            controls.add(sizedCard(statusCard(), 176));

            add(profile, BorderLayout.NORTH);
            add(controls, BorderLayout.CENTER);
        }

        private JPanel sizedCard(JPanel card, int height) {
            card.setPreferredSize(new Dimension(258, height));
            card.setMaximumSize(new Dimension(258, height));
            card.setMinimumSize(new Dimension(258, height));
            return card;
        }

        private JPanel searchCard() {
            GlassPanel card = new GlassPanel(12);
            card.setLayout(new BorderLayout(0, 12));
            card.setBorder(new EmptyBorder(18, 16, 18, 16));
            card.add(sectionTitle("SEARCH BY"), BorderLayout.NORTH);
            JPanel body = new JPanel(new GridLayout(3, 1, 0, 9));
            body.setOpaque(false);
            body.add(labelPlain("Order ID"));
            body.add(new FieldShell(searchField, 220, 40));
            JButton search = new RedButton("SEARCH");
            search.addActionListener(e -> loadOrders());
            body.add(search);
            card.add(body, BorderLayout.CENTER);
            return card;
        }

        private JPanel sortCard() {
            GlassPanel card = new GlassPanel(12);
            card.setLayout(new GridLayout(4, 1, 0, 9));
            card.setBorder(new EmptyBorder(18, 16, 18, 16));
            styleCombo(sortByBox);
            styleCombo(sortDirectionBox);
            card.add(sectionTitle("SORT BY"));
            card.add(new ComboShell(sortByBox, 220, 40));
            card.add(new ComboShell(sortDirectionBox, 220, 40));
            JButton sort = new DarkButton("SORT");
            sort.addActionListener(e -> loadOrders());
            card.add(sort);
            return card;
        }

        private JPanel statusCard() {
            GlassPanel card = new GlassPanel(12);
            card.setLayout(new BorderLayout(0, 12));
            card.setBorder(new EmptyBorder(18, 16, 18, 16));
            styleCombo(statusBox);
            card.add(sectionTitle("FILTER BY"), BorderLayout.NORTH);
            JPanel body = new JPanel(new GridLayout(3, 1, 0, 9));
            body.setOpaque(false);
            body.add(labelPlain("Status"));
            body.add(new ComboShell(statusBox, 220, 40));
            JButton apply = new RedButton("APPLY STATUS");
            apply.addActionListener(e -> loadOrders());
            body.add(apply);
            card.add(body, BorderLayout.CENTER);
            return card;
        }
    }

    private class MiniStat extends JPanel {
        private final String title;
        private final JLabel value;
        private final Color color;

        MiniStat(String title, JLabel value, Color color) {
            this.title = title;
            this.value = value;
            this.color = color;
            setOpaque(false);
            setLayout(new BorderLayout(8, 0));
            setBorder(new EmptyBorder(0, 12, 0, 12));
            add(value, BorderLayout.CENTER);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval(2, getHeight() / 2 - 16, 32, 32);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g2.setColor(MUTED);
            g2.drawString(title, 54, getHeight() / 2 + 18);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private JLabel statValue() {
        JLabel label = new JLabel("0");
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Segoe UI", Font.BOLD, 22));
        label.setBorder(new EmptyBorder(0, 52, 18, 0));
        return label;
    }

    private JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text + " :");
        label.setForeground(RED);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        return label;
    }

    private JLabel labelPlain(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return label;
    }

    private static class GlassPanel extends JPanel {
        private final int radius;

        GlassPanel(int radius) {
            this.radius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            Shape shape = new RoundRectangle2D.Double(
                    0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.setColor(CARD);
            g2.fill(shape);
            g2.setPaint(new LinearGradientPaint(0, 0, getWidth(), getHeight(),
                    new float[]{0f, 1f},
                    new Color[]{new Color(255, 255, 255, 13), new Color(232, 32, 32, 14)}));
            g2.fill(shape);
            g2.setColor(new Color(232, 32, 32, 80));
            g2.draw(shape);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class FieldShell extends JPanel {
        FieldShell(Component child, int width, int height) {
            setLayout(new BorderLayout());
            setOpaque(false);
            setBorder(new EmptyBorder(0, 12, 0, 12));
            setPreferredSize(new Dimension(width, height));
            add(child, BorderLayout.CENTER);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            g2.setColor(FIELD);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
            g2.setColor(FIELD_LINE);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
            if (hasFocusedChild(this)) {
                g2.setColor(new Color(232, 32, 32, 160));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 8, 8);
            }
            g2.dispose();
            super.paintComponent(g);
        }

        private boolean hasFocusedChild(Component component) {
            if (component.isFocusOwner()) {
                return true;
            }
            if (component instanceof JComponent container) {
                for (Component child : container.getComponents()) {
                    if (hasFocusedChild(child)) {
                        return true;
                    }
                }
            }
            return false;
        }
    }

    private static class ComboShell extends FieldShell {
        ComboShell(JComboBox<String> combo, int width, int height) {
            super(combo, width, height);
            styleCombo(combo);
        }
    }

    private static class PlaceholderField extends JTextField {
        private final String placeholder;

        PlaceholderField(String placeholder) {
            this.placeholder = placeholder;
            setOpaque(false);
            setBorder(null);
            setForeground(TEXT);
            setCaretColor(HOT_RED);
            setFont(new Font("Segoe UI", Font.PLAIN, 12));
            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    repaintParent();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    repaintParent();
                }

                private void repaintParent() {
                    repaint();
                    if (getParent() != null) {
                        getParent().repaint();
                    }
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty() && !isFocusOwner()) {
                Graphics2D g2 = quality(g);
                g2.setFont(getFont());
                g2.setColor(new Color(122, 126, 136));
                g2.drawString(placeholder, 0, getHeight() / 2 + 5);
                g2.dispose();
            }
        }
    }

    private static class RedButton extends JButton {
        RedButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            boolean hover = getModel().isRollover();
            int w = getWidth();
            int h = getHeight();
            g2.setColor(new Color(232, 32, 32, hover ? 76 : 44));
            g2.fillRoundRect(4, 5, w - 8, h - 6, 10, 10);
            g2.setPaint(new LinearGradientPaint(0, 0, w, 0,
                    new float[]{0f, 1f},
                    hover
                            ? new Color[]{new Color(255, 48, 58), new Color(184, 12, 24)}
                            : new Color[]{new Color(190, 18, 29), new Color(104, 10, 18)}));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 8, 8);
            g2.setColor(HOT_RED);
            g2.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);
            paintButtonText(g2, this);
            g2.dispose();
        }
    }

    private static class DarkButton extends RedButton {
        DarkButton(String text) {
            super(text);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            boolean hover = getModel().isRollover();
            int w = getWidth();
            int h = getHeight();
            g2.setPaint(new LinearGradientPaint(0, 0, w, h,
                    new float[]{0f, 1f},
                    hover
                            ? new Color[]{new Color(45, 46, 52), new Color(20, 21, 25)}
                            : new Color[]{new Color(30, 31, 36), new Color(14, 15, 18)}));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 8, 8);
            g2.setColor(hover ? new Color(232, 32, 32, 135) : new Color(255, 255, 255, 28));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);
            paintButtonText(g2, this);
            g2.dispose();
        }
    }

    private static class GreenButton extends DarkButton {
        GreenButton(String text) {
            super(text);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            boolean hover = getModel().isRollover();
            int w = getWidth();
            int h = getHeight();
            g2.setColor(new Color(39, 215, 94, hover ? 54 : 30));
            g2.fillRoundRect(4, 5, w - 8, h - 6, 10, 10);
            g2.setPaint(new LinearGradientPaint(0, 0, w, 0,
                    new float[]{0f, 1f},
                    hover
                            ? new Color[]{new Color(26, 120, 55), new Color(12, 66, 30)}
                            : new Color[]{new Color(17, 86, 42), new Color(8, 45, 23)}));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 8, 8);
            g2.setColor(GREEN);
            g2.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);
            paintButtonText(g2, this);
            g2.dispose();
        }
    }

    private static class SquareButton extends JButton {
        private final Color color;

        SquareButton(String text, Color color) {
            super(text);
            this.color = color;
            setPreferredSize(new Dimension(52, 42));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 22));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            boolean hover = getModel().isRollover();
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), hover ? 85 : 42));
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
            g2.setColor(color);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
            paintButtonText(g2, this);
            g2.dispose();
        }
    }

    private static void paintButtonText(Graphics2D g2, JButton button) {
        g2.setFont(button.getFont());
        g2.setColor(button.getForeground());
        FontMetrics fm = g2.getFontMetrics();
        int x = (button.getWidth() - fm.stringWidth(button.getText())) / 2;
        int y = (button.getHeight() - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(button.getText(), x, y);
    }

    private static class OrdersTableRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, value, selected, hasFocus, row, column);
            label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            label.setBorder(new EmptyBorder(0, 12, 0, 8));
            label.setBackground(selected ? new Color(104, 18, 25)
                    : row % 2 == 0 ? new Color(9, 10, 12) : new Color(12, 13, 16));
            label.setForeground(new Color(222, 224, 228));
            if (column == 1) {
                label.setForeground(Color.WHITE);
                label.setFont(new Font("Segoe UI", Font.BOLD, 12));
            }
            if (column == 3 || column == 4) {
                String text = String.valueOf(value);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                if (text.equalsIgnoreCase("Completed") || text.equalsIgnoreCase("Approved")) {
                    label.setForeground(GREEN);
                } else if (text.equalsIgnoreCase("Cancelled") || text.equalsIgnoreCase("Canceled")) {
                    label.setForeground(HOT_RED);
                } else {
                    label.setForeground(GOLD);
                }
                label.setFont(new Font("Segoe UI", Font.BOLD, 12));
            } else {
                label.setHorizontalAlignment(SwingConstants.LEFT);
            }
            return label;
        }
    }

    private static class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, value, selected, hasFocus, row, column);
            label.setBackground(new Color(23, 24, 27));
            label.setForeground(HOT_RED);
            label.setFont(new Font("Segoe UI", Font.BOLD, 12));
            label.setBorder(new EmptyBorder(0, 12, 0, 8));
            return label;
        }
    }

    private static void styleCombo(JComboBox<String> combo) {
        combo.setOpaque(false);
        combo.setBackground(FIELD);
        combo.setForeground(TEXT);
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        combo.setBorder(BorderFactory.createEmptyBorder());
        combo.setFocusable(false);
        combo.setMaximumRowCount(8);
        combo.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton button = new JButton("v");
                button.setBorder(BorderFactory.createEmptyBorder());
                button.setContentAreaFilled(false);
                button.setFocusPainted(false);
                button.setForeground(MUTED);
                button.setFont(new Font("Segoe UI", Font.BOLD, 11));
                return button;
            }
        });
    }

    private static void styleScrollBar(JScrollBar bar) {
        bar.setPreferredSize(new Dimension(10, 10));
        bar.setBackground(new Color(10, 11, 13));
        bar.setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                thumbColor = new Color(92, 24, 30);
                trackColor = new Color(10, 11, 13);
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return zeroButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return zeroButton();
            }

            private JButton zeroButton() {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                button.setMinimumSize(new Dimension(0, 0));
                button.setMaximumSize(new Dimension(0, 0));
                return button;
            }
        });
    }

    private static void drawBrand(Graphics2D g2, int x, int y, double scale) {
        Graphics2D c = (Graphics2D) g2.create();
        c.translate(x, y);
        c.scale(scale, scale);
        if (RUNNER_ICON != null) {
            c.drawImage(RUNNER_ICON, -4, -6, 84, 102, null);
        } else {
            c.setColor(RED);
            c.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            c.drawLine(12, 82, 38, 28);
            c.drawLine(38, 28, 72, 52);
            c.fillOval(60, 4, 16, 16);
        }
        c.setFont(new Font("Segoe UI", Font.BOLD | Font.ITALIC, 45));
        c.setColor(Color.WHITE);
        c.drawString("ADRENA", 98, 46);
        c.setColor(RED);
        c.drawString("SPORT", 98, 92);
        c.dispose();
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

    private static Image loadImage(String name) {
        URL resource = CustomerOrdersPanel.class.getResource("/adrenasport/assets/" + name);
        if (resource != null) {
            return new ImageIcon(resource).getImage();
        }
        File file = new File("src/adrenasport/assets/" + name);
        return file.exists() ? new ImageIcon(file.getAbsolutePath()).getImage() : null;
    }
}
