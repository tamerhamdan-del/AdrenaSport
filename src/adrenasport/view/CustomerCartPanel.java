package adrenasport.view;

import adrenasport.dao.CartDAO;
import adrenasport.model.CartItemRecord;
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

public class CustomerCartPanel extends JPanel {

    private static final Color RED = new Color(232, 32, 32);
    private static final Color HOT_RED = new Color(255, 54, 72);
    private static final Color GREEN = new Color(39, 215, 94);
    private static final Color GOLD = new Color(245, 170, 26);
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
    private final CartDAO cartDAO = new CartDAO();
    private final List<CartItemRecord> currentItems = new ArrayList<>();

    private final PlaceholderField searchField = new PlaceholderField("Enter cart ID...");
    private final PlaceholderField quantityField = new PlaceholderField("Quantity");
    private final JComboBox<String> sortByBox =
            new JComboBox<>(new String[]{"Cart ID", "Product Name", "Price", "Quantity", "Total", "Date Added"});
    private final JComboBox<String> sortDirectionBox =
            new JComboBox<>(new String[]{"Ascending", "Descending"});

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Cart ID", "Product", "Brand", "Category", "Price (USD)", "Quantity", "Total (USD)", "Date Added"},
            0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private JLabel countLabel;
    private JLabel subtotalValue;
    private JLabel discountValue;
    private JLabel taxValue;
    private JLabel totalValue;

    public CustomerCartPanel(User user, Runnable backAction, Runnable dataChangedAction) {
        this.user = user;
        this.backAction = backAction;
        this.dataChangedAction = dataChangedAction;
        setOpaque(false);
        buildUI();
        refreshData();
    }

    public void refreshData() {
        loadCart();
        updateSummary();
    }

    private void buildUI() {
        setLayout(new BorderLayout());

        JPanel main = new JPanel(new BorderLayout(10, 0));
        main.setOpaque(false);
        main.setBorder(new EmptyBorder(18, 20, 20, 24));

        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setOpaque(false);
        content.add(new CartHero(), BorderLayout.NORTH);
        content.add(createTablePanel(), BorderLayout.CENTER);
        content.add(createBottomBar(), BorderLayout.SOUTH);

        main.add(content, BorderLayout.CENTER);
        main.add(new CartSidePanel(), BorderLayout.EAST);
        add(main, BorderLayout.CENTER);
    }

