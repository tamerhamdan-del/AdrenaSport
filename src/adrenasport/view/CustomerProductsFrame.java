package adrenasport.view;

import adrenasport.dao.CartDAO;
import adrenasport.dao.ProductDAO;
import adrenasport.model.ProductRecord;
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
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.net.URL;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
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

public class CustomerProductsFrame extends JPanel {

    private static final Color RED = new Color(232, 32, 32);
    private static final Color HOT_RED = new Color(255, 54, 72);
    private static final Color GREEN = new Color(39, 215, 94);
    private static final Color DARK = new Color(7, 8, 11);
    private static final Color CARD = new Color(17, 18, 22, 232);
    private static final Color FIELD = new Color(14, 16, 19);
    private static final Color FIELD_LINE = new Color(62, 65, 74);
    private static final Color TEXT = new Color(242, 244, 248);
    private static final Color MUTED = new Color(168, 172, 184);
    private static final DecimalFormat MONEY = new DecimalFormat("$#,##0.00");
    private static final Image RUNNER_ICON = loadImage("runner-icon.png");
    private static final Image HERO_IMAGE = loadImage("dashboard_bg.png");
    private static final Image PROMO_IMAGE = loadImage("signup-left-runner.png");

    private final User user;
    private final Runnable backAction;
    private final Runnable dataChangedAction;
    private final ProductDAO productDAO = new ProductDAO();
    private final CartDAO cartDAO = new CartDAO();
    private final List<ProductRecord> currentProducts = new ArrayList<>();

    private final PlaceholderField searchField = new PlaceholderField("Enter product name...");
    private final PlaceholderField filterNameField = new PlaceholderField("Enter product name...");
    private final JComboBox<String> sortByBox =
            new JComboBox<>(new String[]{"Product ID", "Product Name", "Price", "Brand", "Quantity", "Category"});
    private final JComboBox<String> sortDirectionBox =
            new JComboBox<>(new String[]{"Ascending", "Descending"});
    private final JComboBox<String> brandFilter = new JComboBox<>();
    private final JComboBox<String> categoryFilter = new JComboBox<>();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Product Name", "Brand", "Category", "Price (USD)", "Stock", "Description"},
            0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private JLabel countLabel;

    public CustomerProductsFrame(User user, Runnable backAction) {
        this(user, backAction, null);
    }

    public CustomerProductsFrame(User user, Runnable backAction, Runnable dataChangedAction) {
        this.user = user;
        this.backAction = backAction;
        this.dataChangedAction = dataChangedAction;
        setOpaque(false);
        buildUI();
        reloadFilters();
        loadProducts();
    }

    private void buildUI() {
        JPanel main = new JPanel(new BorderLayout(10, 0));
        main.setOpaque(false);
        main.setBorder(new EmptyBorder(18, 20, 20, 24));

        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setOpaque(false);
        content.add(new ProductHero(), BorderLayout.NORTH);
        content.add(createTablePanel(), BorderLayout.CENTER);
        main.add(content, BorderLayout.CENTER);
        main.add(new FilterSidebar(), BorderLayout.EAST);
        setLayout(new BorderLayout());
        add(main, BorderLayout.CENTER);
    }

    public void refreshData() {
        reloadFilters();
        loadProducts();
    }

