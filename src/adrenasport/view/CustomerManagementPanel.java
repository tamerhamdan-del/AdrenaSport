package adrenasport.view;

import adrenasport.dao.CustomerDAO;
import adrenasport.model.CustomerOrderRecord;
import adrenasport.model.CustomerRecord;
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
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.LinearGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class CustomerManagementPanel extends JPanel {

    private static final Color RED = new Color(232, 32, 32);
    private static final Color RED_HOT = new Color(255, 54, 72);
    private static final Color GREEN = new Color(35, 190, 75);
    private static final Color CARD = new Color(18, 18, 18, 226);
    private static final Color FIELD = new Color(14, 16, 19);
    private static final Color FIELD_LINE = new Color(72, 74, 82);
    private static final Color TEXT = new Color(240, 240, 240);
    private static final Color MUTED = new Color(166, 168, 174);

    private final Runnable backAction;
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final List<CustomerRecord> currentCustomers = new ArrayList<>();

    private final JComboBox<String> searchTypeBox =
            new JComboBox<>(new String[]{"Customer ID", "Name", "Email", "Phone"});
    private final PlaceholderField searchField = new PlaceholderField("Enter customer value...");
    private final JComboBox<String> sortFieldBox =
            new JComboBox<>(new String[]{"Customer ID", "First Name", "Last Name", "Email", "Orders", "Total Spent", "Registered Date"});
    private final JComboBox<String> sortOrderBox =
            new JComboBox<>(new String[]{"Descending", "Ascending"});

    private JLabel totalCustomersLabel;
    private JLabel activeCustomersLabel;
    private JLabel inactiveCustomersLabel;
    private JLabel totalOrdersLabel;
    private JLabel selectedIdLabel;
    private JLabel selectedNameLabel;
    private JLabel selectedEmailLabel;
    private JLabel blockCustomerIdLabel;
    private JLabel blockCustomerNameLabel;
    private JLabel blockOrderCountLabel;
    private JLabel ordersCustomerIdLabel;
    private JLabel ordersCustomerNameLabel;
    private JLabel ordersTotalLabel;
    private JLabel ordersSpentLabel;
    private JTextArea ordersArea;

    public CustomerManagementPanel(Runnable backAction) {
        this.backAction = backAction;
        setOpaque(false);
        setLayout(new BorderLayout(0, 12));
        setBorder(new EmptyBorder(26, 24, 26, 30));

        tableModel = new DefaultTableModel(
                new Object[]{"Cust ID", "First Name", "Last Name", "Email", "Phone",
                    "Orders", "Total Spent (USD)", "Status", "Registered Date"},
                0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        buildUI();
        loadCustomers();
    }

    private void buildUI() {
        add(createHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(createSearchSortPanel(), BorderLayout.NORTH);

        JPanel lower = new JPanel(new BorderLayout(0, 10));
        lower.setOpaque(false);
        lower.add(createTablePanel(), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.setOpaque(false);
        bottom.add(createActionBar(), BorderLayout.NORTH);
        bottom.add(createDetailsPanel(), BorderLayout.CENTER);
        lower.add(bottom, BorderLayout.SOUTH);

        body.add(lower, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(18, 0));
        header.setOpaque(false);
        header.setPreferredSize(new Dimension(900, 126));

        HeaderTitlePanel titlePanel = new HeaderTitlePanel();
        titlePanel.setLayout(new BorderLayout(0, 8));
        titlePanel.setBorder(new EmptyBorder(20, 26, 18, 22));
        titlePanel.setPreferredSize(new Dimension(430, 126));

        JPanel titleWrap = new JPanel(new GridLayout(2, 1, 0, -2));
        titleWrap.setOpaque(false);
        JLabel title = new JLabel("CUSTOMER");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        JLabel titleRed = new JLabel("MANAGEMENT");
        titleRed.setForeground(RED_HOT);
        titleRed.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleWrap.add(title);
        titleWrap.add(titleRed);
        JLabel subtitle = new JLabel("Manage all customer information.");
        subtitle.setForeground(new Color(212, 214, 220));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titlePanel.add(titleWrap, BorderLayout.NORTH);
        titlePanel.add(subtitle, BorderLayout.CENTER);

        JPanel stats = new JPanel(new GridLayout(1, 2, 12, 0));
        stats.setOpaque(false);
        stats.add(createTotalCustomersCard());
        stats.add(createCustomerStatsCard());

        header.add(titlePanel, BorderLayout.CENTER);
        header.add(stats, BorderLayout.EAST);
        return header;
    }

    private JPanel createTotalCustomersCard() {
        GlassPanel card = new GlassPanel(16);
        card.setLayout(new BorderLayout(14, 0));
        card.setPreferredSize(new Dimension(270, 104));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        IconPanel icon = new IconPanel("customers");
        card.add(icon, BorderLayout.WEST);

        JPanel text = new JPanel(new GridLayout(3, 1, 0, 0));
        text.setOpaque(false);
        JLabel top = new JLabel("TOTAL CUSTOMERS");
        top.setForeground(TEXT);
        top.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        totalCustomersLabel = new JLabel("0");
        totalCustomersLabel.setForeground(Color.WHITE);
        totalCustomersLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        JLabel bottom = new JLabel("Registered Customers");
        bottom.setForeground(MUTED);
        bottom.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        text.add(top);
        text.add(totalCustomersLabel);
        text.add(bottom);
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    private JPanel createCustomerStatsCard() {
        GlassPanel card = new GlassPanel(16);
        card.setLayout(new BorderLayout(14, 0));
        card.setPreferredSize(new Dimension(400, 104));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));
        card.add(new IconPanel("stats"), BorderLayout.WEST);

        JPanel text = new JPanel(new GridLayout(2, 1, 0, 6));
        text.setOpaque(false);
        JLabel title = new JLabel("CUSTOMER STATISTICS");
        title.setForeground(TEXT);
        title.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JPanel row = new JPanel(new GridLayout(1, 3, 16, 0));
        row.setOpaque(false);
        activeCustomersLabel = statLabel("Active", "0", GREEN);
        inactiveCustomersLabel = statLabel("Inactive", "0", MUTED);
        totalOrdersLabel = statLabel("Total Orders", "0", RED_HOT);
        row.add(activeCustomersLabel);
        row.add(inactiveCustomersLabel);
        row.add(totalOrdersLabel);

        text.add(title);
        text.add(row);
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    private JLabel statLabel(String title, String value, Color dot) {
        JLabel label = new JLabel("<html><span style='color:#a6a8ae'>" + title + "</span><br>"
                + "<span style='color:" + hex(dot) + "'>&#9679;</span> "
                + "<b style='color:#ffffff'>" + value + "</b></html>");
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        return label;
    }

    private JPanel createSearchSortPanel() {
        GlassPanel panel = new GlassPanel(16);
        panel.setLayout(new GridBagLayout());
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        panel.setPreferredSize(new Dimension(900, 98));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 24);

        JPanel search = new JPanel(new BorderLayout(10, 7));
        search.setOpaque(false);
        JLabel searchLabel = label("SEARCH BY :");
        searchLabel.setForeground(RED_HOT);
        search.add(searchLabel, BorderLayout.NORTH);
        JPanel searchRow = new JPanel(new GridBagLayout());
        searchRow.setOpaque(false);
        GridBagConstraints sc = new GridBagConstraints();
        sc.gridy = 0;
        sc.fill = GridBagConstraints.HORIZONTAL;
        sc.insets = new Insets(0, 0, 0, 10);
        sc.gridx = 0;
        sc.weightx = 0.34;
        searchRow.add(new ComboShell(searchTypeBox, 156, 40), sc);
        sc.gridx = 1;
        sc.weightx = 0.48;
        searchRow.add(new FieldShell(searchField, 220, 40), sc);
        JButton searchButton = new RedButton("SEARCH");
        searchButton.addActionListener(e -> loadCustomers());
        sc.gridx = 2;
        sc.weightx = 0.18;
        sc.insets = new Insets(0, 0, 0, 0);
        searchRow.add(searchButton, sc);
        search.add(searchRow, BorderLayout.CENTER);
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        panel.add(search, gbc);

        JPanel sort = new JPanel(new BorderLayout(10, 7));
        sort.setOpaque(false);
        JLabel sortLabel = label("SORT BY :");
        sortLabel.setForeground(RED_HOT);
        sort.add(sortLabel, BorderLayout.NORTH);
        JPanel sortRow = new JPanel(new GridBagLayout());
        sortRow.setOpaque(false);
        GridBagConstraints sr = new GridBagConstraints();
        sr.gridy = 0;
        sr.fill = GridBagConstraints.HORIZONTAL;
        sr.insets = new Insets(0, 0, 0, 10);
        sr.gridx = 0;
        sr.weightx = 0.4;
        sortRow.add(new ComboShell(sortFieldBox, 180, 40), sr);
        sr.gridx = 1;
        sr.weightx = 0.4;
        sortRow.add(new ComboShell(sortOrderBox, 180, 40), sr);
        JButton sortButton = new DarkButton("SORT");
        sortButton.addActionListener(e -> loadCustomers());
        sr.gridx = 2;
        sr.weightx = 0.2;
        sr.insets = new Insets(0, 0, 0, 0);
        sortRow.add(sortButton, sr);
        sort.add(sortRow, BorderLayout.CENTER);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 0, 0);
        panel.add(sort, gbc);
        return panel;
    }

    private JPanel createTablePanel() {
        GlassPanel panel = new GlassPanel(16);
        panel.setLayout(new BorderLayout());
        panel.setPreferredSize(new Dimension(900, 228));

        table.setRowHeight(32);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowGrid(true);
        table.setGridColor(new Color(42, 43, 47));
        table.setBackground(new Color(8, 9, 11));
        table.setForeground(new Color(220, 220, 224));
        table.setSelectionBackground(new Color(118, 18, 27));
        table.setSelectionForeground(Color.WHITE);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setDefaultRenderer(Object.class, new DarkTableRenderer());
        table.getColumnModel().getColumn(7).setCellRenderer(new StatusRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(70);
        table.getColumnModel().getColumn(1).setPreferredWidth(112);
        table.getColumnModel().getColumn(2).setPreferredWidth(112);
        table.getColumnModel().getColumn(3).setPreferredWidth(190);
        table.getColumnModel().getColumn(4).setPreferredWidth(125);
        table.getColumnModel().getColumn(5).setPreferredWidth(70);
        table.getColumnModel().getColumn(6).setPreferredWidth(135);
        table.getColumnModel().getColumn(7).setPreferredWidth(96);
        table.getColumnModel().getColumn(8).setPreferredWidth(126);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateSelectedInfo();
            }
        });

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

    private JPanel createActionBar() {
        GlassPanel panel = new GlassPanel(14);
        panel.setLayout(new GridBagLayout());
        panel.setBorder(new EmptyBorder(10, 12, 10, 12));
        panel.setPreferredSize(new Dimension(900, 66));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 12);
        gbc.weightx = 0.22;

        JButton refresh = new DarkButton("REFRESH");
        refresh.addActionListener(e -> loadCustomers());
        gbc.gridx = 0;
        panel.add(refresh, gbc);

        JButton remove = new DangerButton("REMOVE CUSTOMER");
        remove.addActionListener(e -> removeCustomer());
        gbc.gridx = 1;
        panel.add(remove, gbc);

        JButton view = new DarkButton("VIEW ORDERS");
        view.addActionListener(e -> viewOrders());
        gbc.gridx = 2;
        panel.add(view, gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.34;
        panel.add(new JPanel() {{ setOpaque(false); }}, gbc);

        JButton back = new DarkButton("BACK");
        back.addActionListener(e -> backAction.run());
        gbc.gridx = 4;
        gbc.weightx = 0.2;
        gbc.insets = new Insets(0, 0, 0, 0);
        panel.add(back, gbc);
        return panel;
    }

    private JPanel createDetailsPanel() {
        JPanel details = new JPanel(new GridBagLayout());
        details.setOpaque(false);
        details.setPreferredSize(new Dimension(900, 212));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1;
        gbc.insets = new Insets(0, 0, 0, 12);

        gbc.gridx = 0;
        gbc.weightx = 0.26;
        details.add(createDeletePreviewCard(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.26;
        details.add(createBlockedDeleteCard(), gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.48;
        gbc.insets = new Insets(0, 0, 0, 0);
        details.add(createOrdersCard(), gbc);
        return details;
    }

    private JPanel createDeletePreviewCard() {
        GlassPanel card = new GlassPanel(16);
        card.setLayout(new BorderLayout(10, 10));
        card.setBorder(new EmptyBorder(18, 18, 18, 18));

        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setOpaque(false);
        top.add(new AlertIconPanel("warn"), BorderLayout.WEST);
        JLabel title = new JLabel("<html><b>CONFIRM DELETE</b><br>"
                + "<span style='color:#a6a8ae'>Select a customer, then remove safely.</span></html>");
        title.setForeground(TEXT);
        title.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        top.add(title, BorderLayout.CENTER);
        card.add(top, BorderLayout.NORTH);

        JPanel data = new JPanel(new GridLayout(3, 1, 0, 4));
        data.setOpaque(false);
        data.setBorder(new EmptyBorder(6, 8, 6, 8));
        selectedIdLabel = infoLabel("Customer ID", "-");
        selectedNameLabel = infoLabel("Name", "-");
        selectedEmailLabel = infoLabel("Email", "-");
        data.add(selectedIdLabel);
        data.add(selectedNameLabel);
        data.add(selectedEmailLabel);
        card.add(data, BorderLayout.CENTER);

        JButton delete = new RedButton("DELETE");
        delete.addActionListener(e -> removeCustomer());
        card.add(delete, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createBlockedDeleteCard() {
        GlassPanel card = new GlassPanel(16);
        card.setLayout(new BorderLayout(10, 10));
        card.setBorder(new EmptyBorder(18, 18, 18, 18));

        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setOpaque(false);
        top.add(new AlertIconPanel("blocked"), BorderLayout.WEST);
        JLabel title = new JLabel("<html><b>CANNOT DELETE CUSTOMER</b><br>"
                + "<span style='color:#a6a8ae'>Customers with existing orders stay protected.</span></html>");
        title.setForeground(TEXT);
        title.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        top.add(title, BorderLayout.CENTER);
        card.add(top, BorderLayout.NORTH);

        JPanel data = new JPanel(new GridLayout(3, 1, 0, 4));
        data.setOpaque(false);
        data.setBorder(new EmptyBorder(6, 8, 6, 8));
        blockCustomerIdLabel = infoLabel("Customer ID", "-");
        blockCustomerNameLabel = infoLabel("Name", "-");
        blockOrderCountLabel = infoLabel("Total Orders", "-");
        data.add(blockCustomerIdLabel);
        data.add(blockCustomerNameLabel);
        data.add(blockOrderCountLabel);
        card.add(data, BorderLayout.CENTER);

        JButton ok = new DarkButton("OK");
        ok.addActionListener(e -> updateBlockedInfo(selectedCustomer()));
        card.add(ok, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createOrdersCard() {
        GlassPanel card = new GlassPanel(16);
        card.setLayout(new BorderLayout(10, 10));
        card.setBorder(new EmptyBorder(16, 16, 14, 16));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("CUSTOMER ORDERS");
        title.setForeground(TEXT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        header.add(title, BorderLayout.WEST);
        JButton close = new DarkButton("CLEAR");
        close.setPreferredSize(new Dimension(92, 34));
        close.addActionListener(e -> clearOrdersArea());
        header.add(close, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        JPanel meta = new JPanel(new GridLayout(2, 2, 10, 0));
        meta.setOpaque(false);
        ordersCustomerIdLabel = infoLabel("Customer ID", "-");
        ordersCustomerNameLabel = infoLabel("Customer Name", "-");
        ordersTotalLabel = infoLabel("Total Orders", "-");
        ordersSpentLabel = infoLabel("Total Spent (USD)", "-");
        meta.add(ordersCustomerIdLabel);
        meta.add(ordersCustomerNameLabel);
        meta.add(ordersTotalLabel);
        meta.add(ordersSpentLabel);

        ordersArea = new JTextArea();
        ordersArea.setEditable(false);
        ordersArea.setOpaque(false);
        ordersArea.setForeground(new Color(225, 226, 230));
        ordersArea.setCaretColor(RED_HOT);
        ordersArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        ordersArea.setText("Select a customer and click VIEW ORDERS.");
        JScrollPane scroll = new JScrollPane(ordersArea);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(232, 32, 32, 55)));
        scroll.getViewport().setOpaque(false);
        scroll.setOpaque(false);
        styleScrollBar(scroll.getVerticalScrollBar());

        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.setOpaque(false);
        center.add(meta, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);
        card.add(center, BorderLayout.CENTER);
        return card;
    }

    private JLabel infoLabel(String key, String value) {
        JLabel label = new JLabel("<html><span style='color:#cfd1d6'>" + key
                + "</span> &nbsp; : &nbsp; <b style='color:#ffffff'>" + value + "</b></html>");
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        return label;
    }

    private void loadCustomers() {
        currentCustomers.clear();
        currentCustomers.addAll(customerDAO.findCustomers(
                String.valueOf(searchTypeBox.getSelectedItem()),
                valueOf(searchField),
                String.valueOf(sortFieldBox.getSelectedItem()),
                String.valueOf(sortOrderBox.getSelectedItem())
        ));

        tableModel.setRowCount(0);
        for (CustomerRecord customer : currentCustomers) {
            tableModel.addRow(new Object[]{
                customer.getCustomerId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail(),
                customer.getPhone(),
                customer.getOrderCount(),
                money(customer.getTotalSpent()),
                customer.getStatus(),
                customer.getRegisteredDate()
            });
        }

        CustomerDAO.CustomerStats stats = customerDAO.getStats();
        totalCustomersLabel.setText(String.valueOf(stats.totalCustomers));
        activeCustomersLabel.setText(statHtml("Active", stats.activeCustomers, GREEN));
        inactiveCustomersLabel.setText(statHtml("Inactive", stats.inactiveCustomers, MUTED));
        totalOrdersLabel.setText(statHtml("Total Orders", stats.totalOrders, RED_HOT));

        if (!currentCustomers.isEmpty()) {
            table.setRowSelectionInterval(0, 0);
        } else {
            updateSelectedInfo();
            clearOrdersArea();
        }
    }

    private String statHtml(String title, int value, Color dot) {
        return "<html><span style='color:#a6a8ae'>" + title + "</span><br>"
                + "<span style='color:" + hex(dot) + "'>&#9679;</span> "
                + "<b style='color:#ffffff'>" + value + "</b></html>";
    }

    private CustomerRecord selectedCustomer() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentCustomers.size()) {
            return null;
        }
        return currentCustomers.get(table.convertRowIndexToModel(row));
    }

    private void updateSelectedInfo() {
        CustomerRecord customer = selectedCustomer();
        if (customer == null) {
            setInfo(selectedIdLabel, "Customer ID", "-");
            setInfo(selectedNameLabel, "Name", "-");
            setInfo(selectedEmailLabel, "Email", "-");
            updateBlockedInfo(null);
            return;
        }
        setInfo(selectedIdLabel, "Customer ID", String.valueOf(customer.getCustomerId()));
        setInfo(selectedNameLabel, "Name", customer.getFullName());
        setInfo(selectedEmailLabel, "Email", customer.getEmail());
        updateBlockedInfo(customer);
    }

    private void updateBlockedInfo(CustomerRecord customer) {
        if (customer == null) {
            setInfo(blockCustomerIdLabel, "Customer ID", "-");
            setInfo(blockCustomerNameLabel, "Name", "-");
            setInfo(blockOrderCountLabel, "Total Orders", "-");
            return;
        }
        setInfo(blockCustomerIdLabel, "Customer ID", String.valueOf(customer.getCustomerId()));
        setInfo(blockCustomerNameLabel, "Name", customer.getFullName());
        setInfo(blockOrderCountLabel, "Total Orders", String.valueOf(customer.getOrderCount()));
    }

    private void setInfo(JLabel label, String key, String value) {
        if (label != null) {
            label.setText("<html><span style='color:#cfd1d6'>" + key
                    + "</span> &nbsp; : &nbsp; <b style='color:#ffffff'>" + safe(value) + "</b></html>");
        }
    }

    private void removeCustomer() {
        CustomerRecord customer = selectedCustomer();
        if (customer == null) {
            JOptionPane.showMessageDialog(this, "Please select a customer first.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to remove customer " + customer.getFullName() + "?",
                "Remove Customer",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        if (customerDAO.hasOrders(customer.getCustomerId())) {
            updateBlockedInfo(customer);
            JOptionPane.showMessageDialog(this,
                    "Cannot delete this customer because they have existing orders.",
                    "Customer Protected",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (customerDAO.removeCustomer(customer.getCustomerId())) {
            JOptionPane.showMessageDialog(this, "Customer removed successfully.");
            loadCustomers();
        } else {
            JOptionPane.showMessageDialog(this, "Could not remove customer.");
        }
    }

    private void viewOrders() {
        CustomerRecord customer = selectedCustomer();
        if (customer == null) {
            JOptionPane.showMessageDialog(this, "Please select a customer first.");
            return;
        }

        List<CustomerOrderRecord> orders = customerDAO.findOrdersForCustomer(customer.getCustomerId());
        setInfo(ordersCustomerIdLabel, "Customer ID", String.valueOf(customer.getCustomerId()));
        setInfo(ordersCustomerNameLabel, "Customer Name", customer.getFullName());
        setInfo(ordersTotalLabel, "Total Orders", String.valueOf(orders.size()));
        setInfo(ordersSpentLabel, "Total Spent (USD)", money(customer.getTotalSpent()));

        if (orders.isEmpty()) {
            ordersArea.setText("No orders found for " + customer.getFullName() + ".");
            return;
        }

        StringBuilder out = new StringBuilder();
        out.append(String.format("%-10s %-12s %-24s %5s %10s %10s %s%n",
                "Order ID", "Date", "Product", "Qty", "Price", "Total", "Status"));
        out.append("--------------------------------------------------------------------------------\n");
        for (CustomerOrderRecord order : orders) {
            out.append(String.format("%-10s %-12s %-24s %5d %10s %10s %s%n",
                    "ORD" + order.getOrderId(),
                    order.getOrderDate(),
                    limit(order.getProductName(), 24),
                    order.getQuantity(),
                    money(order.getPrice()),
                    money(order.getTotal()),
                    order.getStatus()));
        }
        ordersArea.setText(out.toString());
        ordersArea.setCaretPosition(0);
    }

    private void clearOrdersArea() {
        if (ordersArea != null) {
            ordersArea.setText("Select a customer and click VIEW ORDERS.");
        }
        setInfo(ordersCustomerIdLabel, "Customer ID", "-");
        setInfo(ordersCustomerNameLabel, "Customer Name", "-");
        setInfo(ordersTotalLabel, "Total Orders", "-");
        setInfo(ordersSpentLabel, "Total Spent (USD)", "-");
    }

    private String valueOf(JTextField field) {
        return field.getText() == null ? "" : field.getText().trim();
    }

    private String safe(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    private String money(double value) {
        return String.format("%.2f", value);
    }

    private String limit(String value, int max) {
        if (value == null) {
            return "";
        }
        return value.length() <= max ? value : value.substring(0, max - 3) + "...";
    }

    private String hex(Color color) {
        return String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
    }

    private JLabel label(String text) {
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

    private static class HeaderTitlePanel extends JPanel {
        HeaderTitlePanel() {
            setOpaque(false);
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
            g2.setPaint(new LinearGradientPaint(w - 260, 0, w, h,
                    new float[]{0f, 1f},
                    new Color[]{new Color(232, 32, 32, 0), new Color(232, 32, 32, 32)}));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 16, 16);
            g2.dispose();
            super.paintComponent(g);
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
            Shape shape = new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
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
            setMinimumSize(new Dimension(width, height));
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
            Component c = super.getTableCellRendererComponent(table, value, selected, hasFocus, row, column);
            c.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            if (!selected) {
                c.setBackground(row % 2 == 0 ? new Color(9, 10, 12) : new Color(12, 13, 16));
                c.setForeground(new Color(220, 220, 224));
            }
            setBorder(new EmptyBorder(0, 10, 0, 8));
            setHorizontalAlignment(column == 0 || column == 5 || column == 6 ? SwingConstants.CENTER : SwingConstants.LEFT);
            return c;
        }
    }

    private static class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, selected, hasFocus, row, column);
            label.setBackground(new Color(23, 24, 27));
            label.setForeground(RED_HOT);
            label.setFont(new Font("Segoe UI", Font.BOLD, 12));
            label.setBorder(new EmptyBorder(0, 10, 0, 8));
            return label;
        }
    }

    private static class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, selected, hasFocus, row, column);
            String status = value == null ? "" : String.valueOf(value);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setFont(new Font("Segoe UI", Font.BOLD, 11));
            label.setBorder(new EmptyBorder(0, 8, 0, 8));
            label.setOpaque(true);
            if (selected) {
                label.setBackground(new Color(118, 18, 27));
                label.setForeground(Color.WHITE);
            } else if ("Active".equalsIgnoreCase(status)) {
                label.setBackground(new Color(24, 96, 42));
                label.setForeground(new Color(216, 255, 224));
            } else {
                label.setBackground(new Color(88, 88, 94));
                label.setForeground(new Color(230, 230, 235));
            }
            return label;
        }
    }

    private static class IconPanel extends JPanel {
        private final String type;

        IconPanel(String type) {
            this.type = type;
            setOpaque(false);
            setPreferredSize(new Dimension(48, 60));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            g2.setColor(RED);
            g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if ("stats".equals(type)) {
                g2.fillRoundRect(10, 36, 6, 14, 2, 2);
                g2.fillRoundRect(22, 26, 6, 24, 2, 2);
                g2.fillRoundRect(34, 14, 6, 36, 2, 2);
            } else {
                g2.fillOval(8, 12, 16, 16);
                g2.fillOval(26, 12, 16, 16);
                g2.drawArc(1, 30, 30, 24, 20, 140);
                g2.drawArc(19, 30, 30, 24, 20, 140);
            }
            g2.dispose();
        }
    }

    private static class AlertIconPanel extends JPanel {
        private final String type;

        AlertIconPanel(String type) {
            this.type = type;
            setOpaque(false);
            setPreferredSize(new Dimension(58, 58));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int cx = getWidth() / 2;
            int cy = getHeight() / 2;
            g2.setColor(new Color(255, 54, 72, 36));
            g2.fillOval(4, 4, getWidth() - 8, getHeight() - 8);
            g2.setColor(RED_HOT);
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if ("blocked".equals(type)) {
                Path2D shield = new Path2D.Double();
                shield.moveTo(cx, 8);
                shield.lineTo(cx + 22, 18);
                shield.lineTo(cx + 18, 42);
                shield.lineTo(cx, 54);
                shield.lineTo(cx - 18, 42);
                shield.lineTo(cx - 22, 18);
                shield.closePath();
                g2.draw(shield);
                g2.drawLine(cx - 8, cy - 7, cx + 8, cy + 9);
                g2.drawLine(cx + 8, cy - 7, cx - 8, cy + 9);
            } else {
                g2.drawOval(6, 6, getWidth() - 12, getHeight() - 12);
                g2.drawLine(cx, 17, cx, 35);
                g2.fillOval(cx - 2, 42, 4, 4);
            }
            g2.dispose();
        }
    }
}
