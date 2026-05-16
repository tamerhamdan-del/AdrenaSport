package adrenasport.view;

import adrenasport.dao.ProductDAO;
import adrenasport.model.ProductRecord;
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
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.JScrollBar;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class ProductManagementPanel extends JPanel {

    private static final Color RED = new Color(232, 32, 32);
    private static final Color RED_HOT = new Color(255, 54, 72);
    private static final Color CARD = new Color(18, 18, 18, 226);
    private static final Color CARD_DARK = new Color(10, 11, 13, 236);
    private static final Color FIELD = new Color(14, 16, 19);
    private static final Color FIELD_LINE = new Color(72, 74, 82);
    private static final Color TEXT = new Color(240, 240, 240);
    private static final Color MUTED = new Color(166, 168, 174);
    private static final Image PRODUCT_RUNNERS = loadImage("product-runners.png");
    private static final String LIST_PAGE = "LIST_PAGE";
    private static final String FORM_PAGE = "FORM_PAGE";

    private final Runnable backAction;
    private final ProductDAO productDAO = new ProductDAO();
    private final CardLayout pageLayout = new CardLayout();
    private final JPanel pages = new JPanel(pageLayout);
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final List<ProductRecord> currentProducts = new ArrayList<>();

    private final PlaceholderField searchField =
            new PlaceholderField("Search product by name, brand, category...");
    private final PlaceholderField productNameFilter =
            new PlaceholderField("Enter product name");
    private final PlaceholderField minPriceField =
            new PlaceholderField("Min Price");
    private final PlaceholderField maxPriceField =
            new PlaceholderField("Max Price");
    private final JComboBox<String> brandFilter =
            new JComboBox<>();
    private final JComboBox<String> categoryFilter =
            new JComboBox<>();
    private final JComboBox<String> sortByBox =
            new JComboBox<>(new String[]{"Product ID", "Product Name", "Price", "Brand", "Quantity", "Category"});
    private final JComboBox<String> sortDirectionBox =
            new JComboBox<>(new String[]{"Ascending", "Descending"});

    private JLabel countLabel;

    public ProductManagementPanel(Runnable backAction) {
        this.backAction = backAction;
        setOpaque(false);
        setLayout(new BorderLayout(0, 12));
        setBorder(new EmptyBorder(26, 24, 26, 30));

        tableModel = new DefaultTableModel(
                new Object[]{"Product ID", "Product Name", "Price", "Brand", "Quantity", "Category", "Description"},
                0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        buildUI();
        reloadFilters();
        loadProducts();
    }

    private void buildUI() {
        pages.setOpaque(false);
        pages.add(createListPage(), LIST_PAGE);
        add(pages, BorderLayout.CENTER);
        pageLayout.show(pages, LIST_PAGE);
    }

    private JPanel createListPage() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        page.setOpaque(false);
        page.add(createHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(createSearchAndSort(), BorderLayout.NORTH);

        JPanel lower = new JPanel(new BorderLayout(0, 12));
        lower.setOpaque(false);

        JPanel topStack = new JPanel();
        topStack.setOpaque(false);
        topStack.setLayout(new BoxLayout(topStack, BoxLayout.Y_AXIS));
        topStack.add(createFilterPanel());
        topStack.add(Box.createVerticalStrut(12));
        topStack.add(createActionBar());

        lower.add(topStack, BorderLayout.NORTH);
        lower.add(createTablePanel(), BorderLayout.CENTER);
        body.add(lower, BorderLayout.CENTER);
        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private JPanel createHeader() {
        HeaderPanel header = new HeaderPanel();
        header.setLayout(new BorderLayout(20, 0));
        header.setBorder(new EmptyBorder(20, 26, 20, 24));

        JPanel text = new JPanel(new BorderLayout(0, 5));
        text.setOpaque(false);

        JLabel title = new JLabel("<html><span style='color:white'>PRODUCT </span>"
                + "<span style='color:#e82020'>MANAGEMENT</span></html>");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));

        JLabel subtitle = new JLabel("Manage all products, categories, stock and inventory.");
        subtitle.setForeground(new Color(212, 214, 220));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        text.add(title, BorderLayout.NORTH);
        text.add(subtitle, BorderLayout.CENTER);
        header.add(text, BorderLayout.WEST);
        header.add(new RunnerStripePanel(), BorderLayout.EAST);
        return header;
    }

    private JPanel createSearchAndSort() {
        GlassPanel panel = new GlassPanel(16);
        panel.setLayout(new GridBagLayout());
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        panel.setPreferredSize(new Dimension(900, 98));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 14);

        JPanel search = new JPanel(new BorderLayout(10, 7));
        search.setOpaque(false);
        search.add(label("Search Product :"), BorderLayout.NORTH);

        JPanel searchRow = new JPanel(new BorderLayout(10, 0));
        searchRow.setOpaque(false);
        searchRow.add(new FieldShell(searchField, 360, 40), BorderLayout.CENTER);

        JButton searchButton = new RedButton("SEARCH");
        searchButton.setPreferredSize(new Dimension(118, 40));
        searchButton.addActionListener(e -> loadProducts());
        searchRow.add(searchButton, BorderLayout.EAST);
        search.add(searchRow, BorderLayout.CENTER);

        gbc.gridx = 0;
        gbc.weightx = 1.35;
        panel.add(search, gbc);

        JPanel sort = new JPanel(new BorderLayout(10, 7));
        sort.setOpaque(false);
        sort.add(label("Sort by :"), BorderLayout.NORTH);

        JPanel sortRow = new JPanel(new GridLayout(1, 3, 12, 0));
        sortRow.setOpaque(false);
        sortRow.add(new ComboShell(sortByBox, 170, 40));
        sortRow.add(new ComboShell(sortDirectionBox, 170, 40));

        JButton sortButton = new DarkButton("SORT");
        sortButton.addActionListener(e -> loadProducts());
        sortRow.add(sortButton);
        sort.add(sortRow, BorderLayout.CENTER);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 8, 0, 0);
        panel.add(sort, gbc);

        return panel;
    }

    private JPanel createFilterPanel() {
        GlassPanel panel = new GlassPanel(18);
        panel.setLayout(new BorderLayout(0, 12));
        panel.setBorder(new EmptyBorder(14, 16, 16, 16));
        panel.setPreferredSize(new Dimension(900, 126));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 126));
        panel.add(label("Filter by :"), BorderLayout.NORTH);

        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 12);

        addFilterField(row, gbc, 0, 1.0, "Product Name :", new FieldShell(productNameFilter, 190, 40));
        addFilterField(row, gbc, 1, 1.0, "Brand :", new ComboShell(brandFilter, 190, 40));
        addFilterField(row, gbc, 2, 1.0, "Category :", new ComboShell(categoryFilter, 190, 40));

        JPanel pricePanel = new JPanel(new BorderLayout(8, 6));
        pricePanel.setOpaque(false);
        pricePanel.add(labelPlain("Price Range :"), BorderLayout.NORTH);

        JPanel prices = new JPanel(new GridBagLayout());
        prices.setOpaque(false);
        GridBagConstraints pc = new GridBagConstraints();
        pc.gridy = 0;
        pc.insets = new Insets(0, 0, 0, 7);
        prices.add(new FieldShell(minPriceField, 88, 40), pc);
        pc.gridx = 1;
        JLabel to = new JLabel("to", SwingConstants.CENTER);
        to.setForeground(TEXT);
        to.setPreferredSize(new Dimension(20, 40));
        prices.add(to, pc);
        pc.gridx = 2;
        pc.insets = new Insets(0, 7, 0, 0);
        prices.add(new FieldShell(maxPriceField, 88, 40), pc);
        pricePanel.add(prices, BorderLayout.CENTER);

        gbc.gridx = 3;
        gbc.weightx = 0.9;
        row.add(pricePanel, gbc);

        JPanel apply = new JPanel(new BorderLayout(0, 6));
        apply.setOpaque(false);
        JLabel applyLabel = labelPlain("Apply :");
        applyLabel.setForeground(RED_HOT);
        apply.add(applyLabel, BorderLayout.NORTH);

        JButton applyButton = new RedButton("APPLY FILTER");
        applyButton.addActionListener(e -> loadProducts());
        apply.add(applyButton, BorderLayout.CENTER);

        gbc.gridx = 4;
        gbc.weightx = 0.75;
        gbc.insets = new Insets(0, 10, 0, 0);
        row.add(apply, gbc);

        panel.add(row, BorderLayout.CENTER);
        return panel;
    }

    private void addFilterField(JPanel row, GridBagConstraints gbc, int x, double weight,
                                String text, JComponent field) {
        JPanel wrapper = new JPanel(new BorderLayout(0, 6));
        wrapper.setOpaque(false);
        wrapper.add(labelPlain(text), BorderLayout.NORTH);
        wrapper.add(field, BorderLayout.CENTER);
        gbc.gridx = x;
        gbc.weightx = weight;
        row.add(wrapper, gbc);
    }

    private JPanel createActionBar() {
        JPanel row = new JPanel(new GridLayout(1, 6, 10, 0));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(900, 46));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        JButton add = new RedButton("+  ADD PRODUCT");
        add.addActionListener(e -> addProduct());
        row.add(add);

        JButton update = new DarkButton("UPDATE PRODUCT");
        update.addActionListener(e -> updateProduct());
        row.add(update);

        JButton delete = new DangerButton("DELETE PRODUCT");
        delete.addActionListener(e -> deleteProduct());
        row.add(delete);

        JButton deleteAll = new DangerButton("DELETE ALL PRODUCTS");
        deleteAll.addActionListener(e -> deleteAllProducts());
        row.add(deleteAll);

        JButton refresh = new DarkButton("REFRESH TABLE");
        refresh.addActionListener(e -> {
            reloadFilters();
            loadProducts();
        });
        row.add(refresh);

        JButton back = new DarkButton("BACK");
        back.addActionListener(e -> backAction.run());
        row.add(back);

        return row;
    }

    private JPanel createTablePanel() {
        GlassPanel panel = new GlassPanel(16);
        panel.setLayout(new BorderLayout());

        table.setRowHeight(30);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowGrid(true);
        table.setGridColor(new Color(42, 43, 47));
        table.setBackground(new Color(8, 9, 11));
        table.setForeground(new Color(220, 220, 224));
        table.setSelectionBackground(new Color(118, 18, 27));
        table.setSelectionForeground(Color.WHITE);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setDefaultRenderer(Object.class, new DarkTableRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(88);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(82);
        table.getColumnModel().getColumn(3).setPreferredWidth(120);
        table.getColumnModel().getColumn(4).setPreferredWidth(90);
        table.getColumnModel().getColumn(5).setPreferredWidth(120);
        table.getColumnModel().getColumn(6).setPreferredWidth(260);

        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(22, 23, 25));
        header.setForeground(RED_HOT);
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setPreferredSize(new Dimension(0, 40));
        header.setDefaultRenderer(new HeaderRenderer());

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(new Color(8, 9, 11));
        scrollPane.setColumnHeaderView(null);
        styleScrollBar(scrollPane.getVerticalScrollBar());
        styleScrollBar(scrollPane.getHorizontalScrollBar());

        JPanel tableWrap = new JPanel(new BorderLayout());
        tableWrap.setOpaque(false);
        tableWrap.add(header, BorderLayout.NORTH);
        tableWrap.add(scrollPane, BorderLayout.CENTER);
        panel.add(tableWrap, BorderLayout.CENTER);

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

        restoreComboSelection(brandFilter, selectedBrand);
        restoreComboSelection(categoryFilter, selectedCategory);
        styleCombo(brandFilter);
        styleCombo(categoryFilter);
        styleCombo(sortByBox);
        styleCombo(sortDirectionBox);
    }

    private void restoreComboSelection(JComboBox<String> combo, Object selected) {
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
        currentProducts.addAll(productDAO.findProducts(
                valueOf(searchField),
                valueOf(productNameFilter),
                String.valueOf(brandFilter.getSelectedItem()),
                String.valueOf(categoryFilter.getSelectedItem()),
                parseDouble(valueOf(minPriceField)),
                parseDouble(valueOf(maxPriceField)),
                String.valueOf(sortByBox.getSelectedItem()),
                String.valueOf(sortDirectionBox.getSelectedItem())
        ));

        tableModel.setRowCount(0);
        for (ProductRecord product : currentProducts) {
            tableModel.addRow(new Object[]{
                product.getProductId(),
                product.getProductName(),
                product.getPrice(),
                product.getBrand(),
                product.getQuantity(),
                product.getCategory(),
                product.getDescription()
            });
        }

        if (countLabel != null) {
            int total = currentProducts.size();
            countLabel.setText(total == 0
                    ? "Showing 0 entries"
                    : "Showing 1 to " + total + " of " + total + " entries");
        }
    }

    private String valueOf(JTextField field) {
        return field.getText() == null ? "" : field.getText().trim();
    }

    private Double parseDouble(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Double.valueOf(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private ProductRecord selectedProduct() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a product from the table.");
            return null;
        }
        return currentProducts.get(table.convertRowIndexToModel(row));
    }

    private void addProduct() {
        showProductForm(null);
    }

    private void updateProduct() {
        ProductRecord selected = selectedProduct();
        if (selected == null) {
            return;
        }
        showProductForm(selected);
    }

    private void deleteProduct() {
        ProductRecord selected = selectedProduct();
        if (selected == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete product: " + selected.getProductName() + "?",
                "Delete Product",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        if (productDAO.deleteProduct(selected.getProductId())) {
            reloadFilters();
            loadProducts();
            JOptionPane.showMessageDialog(this, "Product deleted successfully.");
        } else {
            JOptionPane.showMessageDialog(this, failureMessage("Could not delete product."));
        }
    }

    private void deleteAllProducts() {
        if (currentProducts.isEmpty()) {
            JOptionPane.showMessageDialog(this, "There are no products to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete ALL products from the system?",
                "Delete All Products",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        if (productDAO.deleteAllProducts()) {
            reloadFilters();
            loadProducts();
            JOptionPane.showMessageDialog(this, "All products deleted successfully.");
        } else {
            JOptionPane.showMessageDialog(this, failureMessage("Could not delete all products."));
        }
    }

    private String failureMessage(String fallback) {
        String error = productDAO.getLastErrorMessage();
        if (error == null || error.isBlank()) {
            return fallback;
        }
        return fallback + "\n\n" + error;
    }

    private void showProductForm(ProductRecord source) {
        ProductForm form = new ProductForm(source);
        form.saveButton.addActionListener(e -> {
            ProductRecord product = form.toProduct();
            if (product == null) {
                return;
            }

            boolean success;
            if (source == null) {
                success = productDAO.addProduct(product);
            } else {
                product.setProductId(source.getProductId());
                product.setVariantId(source.getVariantId());
                success = productDAO.updateProduct(product);
            }

            if (success) {
                clearFilters();
                reloadFilters();
                loadProducts();
                showProductList();
                JOptionPane.showMessageDialog(this,
                        source == null ? "Product added successfully." : "Product updated successfully.");
            } else {
                JOptionPane.showMessageDialog(this,
                        source == null ? "Could not add product." : "Could not update product.");
            }
        });
        form.cancelButton.addActionListener(e -> showProductList());

        JPanel formPage = createProductFormPage(form, source == null, source);
        removePage(FORM_PAGE);
        pages.add(formPage, FORM_PAGE);
        pageLayout.show(pages, FORM_PAGE);
    }

    private JPanel createProductFormPage(ProductForm form, boolean addMode, ProductRecord source) {
        JPanel page = new JPanel(new BorderLayout(0, 18));
        page.setName(FORM_PAGE);
        page.setOpaque(false);
        page.setBorder(new EmptyBorder(8, 24, 8, 24));

        HeaderPanel header = new HeaderPanel();
        header.setLayout(new BorderLayout(20, 0));
        header.setBorder(new EmptyBorder(20, 26, 20, 24));

        JPanel text = new JPanel(new BorderLayout(0, 5));
        text.setOpaque(false);
        JLabel title = new JLabel(addMode
                ? "<html><span style='color:white'>ADD </span><span style='color:#e82020'>PRODUCT</span></html>"
                : "<html><span style='color:white'>EDIT </span><span style='color:#e82020'>PRODUCT</span></html>");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        JLabel subtitle = new JLabel(addMode
                ? "Enter new product information and save it to the database."
                : "Update product #" + source.getProductId() + " information, then save changes.");
        subtitle.setForeground(new Color(212, 214, 220));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        text.add(title, BorderLayout.NORTH);
        text.add(subtitle, BorderLayout.CENTER);

        JButton back = new DarkButton("BACK TO PRODUCTS");
        back.setPreferredSize(new Dimension(180, 42));
        back.addActionListener(e -> showProductList());

        header.add(text, BorderLayout.WEST);
        header.add(back, BorderLayout.EAST);
        page.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        GlassPanel card = new GlassPanel(20);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(8, 10, 8, 10));
        card.setPreferredSize(new Dimension(560, 590));
        card.add(form, BorderLayout.CENTER);
        center.add(card);
        page.add(center, BorderLayout.CENTER);
        return page;
    }

    private void showProductList() {
        pageLayout.show(pages, LIST_PAGE);
    }

    private void clearFilters() {
        searchField.setText("");
        productNameFilter.setText("");
        minPriceField.setText("");
        maxPriceField.setText("");
        if (brandFilter.getItemCount() > 0) {
            brandFilter.setSelectedIndex(0);
        }
        if (categoryFilter.getItemCount() > 0) {
            categoryFilter.setSelectedIndex(0);
        }
    }

    private void removePage(String name) {
        for (Component component : pages.getComponents()) {
            if (name.equals(component.getName())) {
                pages.remove(component);
                break;
            }
        }
        pages.revalidate();
        pages.repaint();
    }

    private JLabel label(String text) {
        JLabel label = labelPlain(text);
        label.setBorder(new EmptyBorder(0, 0, 0, 6));
        return label;
    }

    private JLabel labelPlain(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return label;
    }

    private static Graphics2D quality(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g2;
    }

    private static void styleCombo(JComboBox<String> combo) {
        combo.setOpaque(false);
        combo.setBackground(FIELD);
        combo.setForeground(TEXT);
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        combo.setBorder(BorderFactory.createEmptyBorder());
        combo.setFocusable(false);
        combo.setMaximumRowCount(8);
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(javax.swing.JList<?> list, Object value,
                                                          int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                label.setBackground(isSelected ? new Color(72, 16, 22) : FIELD);
                label.setForeground(TEXT);
                label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                label.setBorder(new EmptyBorder(7, 10, 7, 10));
                return label;
            }
        });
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
                return createZeroButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createZeroButton();
            }

            private JButton createZeroButton() {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                button.setMinimumSize(new Dimension(0, 0));
                button.setMaximumSize(new Dimension(0, 0));
                return button;
            }
        });
    }

    private static class HeaderPanel extends JPanel {

        HeaderPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(900, 104));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(new Color(14, 15, 18, 202));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 16, 16);
            g2.setColor(new Color(232, 32, 32, 82));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 16, 16);
            g2.setPaint(new LinearGradientPaint(w - 360, 0, w, h,
                    new float[]{0f, 1f},
                    new Color[]{new Color(232, 32, 32, 0), new Color(232, 32, 32, 34)}));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class RunnerStripePanel extends JPanel {

        RunnerStripePanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(360, 80));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();

            g2.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < 7; i++) {
                int y = 12 + i * 10;
                int start = 14 + i * 12;
                int end = w - 96 - i * 6;
                g2.setColor(new Color(232, 32, 32, 18 + i * 5));
                g2.drawLine(start, y, Math.max(start + 26, end), y);
            }

            g2.setPaint(new LinearGradientPaint(w - 185, 0, w, h,
                    new float[]{0f, 1f},
                    new Color[]{new Color(232, 32, 32, 0), new Color(232, 32, 32, 44)}));
            g2.fillRoundRect(w - 190, 6, 178, h - 12, 18, 18);

            g2.setColor(new Color(232, 32, 32, 125));
            g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            drawRunner(g2, w - 112, 20, 0.82);
            g2.setColor(RED_HOT);
            drawRunner(g2, w - 58, 10, 0.96);
            g2.dispose();
        }

        private void drawRunner(Graphics2D g2, int x, int y, double scale) {
            Graphics2D c = (Graphics2D) g2.create();
            c.translate(x, y);
            c.scale(scale, scale);
            c.fillOval(26, 0, 10, 10);
            c.drawLine(24, 14, 8, 32);
            c.drawLine(24, 14, 46, 22);
            c.drawLine(16, 25, 0, 48);
            c.drawLine(30, 27, 58, 36);
            c.drawLine(15, 18, -10, 16);
            c.dispose();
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
                    new Color[]{new Color(255, 255, 255, 18), new Color(232, 32, 32, 12)}));
            g2.fill(shape);
            g2.setColor(new Color(232, 32, 32, 92));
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
            if (isFocusOwner() || hasFocusedChild(this)) {
                g2.setColor(new Color(232, 32, 32, 170));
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
            setCaretColor(RED_HOT);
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

            g2.setColor(new Color(232, 32, 32, hover ? 78 : 46));
            g2.fillRoundRect(4, 5, w - 8, h - 6, 10, 10);
            g2.setPaint(new LinearGradientPaint(0, 0, w, 0,
                    new float[]{0f, 1f},
                    hover
                            ? new Color[]{new Color(255, 48, 58), new Color(184, 12, 24)}
                            : new Color[]{new Color(208, 16, 29), new Color(118, 10, 17)}));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 8, 8);
            g2.setPaint(new LinearGradientPaint(0, 0, 0, h,
                    new float[]{0f, 0.5f, 1f},
                    new Color[]{new Color(255, 255, 255, 42), new Color(255, 255, 255, 4),
                        new Color(0, 0, 0, 38)}));
            g2.fillRoundRect(1, 1, w - 3, h - 3, 8, 8);
            g2.setColor(RED_HOT);
            g2.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);
            g2.setColor(new Color(255, 255, 255, 44));
            g2.drawLine(18, 7, w - 18, 7);
            paintText(g2);
            g2.dispose();
        }

        protected void paintText(Graphics2D g2) {
            FontMetrics fm = g2.getFontMetrics(getFont());
            int x = (getWidth() - fm.stringWidth(getText())) / 2;
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.setFont(getFont());
            g2.setColor(getForeground());
            g2.drawString(getText(), x, y);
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

            g2.setColor(new Color(232, 32, 32, hover ? 34 : 14));
            g2.fillRoundRect(4, 5, w - 8, h - 6, 9, 9);
            g2.setPaint(new LinearGradientPaint(0, 0, w, h,
                    new float[]{0f, 1f},
                    hover
                            ? new Color[]{new Color(45, 46, 52), new Color(20, 21, 25)}
                            : new Color[]{new Color(30, 31, 36), new Color(14, 15, 18)}));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 8, 8);
            g2.setColor(hover ? new Color(232, 32, 32, 130) : new Color(255, 255, 255, 28));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);
            g2.setColor(getForeground().equals(RED_HOT) ? RED_HOT : new Color(232, 32, 32, hover ? 150 : 78));
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(w / 2 - 17, h - 8, w / 2 + 17, h - 8);
            paintText(g2);
            g2.dispose();
        }
    }

    private static class DangerButton extends DarkButton {

        DangerButton(String text) {
            super(text);
            setForeground(RED_HOT);
        }
    }

    private static class DarkTableRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(
                    table, value, selected, hasFocus, row, column);
            c.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            if (!selected) {
                c.setBackground(row % 2 == 0 ? new Color(9, 10, 12) : new Color(12, 13, 16));
                c.setForeground(new Color(220, 220, 224));
            }
            setBorder(new EmptyBorder(0, 12, 0, 8));
            return c;
        }
    }

    private static class HeaderRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(
                    table, value, selected, hasFocus, row, column);
            label.setBackground(new Color(23, 24, 27));
            label.setForeground(RED_HOT);
            label.setFont(new Font("Segoe UI", Font.BOLD, 12));
            label.setBorder(new EmptyBorder(0, 12, 0, 8));
            return label;
        }
    }

    private static class ProductForm extends JPanel {

        private final PlaceholderField name = new PlaceholderField("Product name");
        private final PlaceholderField price = new PlaceholderField("Price");
        private final PlaceholderField brand = new PlaceholderField("Brand");
        private final PlaceholderField quantity = new PlaceholderField("Quantity");
        private final PlaceholderField category = new PlaceholderField("Category");
        private final PlaceholderField description = new PlaceholderField("Description");
        private final JButton saveButton = new RedButton("SAVE PRODUCT");
        private final JButton cancelButton = new DarkButton("CANCEL");

        ProductForm(ProductRecord product) {
            setLayout(new GridBagLayout());
            setBackground(new Color(8, 9, 12));
            setBorder(new EmptyBorder(24, 28, 24, 28));

            if (product != null) {
                name.setText(product.getProductName());
                price.setText(String.valueOf(product.getPrice()));
                brand.setText(product.getBrand());
                quantity.setText(String.valueOf(product.getQuantity()));
                category.setText(product.getCategory());
                description.setText(product.getDescription());
            }

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.weightx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;

            addTitle(product == null ? "ADD PRODUCT" : "UPDATE PRODUCT", gbc);
            addField("Product Name", name, gbc, 2);
            addField("Price", price, gbc, 4);
            addField("Brand", brand, gbc, 6);
            addField("Quantity", quantity, gbc, 8);
            addField("Category", category, gbc, 10);
            addField("Description", description, gbc, 12);

            JPanel actions = new JPanel(new GridLayout(1, 2, 12, 0));
            actions.setOpaque(false);
            actions.add(saveButton);
            actions.add(cancelButton);
            gbc.gridy = 14;
            gbc.insets = new Insets(10, 0, 0, 0);
            add(actions, gbc);
        }

        private void addTitle(String text, GridBagConstraints gbc) {
            JLabel title = new JLabel(text, SwingConstants.CENTER);
            title.setForeground(RED_HOT);
            title.setFont(new Font("Segoe UI", Font.BOLD, 22));
            gbc.gridy = 0;
            gbc.insets = new Insets(0, 0, 18, 0);
            add(title, gbc);
        }

        private void addField(String text, JComponent field, GridBagConstraints gbc, int row) {
            JLabel label = new JLabel(text);
            label.setForeground(TEXT);
            label.setFont(new Font("Segoe UI", Font.BOLD, 12));
            gbc.gridy = row;
            gbc.insets = new Insets(row == 2 ? 0 : 4, 0, 5, 0);
            add(label, gbc);
            gbc.gridy = row + 1;
            gbc.insets = new Insets(0, 0, 8, 0);
            add(new FieldShell(field, 430, 40), gbc);
        }

        ProductRecord toProduct() {
            if (name.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Product name is required.");
                return null;
            }

            try {
                ProductRecord product = new ProductRecord();
                product.setProductName(name.getText().trim());
                product.setPrice(Double.parseDouble(price.getText().trim()));
                product.setBrand(brand.getText().trim());
                product.setQuantity(Integer.parseInt(quantity.getText().trim()));
                product.setCategory(category.getText().trim());
                product.setDescription(description.getText().trim());
                return product;
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Price and quantity must be valid numbers.");
                return null;
            }
        }
    }

    private static Image loadImage(String name) {
        URL resource = ProductManagementPanel.class.getResource("/adrenasport/assets/" + name);
        if (resource != null) {
            return new ImageIcon(resource).getImage();
        }

        File file = new File("src/adrenasport/assets/" + name);
        return file.exists() ? new ImageIcon(file.getAbsolutePath()).getImage() : null;
    }

    private static void drawContain(Graphics2D g2, Image image, int x, int y, int w, int h) {
        int iw = image.getWidth(null);
        int ih = image.getHeight(null);
        if (iw <= 0 || ih <= 0) {
            return;
        }

        double scale = Math.min((double) w / iw, (double) h / ih);
        int sw = (int) Math.round(iw * scale);
        int sh = (int) Math.round(ih * scale);
        int sx = x + w - sw;
        int sy = y + (h - sh) / 2;
        g2.drawImage(image, sx, sy, sw, sh, null);
    }
}