    private JPanel createTablePanel() {
        GlassPanel panel = new GlassPanel(14);
        panel.setLayout(new BorderLayout());

        table.setRowHeight(54);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowGrid(true);
        table.setGridColor(new Color(38, 40, 45));
        table.setBackground(new Color(8, 9, 11));
        table.setForeground(new Color(226, 228, 232));
        table.setSelectionBackground(new Color(104, 18, 25));
        table.setSelectionForeground(Color.WHITE);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setDefaultRenderer(Object.class, new ProductTableRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(46);
        table.getColumnModel().getColumn(1).setPreferredWidth(190);
        table.getColumnModel().getColumn(2).setPreferredWidth(95);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(105);
        table.getColumnModel().getColumn(5).setPreferredWidth(90);
        table.getColumnModel().getColumn(6).setPreferredWidth(285);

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
        countLabel = new JLabel("Showing products");
        countLabel.setForeground(MUTED);
        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footer.add(countLabel, BorderLayout.WEST);
        panel.add(footer, BorderLayout.SOUTH);

        return panel;
    }

    private void reloadFilters() {
        Object selectedBrand = brandFilter.getSelectedItem();
        Object selectedCategory = categoryFilter.getSelectedItem();

        brandFilter.removeAllItems();
        brandFilter.addItem("All Brands");
        for (String brand : productDAO.findBrands()) {
            brandFilter.addItem(brand);
        }

        categoryFilter.removeAllItems();
        categoryFilter.addItem("All Categories");
        for (String category : productDAO.findCategories()) {
            categoryFilter.addItem(category);
        }

        restoreSelection(brandFilter, selectedBrand);
        restoreSelection(categoryFilter, selectedCategory);
        styleCombo(sortByBox);
        styleCombo(sortDirectionBox);
        styleCombo(brandFilter);
        styleCombo(categoryFilter);
    }

    private void restoreSelection(JComboBox<String> combo, Object selected) {
        if (selected == null) {
            combo.setSelectedIndex(0);
            return;
        }
        combo.setSelectedItem(selected);
        if (combo.getSelectedItem() == null) {
            combo.setSelectedIndex(0);
        }
    }

    private void loadProducts() {
        currentProducts.clear();
        String productNameCriteria = !value(filterNameField).isEmpty()
                ? value(filterNameField)
                : value(searchField);
        currentProducts.addAll(productDAO.findProducts(
                "",
                productNameCriteria,
                String.valueOf(brandFilter.getSelectedItem()),
                String.valueOf(categoryFilter.getSelectedItem()),
                null,
                null,
                String.valueOf(sortByBox.getSelectedItem()),
                String.valueOf(sortDirectionBox.getSelectedItem())
        ));

        tableModel.setRowCount(0);
        for (ProductRecord product : currentProducts) {
            tableModel.addRow(new Object[]{
                product.getProductId(),
                product.getProductName(),
                product.getBrand(),
                product.getCategory(),
                MONEY.format(product.getPrice()),
                stockText(product),
                product.getDescription()
            });
        }
        if (countLabel != null) {
            int total = currentProducts.size();
            countLabel.setText(total == 0
                    ? "Showing 0 products"
                    : "Showing 1 to " + total + " of " + total + " products");
        }
    }

    private void searchProducts() {
        filterNameField.setText("");
        if (brandFilter.getItemCount() > 0) {
            brandFilter.setSelectedIndex(0);
        }
        if (categoryFilter.getItemCount() > 0) {
            categoryFilter.setSelectedIndex(0);
        }
        loadProducts();
    }

    private void applyFilter(boolean includeSort) {
        boolean hasFilter = !value(filterNameField).isEmpty()
                || (brandFilter.getSelectedIndex() > 0)
                || (categoryFilter.getSelectedIndex() > 0);
        if (!hasFilter && !includeSort) {
            JOptionPane.showMessageDialog(this, "Please choose at least one filter option.");
            return;
        }
        searchField.setText("");
        loadProducts();
    }

    private void refreshList() {
        reloadFilters();
        searchField.setText("");
        filterNameField.setText("");
        if (brandFilter.getItemCount() > 0) {
            brandFilter.setSelectedIndex(0);
        }
        if (categoryFilter.getItemCount() > 0) {
            categoryFilter.setSelectedIndex(0);
        }
        loadProducts();
    }

    private ProductRecord selectedProduct() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a product from the table first.");
            return null;
        }
        return currentProducts.get(table.convertRowIndexToModel(row));
    }

    private void addSelectedToCart() {
        ProductRecord selected = selectedProduct();
        if (selected == null) {
            return;
        }
        if (selected.getQuantity() <= 0) {
            JOptionPane.showMessageDialog(this, "This product is out of stock.");
            return;
        }

        while (true) {
            String input = JOptionPane.showInputDialog(
                    this,
                    "Enter quantity for " + selected.getProductName() + " (available: "
                            + selected.getQuantity() + "):",
                    "Add to Cart",
                    JOptionPane.QUESTION_MESSAGE
            );
            if (input == null) {
                return;
            }
            try {
                int quantity = Integer.parseInt(input.trim());
                if (quantity <= 0) {
                    JOptionPane.showMessageDialog(this, "Quantity must be a positive number.");
                    continue;
                }
                if (quantity > selected.getQuantity()) {
                    JOptionPane.showMessageDialog(this, "Quantity cannot exceed available stock.");
                    continue;
                }
                CartDAO.AddResult result = cartDAO.addToCart(user, selected, quantity);
                JOptionPane.showMessageDialog(this, result.message);
                if (result.success) {
                    if (dataChangedAction != null) {
                        dataChangedAction.run();
                    }
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid number.");
            }
        }
    }

    private String stockText(ProductRecord product) {
        if (product.getQuantity() <= 0) {
            return "0 Out";
        }
        if (product.getQuantity() <= 12) {
            return product.getQuantity() + " Low";
        }
        return product.getQuantity() + " Stock";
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

    private void backToDashboard() {
        if (backAction != null) {
            backAction.run();
        }
    }

    private static Graphics2D quality(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g2;
    }

    private class ProductHero extends JPanel {
        ProductHero() {
            setOpaque(false);
            setPreferredSize(new Dimension(900, 178));
            setLayout(new BorderLayout());
            setBorder(new EmptyBorder(22, 22, 22, 22));

            JPanel left = new JPanel(new BorderLayout(0, 8));
            left.setOpaque(false);
            JLabel title = new JLabel("<html><span style='color:white'>VIEW </span>"
                    + "<span style='color:#e82020'>PRODUCTS</span></html>");
            title.setFont(new Font("Segoe UI", Font.BOLD, 30));
            JLabel sub = new JLabel("Browse premium AdrenaSport gear, filter your picks, and add items to cart.");
            sub.setForeground(new Color(218, 220, 226));
            sub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            left.add(title, BorderLayout.NORTH);
            left.add(sub, BorderLayout.CENTER);

            JPanel buttons = new JPanel(new GridLayout(1, 3, 12, 0));
            buttons.setOpaque(false);
            JButton refresh = new DarkButton("REFRESH LIST");
            refresh.addActionListener(e -> refreshList());
            JButton back = new DarkButton("BACK");
            back.addActionListener(e -> backToDashboard());
            JButton add = new RedButton("ADD TO CART");
            add.addActionListener(e -> addSelectedToCart());
            buttons.add(refresh);
            buttons.add(back);
            buttons.add(add);
            left.add(buttons, BorderLayout.SOUTH);
            add(left, BorderLayout.WEST);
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
                    new float[]{0f, 0.45f, 0.75f, 1f},
                    new Color[]{new Color(0, 0, 0, 250), new Color(0, 0, 0, 210),
                        new Color(0, 0, 0, 60), new Color(0, 0, 0, 205)}));
            g2.fillRect(0, 0, w, h);
            g2.setClip(null);
            drawBrand(g2, w - 352, 36, 0.55);
            g2.setColor(new Color(232, 32, 32, 90));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private class FilterSidebar extends JPanel {
        FilterSidebar() {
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
            JLabel status = new JLabel("Premium Customer");
            status.setForeground(RED);
            status.setFont(new Font("Segoe UI", Font.BOLD, 11));
            text.add(name);
            text.add(status);
            profile.add(initials, BorderLayout.WEST);
            profile.add(text, BorderLayout.CENTER);

            JPanel controls = new JPanel();
            controls.setOpaque(false);
            controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));
            controls.add(sizedCard(searchCard(), 162));
            controls.add(Box.createVerticalStrut(10));
            controls.add(sizedCard(sortCard(), 162));
            controls.add(Box.createVerticalStrut(10));
            controls.add(sizedCard(filterCard(), 252));
            controls.add(Box.createVerticalStrut(10));
            controls.add(sizedCard(filterSortCard(), 142));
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
            JPanel body = new JPanel(new BorderLayout(0, 12));
            body.setOpaque(false);
            body.add(labelPlain("Product Name"), BorderLayout.NORTH);
            body.add(new FieldShell(searchField, 220, 40), BorderLayout.CENTER);
            JButton search = new RedButton("SEARCH");
            search.setPreferredSize(new Dimension(220, 42));
            search.addActionListener(e -> searchProducts());
            body.add(search, BorderLayout.SOUTH);
            card.add(body, BorderLayout.CENTER);
            return card;
        }

        private JPanel sortCard() {
            GlassPanel card = new GlassPanel(12);
            card.setLayout(new GridLayout(4, 1, 0, 9));
            card.setBorder(new EmptyBorder(18, 16, 18, 16));
            card.add(sectionTitle("SORT BY"));
            card.add(new ComboShell(sortByBox, 220, 40));
            card.add(new ComboShell(sortDirectionBox, 220, 40));
            JButton sort = new DarkButton("SORT");
            sort.addActionListener(e -> loadProducts());
            card.add(sort);
            return card;
        }

        private JPanel filterCard() {
            GlassPanel card = new GlassPanel(12);
            card.setLayout(new BorderLayout(0, 10));
            card.setBorder(new EmptyBorder(16, 16, 16, 16));
            card.add(sectionTitle("FILTER BY"), BorderLayout.NORTH);

            JPanel fields = new JPanel(new GridLayout(3, 1, 0, 8));
            fields.setOpaque(false);
            fields.add(labeledControl("Product Name", new FieldShell(filterNameField, 220, 36)));
            fields.add(labeledControl("Brand", new ComboShell(brandFilter, 220, 36)));
            fields.add(labeledControl("Category", new ComboShell(categoryFilter, 220, 36)));
            card.add(fields, BorderLayout.CENTER);

            JButton apply = new RedButton("APPLY FILTER");
            apply.addActionListener(e -> applyFilter(false));
            apply.setPreferredSize(new Dimension(220, 40));
            card.add(apply, BorderLayout.SOUTH);
            return card;
        }

        private JPanel labeledControl(String label, JComponent control) {
            JPanel wrapper = new JPanel(new BorderLayout(0, 4));
            wrapper.setOpaque(false);
            wrapper.add(labelPlain(label), BorderLayout.NORTH);
            wrapper.add(control, BorderLayout.CENTER);
            return wrapper;
        }

        private JPanel filterSortCard() {
            GlassPanel card = new GlassPanel(12);
            card.setLayout(new BorderLayout(0, 8));
            card.setBorder(new EmptyBorder(22, 16, 18, 16));
            JButton both = new GreenButton("FILTER & SORT");
            both.setPreferredSize(new Dimension(220, 48));
            both.addActionListener(e -> applyFilter(true));
            JLabel hint = new JLabel("<html><center>Apply selected filters and sorting<br/>to get the best results.</center></html>",
                    SwingConstants.CENTER);
            hint.setForeground(MUTED);
            hint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            card.add(both, BorderLayout.NORTH);
            card.add(hint, BorderLayout.CENTER);
            return card;
        }
    }

    private class Sidebar extends JPanel {
        Sidebar() {
            setOpaque(false);
            setPreferredSize(new Dimension(238, 850));
            setLayout(new BorderLayout(0, 12));
            setBorder(new EmptyBorder(24, 14, 16, 14));

            JPanel top = new JPanel(new BorderLayout(0, 20));
            top.setOpaque(false);
            top.add(new SidebarBrand(), BorderLayout.NORTH);
            top.add(new SidebarNav(), BorderLayout.CENTER);
            add(top, BorderLayout.NORTH);
            add(new SidebarPromo(), BorderLayout.SOUTH);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(new Color(5, 6, 8, 246));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 12, 12);
            g2.setColor(new Color(255, 255, 255, 22));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private class SidebarNav extends JPanel {
        SidebarNav() {
            setOpaque(false);
            setLayout(new GridLayout(6, 1, 0, 8));
            add(new NavButton("Dashboard", false, CustomerProductsFrame.this::backToDashboard));
            add(new NavButton("View Products", true, () -> {}));
            add(new NavButton("My Cart", false, () -> JOptionPane.showMessageDialog(CustomerProductsFrame.this,
                    "Cart interface will open here.")));
            add(new NavButton("My Orders", false, () -> JOptionPane.showMessageDialog(CustomerProductsFrame.this,
                    "Orders interface will open here.")));
            add(new NavButton("Payments", false, () -> JOptionPane.showMessageDialog(CustomerProductsFrame.this,
                    "Payments interface will open here.")));
            add(new NavButton("Logout", false, () -> {
                new LoginFrame().setVisible(true);
                dispose();
            }));
        }

        private void dispose() {
            throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
        }
    }

    private static class SidebarBrand extends JPanel {
        SidebarBrand() {
            setOpaque(false);
            setPreferredSize(new Dimension(210, 90));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            drawBrand(g2, 14, 8, 0.48);
            g2.dispose();
        }
    }

    private static class SidebarPromo extends JPanel {
        SidebarPromo() {
            setOpaque(false);
            setPreferredSize(new Dimension(210, 330));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();
            Shape clip = new RoundRectangle2D.Double(0, 0, w - 1, h - 1, 12, 12);
            g2.setClip(clip);
            if (PROMO_IMAGE != null) {
                drawCover(g2, PROMO_IMAGE, 0, 0, w, h);
            } else {
                g2.setColor(DARK);
                g2.fillRect(0, 0, w, h);
            }
            g2.setPaint(new LinearGradientPaint(0, 0, 0, h,
                    new float[]{0f, 0.58f, 1f},
                    new Color[]{new Color(0, 0, 0, 30), new Color(0, 0, 0, 50), new Color(0, 0, 0, 235)}));
            g2.fillRect(0, 0, w, h);
            g2.setClip(null);
            g2.setColor(new Color(232, 32, 32, 105));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
            g2.setColor(Color.WHITE);
            drawCentered(g2, "GEAR UP.", w / 2, h - 68);
            g2.setColor(RED);
            drawCentered(g2, "PERFORM MORE.", w / 2, h - 42);
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(w / 2 - 24, h - 20, w / 2 + 24, h - 20);
            g2.dispose();
        }
    }

    private class NavButton extends JButton {
        private final boolean selected;
        private final Runnable action;

        NavButton(String text, boolean selected, Runnable action) {
            super(text);
            this.selected = selected;
            this.action = action;
            setPreferredSize(new Dimension(210, 54));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setForeground(TEXT);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(new EmptyBorder(0, 52, 0, 12));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addActionListener(e -> {
                if (action != null) {
                    action.run();
                }
            });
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
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private String initials() {
        String first = user == null || user.getFirstName() == null || user.getFirstName().isBlank()
                ? "C" : user.getFirstName().substring(0, 1);
        String last = user == null || user.getLastName() == null || user.getLastName().isBlank()
                ? "" : user.getLastName().substring(0, 1);
        return (first + last).toUpperCase();
    }

    private JLabel sectionTitle(String text) {
        JLabel label = new JLabel(text);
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

    private static class ProductsRoot extends JPanel {
        ProductsRoot() {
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
            g2.setPaint(new LinearGradientPaint(0, 0, w, 0,
                    new float[]{0f, 0.70f, 1f},
                    new Color[]{new Color(0, 0, 0, 0), new Color(232, 32, 32, 0), new Color(232, 32, 32, 42)}));
            g2.fillRect(0, 0, w, h);
            g2.setColor(new Color(232, 32, 32, 18));
            for (int x = 250; x < w; x += 96) {
                g2.drawLine(x, 0, x + 115, h);
            }
            g2.dispose();
        }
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
                    new Color[]{new Color(255, 255, 255, 14), new Color(232, 32, 32, 13)}));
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
                    repaint();
                    if (getParent() != null) {
                        getParent().repaint();
                    }
                }

                @Override
                public void focusLost(FocusEvent e) {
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

    private static void paintButtonText(Graphics2D g2, JButton button) {
        g2.setFont(button.getFont());
        g2.setColor(button.getForeground());
        FontMetrics fm = g2.getFontMetrics();
        int x = (button.getWidth() - fm.stringWidth(button.getText())) / 2;
        int y = (button.getHeight() - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(button.getText(), x, y);
    }

    private static class ProductTableRenderer extends DefaultTableCellRenderer {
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
            if (column == 4) {
                label.setForeground(HOT_RED);
                label.setFont(new Font("Segoe UI", Font.BOLD, 12));
            }
            if (column == 5) {
                String text = String.valueOf(value);
                label.setForeground(text.contains("Low") ? new Color(255, 150, 43)
                        : text.contains("Out") ? HOT_RED : GREEN);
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

    private static void drawCentered(Graphics2D g2, String text, int cx, int y) {
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, cx - fm.stringWidth(text) / 2, y);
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
        URL resource = CustomerProductsFrame.class.getResource("/adrenasport/assets/" + name);
        if (resource != null) {
            return new ImageIcon(resource).getImage();
        }
        File file = new File("src/adrenasport/assets/" + name);
        return file.exists() ? new ImageIcon(file.getAbsolutePath()).getImage() : null;
    }
}