    private JPanel createTablePanel() {
        GlassPanel panel = new GlassPanel(14);
        panel.setLayout(new BorderLayout());

        table.setRowHeight(58);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowGrid(true);
        table.setGridColor(new Color(38, 40, 45));
        table.setBackground(new Color(8, 9, 11));
        table.setForeground(new Color(226, 228, 232));
        table.setSelectionBackground(new Color(104, 18, 25));
        table.setSelectionForeground(Color.WHITE);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setDefaultRenderer(Object.class, new CartTableRenderer());
        table.getSelectionModel().addListSelectionListener(e -> {
            CartItemRecord item = selectedItem(false);
            if (item != null) {
                quantityField.setText(String.valueOf(item.getQuantity()));
            }
        });

        int[] widths = {72, 190, 110, 110, 102, 92, 110, 140};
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
        countLabel = new JLabel("Showing cart items");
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

    private void loadCart() {
        currentItems.clear();
        currentItems.addAll(cartDAO.findCartItems(
                user,
                value(searchField),
                String.valueOf(sortByBox.getSelectedItem()),
                String.valueOf(sortDirectionBox.getSelectedItem())
        ));

        tableModel.setRowCount(0);
        for (CartItemRecord item : currentItems) {
            tableModel.addRow(new Object[]{
                item.getCartId(),
                item.getProductName(),
                item.getBrand(),
                item.getCategory(),
                MONEY.format(item.getUnitPrice()),
                item.getQuantity(),
                MONEY.format(item.getTotal()),
                item.getDateAdded()
            });
        }

        if (countLabel != null) {
            int total = currentItems.size();
            countLabel.setText(total == 0
                    ? "Showing 0 cart items"
                    : "Showing 1 to " + total + " of " + total + " cart item(s)");
        }
    }

    private void updateSummary() {
        CartDAO.CartSummary summary = cartDAO.calculateSummary(user);
        if (subtotalValue != null) {
            subtotalValue.setText(MONEY.format(summary.subtotal()));
            discountValue.setText("-" + MONEY.format(summary.discount()));
            taxValue.setText(MONEY.format(summary.tax()));
            totalValue.setText(MONEY.format(summary.total()));
        }
    }

    private CartItemRecord selectedItem(boolean showMessage) {
        int row = table.getSelectedRow();
        if (row < 0) {
            if (showMessage) {
                JOptionPane.showMessageDialog(this, "Please select an item from your cart first.");
            }
            return null;
        }
        return currentItems.get(table.convertRowIndexToModel(row));
    }

    private void removeSelectedItem() {
        CartItemRecord item = selectedItem(true);
        if (item == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to remove this item from your cart?",
                "Remove Item",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        CartDAO.AddResult result = cartDAO.removeItem(user, item.getCartItemId());
        JOptionPane.showMessageDialog(this, result.message);
        if (result.success) {
            refreshData();
            notifyDataChanged();
        }
    }

    private void updateQuantity() {
        CartItemRecord item = selectedItem(true);
        if (item == null) {
            return;
        }
        try {
            int quantity = Integer.parseInt(value(quantityField));
            CartDAO.AddResult result = cartDAO.updateQuantity(user, item.getCartItemId(), quantity);
            JOptionPane.showMessageDialog(this, result.message);
            if (result.success) {
                refreshData();
                notifyDataChanged();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid quantity.");
        }
    }

    private void placeOrder() {
        updateSummary();
        CartDAO.CartSummary summary = cartDAO.calculateSummary(user);
        int answer = JOptionPane.showConfirmDialog(
                this,
                "Place order with total " + MONEY.format(summary.total()) + "?",
                "Place Order",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        CartDAO.AddResult result = cartDAO.placeOrder(user);
        JOptionPane.showMessageDialog(this, result.message);
        if (result.success) {
            refreshData();
            notifyDataChanged();
        }
    }

    private void calculateTotal() {
        updateSummary();
        CartDAO.CartSummary summary = cartDAO.calculateSummary(user);
        JOptionPane.showMessageDialog(
                this,
                "Subtotal: " + MONEY.format(summary.subtotal())
                        + "\nTax (10%): " + MONEY.format(summary.tax())
                        + "\nTotal: " + MONEY.format(summary.total()),
                "Cart Total",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void backToDashboard() {
        notifyDataChanged();
        if (backAction != null) {
            backAction.run();
        }
    }

    private void notifyDataChanged() {
        if (dataChangedAction != null) {
            dataChangedAction.run();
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

    private class CartHero extends JPanel {
        CartHero() {
            setOpaque(false);
            setPreferredSize(new Dimension(900, 178));
            setLayout(new BorderLayout(18, 0));
            setBorder(new EmptyBorder(22, 22, 22, 22));

            JPanel left = new JPanel(new BorderLayout(0, 8));
            left.setOpaque(false);
            JLabel title = new JLabel("<html><span style='color:white'>MY </span>"
                    + "<span style='color:#e82020'>CART</span></html>");
            title.setFont(new Font("Segoe UI", Font.BOLD, 30));
            JLabel sub = new JLabel("Review your AdrenaSport items before placing your order.");
            sub.setForeground(new Color(218, 220, 226));
            sub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            left.add(title, BorderLayout.NORTH);
            left.add(sub, BorderLayout.CENTER);

            JPanel buttons = new JPanel(new GridLayout(2, 3, 12, 10));
            buttons.setOpaque(false);
            JButton remove = new RedButton("REMOVE ITEM");
            remove.addActionListener(e -> removeSelectedItem());
            JButton total = new DarkButton("CALCULATE TOTAL");
            total.addActionListener(e -> calculateTotal());
            JButton order = new GreenButton("PLACE ORDER");
            order.addActionListener(e -> placeOrder());
            JButton refresh = new DarkButton("REFRESH");
            refresh.addActionListener(e -> refreshData());
            JButton back = new DarkButton("BACK");
            back.addActionListener(e -> backToDashboard());
            JButton update = new GoldButton("UPDATE QTY");
            update.addActionListener(e -> updateQuantity());
            buttons.add(remove);
            buttons.add(total);
            buttons.add(order);
            buttons.add(refresh);
            buttons.add(back);
            buttons.add(update);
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

    private class CartSidePanel extends JPanel {
        CartSidePanel() {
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
            controls.add(sizedCard(searchCard(), 160));
            controls.add(Box.createVerticalStrut(10));
            controls.add(sizedCard(sortCard(), 150));
            controls.add(Box.createVerticalStrut(10));
            controls.add(sizedCard(quantityCard(), 120));
            controls.add(Box.createVerticalStrut(10));
            controls.add(sizedCard(summaryCard(), 220));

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
            body.add(labelPlain("Cart ID"));
            body.add(new FieldShell(searchField, 220, 40));
            JButton search = new RedButton("SEARCH");
            search.addActionListener(e -> loadCart());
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
            sort.addActionListener(e -> loadCart());
            card.add(sort);
            return card;
        }

        private JPanel quantityCard() {
            GlassPanel card = new GlassPanel(12);
            card.setLayout(new BorderLayout(0, 10));
            card.setBorder(new EmptyBorder(16, 16, 16, 16));
            card.add(sectionTitle("EDIT QUANTITY"), BorderLayout.NORTH);
            JPanel row = new JPanel(new GridLayout(1, 2, 10, 0));
            row.setOpaque(false);
            row.add(new FieldShell(quantityField, 92, 40));
            JButton update = new GreenButton("UPDATE");
            update.addActionListener(e -> updateQuantity());
            row.add(update);
            card.add(row, BorderLayout.CENTER);
            return card;
        }

        private JPanel summaryCard() {
            GlassPanel card = new GlassPanel(12);
            card.setLayout(new BorderLayout(0, 12));
            card.setBorder(new EmptyBorder(18, 16, 18, 16));
            card.add(sectionTitle("CART SUMMARY"), BorderLayout.NORTH);

            JPanel values = new JPanel(new GridLayout(4, 2, 0, 8));
            values.setOpaque(false);
            subtotalValue = valueLabel("$0.00", Color.WHITE, 13);
            discountValue = valueLabel("-$0.00", GREEN, 13);
            taxValue = valueLabel("$0.00", Color.WHITE, 13);
            totalValue = valueLabel("$0.00", HOT_RED, 24);
            values.add(summaryLabel("Subtotal"));
            values.add(subtotalValue);
            values.add(summaryLabel("Discount"));
            values.add(discountValue);
            values.add(summaryLabel("Tax (10%)"));
            values.add(taxValue);
            values.add(summaryLabel("TOTAL"));
            values.add(totalValue);
            card.add(values, BorderLayout.CENTER);

            JButton place = new RedButton("PLACE ORDER");
            place.setPreferredSize(new Dimension(220, 46));
            place.addActionListener(e -> placeOrder());
            card.add(place, BorderLayout.SOUTH);
            return card;
        }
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

    private JLabel summaryLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(MUTED);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        return label;
    }

    private JLabel valueLabel(String text, Color color, int size) {
        JLabel label = new JLabel(text, SwingConstants.RIGHT);
        label.setForeground(color);
        label.setFont(new Font("Segoe UI", Font.BOLD, size));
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

    private static class GoldButton extends DarkButton {
        GoldButton(String text) {
            super(text);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            boolean hover = getModel().isRollover();
            int w = getWidth();
            int h = getHeight();
            g2.setPaint(new LinearGradientPaint(0, 0, w, 0,
                    new float[]{0f, 1f},
                    hover
                            ? new Color[]{new Color(132, 86, 14), new Color(45, 30, 9)}
                            : new Color[]{new Color(84, 55, 11), new Color(22, 18, 10)}));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 8, 8);
            g2.setColor(GOLD);
            g2.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);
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

    private static class CartTableRenderer extends DefaultTableCellRenderer {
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
            if (column == 4 || column == 6) {
                label.setForeground(HOT_RED);
                label.setFont(new Font("Segoe UI", Font.BOLD, 12));
            }
            if (column == 5) {
                label.setForeground(GREEN);
                label.setFont(new Font("Segoe UI", Font.BOLD, 12));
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
        URL resource = CustomerCartPanel.class.getResource("/adrenasport/assets/" + name);
        if (resource != null) {
            return new ImageIcon(resource).getImage();
        }
        File file = new File("src/adrenasport/assets/" + name);
        return file.exists() ? new ImageIcon(file.getAbsolutePath()).getImage() : null;
    }
}
