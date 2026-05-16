package adrenasport.view;

import adrenasport.dao.OrderDAO;
import adrenasport.model.OrderItemRecord;
import adrenasport.model.OrderRecord;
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
import java.awt.Rectangle;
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
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class OrderManagementPanel extends JPanel {

    private static final Color RED = new Color(232, 32, 32);
    private static final Color RED_HOT = new Color(255, 54, 72);
    private static final Color GREEN = new Color(35, 220, 95);
    private static final Color GOLD = new Color(238, 168, 34);
    private static final Color BLUE = new Color(52, 140, 220);
    private static final Color CARD = new Color(18, 18, 18, 226);
    private static final Color FIELD = new Color(14, 16, 19);
    private static final Color FIELD_LINE = new Color(72, 74, 82);
    private static final Color TEXT = new Color(240, 240, 240);
    private static final Color MUTED = new Color(166, 168, 174);

    private final Runnable backAction;
    private final OrderDAO orderDAO = new OrderDAO();
    private final DefaultTableModel orderModel;
    private final DefaultTableModel detailModel;
    private final JTable orderTable;
    private final JTable detailTable;
    private final List<OrderRecord> currentOrders = new ArrayList<>();
    private final List<OrderItemRecord> currentItems = new ArrayList<>();

    private final JComboBox<String> searchTypeBox =
            new JComboBox<>(new String[]{"Order ID", "Customer ID", "Customer Name"});
    private final PlaceholderField searchField = new PlaceholderField("Enter order id...");
    private final JComboBox<String> sortFieldBox =
            new JComboBox<>(new String[]{"Order Date", "Order ID", "Customer Name", "Total Price", "Status", "Items"});
    private final JComboBox<String> sortOrderBox =
            new JComboBox<>(new String[]{"Descending", "Ascending"});
    private final JComboBox<String> statusFilterBox =
            new JComboBox<>(new String[]{"All Status", "Paid", "In Preparation", "Canceled", "Pending", "Completed", "Cancelled"});
    private final PlaceholderField fromDateField = new PlaceholderField("YYYY-MM-DD");
    private final PlaceholderField toDateField = new PlaceholderField("YYYY-MM-DD");

    private final JComboBox<String> detailSearchTypeBox =
            new JComboBox<>(new String[]{"Product", "Order ID"});
    private final PlaceholderField detailSearchField = new PlaceholderField("Enter product name...");
    private final JComboBox<String> detailSortBox =
            new JComboBox<>(new String[]{"Ascending", "Descending"});

    private JLabel selectedOrderIdLabel;
    private JLabel selectedCustomerLabel;
    private JLabel selectedDateLabel;
    private JLabel detailTotalLabel;
    private int selectedDetailOrderId = -1;

    public OrderManagementPanel(Runnable backAction) {
        this.backAction = backAction;
        setOpaque(false);
        setLayout(new BorderLayout(0, 10));
        setBorder(new EmptyBorder(18, 18, 20, 24));

        orderModel = new DefaultTableModel(
                new Object[]{"Order ID", "Customer ID", "Customer Name", "Order Date",
                    "Status", "Total Price (USD)", "Payment Method", "Items", "Actions"},
                0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        detailModel = new DefaultTableModel(
                new Object[]{"Order Detail ID", "Product ID", "Product Name",
                    "Price (USD)", "Quantity", "Total Price (USD)"},
                0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        orderTable = new JTable(orderModel);
        detailTable = new JTable(detailModel);
        buildUI();
        loadOrders();
    }

    private void buildUI() {
        add(createHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setOpaque(false);

        JPanel top = new JPanel(new BorderLayout(0, 9));
        top.setOpaque(false);
        top.add(createSearchFilterPanel(), BorderLayout.NORTH);
        top.add(createActionBar(), BorderLayout.SOUTH);

        body.add(top, BorderLayout.NORTH);
        body.add(createOrdersTablePanel(), BorderLayout.CENTER);
        body.add(createDetailsPanel(), BorderLayout.SOUTH);

        add(body, BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        HeaderPanel header = new HeaderPanel();
        header.setLayout(new BorderLayout(18, 0));
        header.setBorder(new EmptyBorder(14, 20, 14, 22));
        header.setPreferredSize(new Dimension(900, 92));

        JPanel text = new JPanel(new BorderLayout(0, 5));
        text.setOpaque(false);

        JPanel titleRow = new JPanel(new FlowLayoutLeft(0, 0));
        titleRow.setOpaque(false);
        JLabel title = new JLabel("ORDER ");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        JLabel titleRed = new JLabel("MANAGEMENT");
        titleRed.setForeground(RED_HOT);
        titleRed.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleRow.add(title);
        titleRow.add(titleRed);

        JLabel subtitle = new JLabel("Manage, search and monitor all customer orders.");
        subtitle.setForeground(new Color(212, 214, 220));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        text.add(titleRow, BorderLayout.NORTH);
        text.add(subtitle, BorderLayout.CENTER);

        header.add(text, BorderLayout.WEST);
        header.add(new CartHeaderArt(), BorderLayout.EAST);
        return header;
    }

    private JPanel createSearchFilterPanel() {
        GlassPanel panel = new GlassPanel(16);
        panel.setLayout(new GridLayout(2, 1, 0, 8));
        panel.setBorder(new EmptyBorder(12, 14, 12, 14));
        panel.setPreferredSize(new Dimension(900, 128));

        JPanel topRow = new JPanel(new GridBagLayout());
        topRow.setOpaque(false);
        JPanel bottomRow = new JPanel(new BorderLayout());
        bottomRow.setOpaque(false);

        JPanel search = labeledBlock("SEARCH BY :");
        JPanel searchRow = new JPanel(new GridBagLayout());
        searchRow.setOpaque(false);
        GridBagConstraints sc = new GridBagConstraints();
        sc.gridy = 0;
        sc.fill = GridBagConstraints.HORIZONTAL;
        sc.insets = new Insets(0, 0, 0, 10);
        sc.gridx = 0;
        sc.weightx = 0.26;
        searchRow.add(new ComboShell(searchTypeBox, 118, 38), sc);
        sc.gridx = 1;
        sc.weightx = 0.44;
        searchRow.add(new FieldShell(searchField, 170, 38), sc);
        sc.gridx = 2;
        sc.weightx = 0;
        searchRow.add(button("SEARCH", "search", RED_HOT), sc);
        search.add(searchRow, BorderLayout.CENTER);

        JPanel sort = labeledBlock("SORT BY :");
        JPanel sortRow = new JPanel(new GridBagLayout());
        sortRow.setOpaque(false);
        GridBagConstraints so = new GridBagConstraints();
        so.gridy = 0;
        so.fill = GridBagConstraints.HORIZONTAL;
        so.insets = new Insets(0, 0, 0, 10);
        so.gridx = 0;
        sortRow.add(new ComboShell(sortFieldBox, 118, 38), so);
        so.gridx = 1;
        sortRow.add(new ComboShell(sortOrderBox, 118, 38), so);
        so.gridx = 2;
        sortRow.add(button("SORT", "sort", Color.WHITE), so);
        sort.add(sortRow, BorderLayout.CENTER);

        JPanel filter = labeledBlock("FILTER BY STATUS / DATE :");
        JPanel filterRow = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));
        filterRow.setOpaque(false);
        filterRow.add(new ComboShell(statusFilterBox, 132, 38));
        filterRow.add(new FieldShell(fromDateField, 128, 38));
        filterRow.add(new FieldShell(toDateField, 128, 38));
        filterRow.add(button("APPLY FILTER", "filter", RED_HOT));
        filter.add(filterRow, BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weighty = 1;
        gbc.insets = new Insets(0, 0, 0, 22);
        gbc.gridx = 0;
        gbc.weightx = 0.52;
        topRow.add(search, gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.48;
        gbc.insets = new Insets(0, 0, 0, 0);
        topRow.add(sort, gbc);

        bottomRow.add(filter, BorderLayout.CENTER);

        panel.add(topRow);
        panel.add(bottomRow);

        return panel;
    }

    private JPanel labeledBlock(String title) {
        JPanel block = new JPanel(new BorderLayout(0, 7));
        block.setOpaque(false);
        JLabel label = label(title);
        label.setForeground(RED_HOT);
        block.add(label, BorderLayout.NORTH);
        return block;
    }

    private JPanel createActionBar() {
        JPanel bar = new JPanel(new GridLayout(1, 5, 10, 0));
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(900, 44));
        bar.add(actionButton("VIEW ORDER DETAILS", "view", new Color(255, 112, 112), this::viewOrderDetails));
        bar.add(actionButton("DELETE ORDER", "delete", RED_HOT, this::deleteOrder));
        bar.add(actionButton("UPDATE STATUS", "refresh", GREEN, this::updateStatus));
        bar.add(actionButton("REFRESH", "refresh", Color.WHITE, this::refreshOrders));
        bar.add(actionButton("BACK", "back", Color.WHITE, this::goBack));
        return bar;
    }

    private JPanel createOrdersTablePanel() {
        GlassPanel panel = new GlassPanel(14);
        panel.setLayout(new BorderLayout());
        panel.setBorder(new EmptyBorder(0, 0, 8, 0));
        panel.setPreferredSize(new Dimension(900, 275));

        styleTable(orderTable);
        orderTable.getColumnModel().getColumn(4).setCellRenderer(new StatusRenderer());
        orderTable.getColumnModel().getColumn(8).setCellRenderer(new ActionTextRenderer());
        orderTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && orderTable.getSelectedRow() >= 0) {
                showSelectedOrderSummary();
            }
        });

        panel.add(scroll(orderTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createDetailsPanel() {
        GlassPanel panel = new GlassPanel(16);
        panel.setLayout(new BorderLayout(12, 8));
        panel.setBorder(new EmptyBorder(12, 14, 12, 14));
        panel.setPreferredSize(new Dimension(900, 292));

        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);
        header.add(createDetailsTitle(), BorderLayout.WEST);
        header.add(createOrderMeta(), BorderLayout.CENTER);
        panel.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(12, 8));
        center.setOpaque(false);
        center.add(createDetailControls(), BorderLayout.NORTH);
        center.add(createDetailsTablePanel(), BorderLayout.CENTER);

        panel.add(center, BorderLayout.CENTER);
        panel.add(createDetailSideActions(), BorderLayout.EAST);
        return panel;
    }

    private JPanel createDetailsTitle() {
        JPanel title = new JPanel(new FlowLayoutLeft(0, 0));
        title.setOpaque(false);
        title.setPreferredSize(new Dimension(250, 54));
        IconMini icon = new IconMini("box", RED_HOT);
        title.add(icon);
        JLabel white = new JLabel("ORDER ");
        white.setForeground(Color.WHITE);
        white.setFont(new Font("Segoe UI", Font.BOLD, 21));
        JLabel red = new JLabel("DETAILS");
        red.setForeground(RED_HOT);
        red.setFont(new Font("Segoe UI", Font.BOLD, 21));
        title.add(white);
        title.add(red);
        return title;
    }

    private JPanel createOrderMeta() {
        JPanel meta = new JPanel(new GridLayout(2, 3, 18, 4));
        meta.setOpaque(false);
        selectedOrderIdLabel = metaLabel("Order ID", "-");
        selectedCustomerLabel = metaLabel("Customer", "-");
        selectedDateLabel = metaLabel("Order Date", "-");
        meta.add(selectedOrderIdLabel);
        meta.add(selectedCustomerLabel);
        meta.add(selectedDateLabel);
        meta.add(new JLabel());
        meta.add(new JLabel());
        meta.add(new JLabel());
        return meta;
    }

    private JLabel metaLabel(String key, String value) {
        JLabel label = new JLabel(key + " :  " + value);
        label.setForeground(TEXT);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        return label;
    }

    private JPanel createDetailControls() {
        JPanel controls = new JPanel(new BorderLayout(18, 0));
        controls.setOpaque(false);
        controls.setPreferredSize(new Dimension(700, 42));

        JPanel search = new JPanel(new GridBagLayout());
        search.setOpaque(false);
        GridBagConstraints sc = new GridBagConstraints();
        sc.gridy = 0;
        sc.fill = GridBagConstraints.HORIZONTAL;
        sc.insets = new Insets(0, 0, 0, 8);
        sc.gridx = 0;
        search.add(new ComboShell(detailSearchTypeBox, 104, 36), sc);
        sc.gridx = 1;
        sc.weightx = 1;
        search.add(new FieldShell(detailSearchField, 170, 36), sc);
        sc.gridx = 2;
        sc.weightx = 0;
        search.add(button("SEARCH", "search", RED_HOT), sc);

        JPanel sort = new JPanel(new GridBagLayout());
        sort.setOpaque(false);
        GridBagConstraints so = new GridBagConstraints();
        so.gridy = 0;
        so.fill = GridBagConstraints.HORIZONTAL;
        so.insets = new Insets(0, 0, 0, 8);
        so.gridx = 0;
        sort.add(new ComboShell(new JComboBox<>(new String[]{"Price"}), 94, 36), so);
        so.gridx = 1;
        sort.add(new ComboShell(detailSortBox, 112, 36), so);
        so.gridx = 2;
        sort.add(button("SORT", "sort", Color.WHITE), so);
        so.gridx = 3;
        sort.add(button("REFRESH", "refresh", Color.WHITE), so);

        controls.add(search, BorderLayout.CENTER);
        controls.add(sort, BorderLayout.EAST);
        return controls;
    }

    private JPanel createDetailsTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        styleTable(detailTable);
        detailTable.setRowHeight(27);
        panel.add(scroll(detailTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createDetailSideActions() {
        SideActionsPanel side = new SideActionsPanel();
        side.setPreferredSize(new Dimension(250, 246));

        side.add(actionButton("EDIT PRICE", "price", GOLD, this::editPrice));
        side.add(actionButton("EDIT QUANTITY", "edit", BLUE, this::editQuantity));
        side.add(actionButton("REMOVE ITEM", "delete", RED_HOT, this::removeItem));

        TotalPanel total = new TotalPanel();
        total.setPreferredSize(new Dimension(250, 74));
        total.setLayout(new BorderLayout());
        total.setBorder(new EmptyBorder(12, 14, 12, 14));
        JLabel title = new JLabel("TOTAL PRICE");
        title.setForeground(TEXT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 12));
        detailTotalLabel = new JLabel("$ 0.00");
        detailTotalLabel.setForeground(RED_HOT);
        detailTotalLabel.setFont(new Font("Segoe UI", Font.BOLD, 21));
        JPanel text = new JPanel(new GridLayout(2, 1, 0, 0));
        text.setOpaque(false);
        text.add(title);
        text.add(detailTotalLabel);
        total.add(text, BorderLayout.CENTER);
        total.add(new IconMini("receipt", RED_HOT), BorderLayout.EAST);
        side.add(total);
        return side;
    }

    private void loadOrders() {
        currentOrders.clear();
        currentOrders.addAll(orderDAO.findOrders(
                selected(searchTypeBox),
                clean(searchField),
                selected(sortFieldBox),
                selected(sortOrderBox),
                selected(statusFilterBox),
                clean(fromDateField),
                clean(toDateField)
        ));

        orderModel.setRowCount(0);
        for (OrderRecord row : currentOrders) {
            orderModel.addRow(new Object[]{
                orderCode(row.getOrderId()),
                customerCode(row.getCustomerId()),
                row.getCustomerName(),
                row.getOrderDate(),
                normalizeStatus(row.getStatus()),
                money(row.getTotalPrice()),
                row.getPaymentMethod(),
                row.getItemCount(),
                "View   Edit   Delete"
            });
        }

        if (!currentOrders.isEmpty()) {
            orderTable.setRowSelectionInterval(0, 0);
            showOrderDetails(currentOrders.get(0));
        } else {
            clearDetails();
        }
    }

    private void loadOrderItems() {
        currentItems.clear();
        Integer orderId = selectedDetailOrderId > 0 ? selectedDetailOrderId : null;
        currentItems.addAll(orderDAO.findOrderItems(
                orderId,
                selected(detailSearchTypeBox),
                clean(detailSearchField),
                selected(detailSortBox)
        ));

        detailModel.setRowCount(0);
        double total = 0;
        for (OrderItemRecord row : currentItems) {
            total += row.getTotalPrice();
            detailModel.addRow(new Object[]{
                "OD" + row.getOrderItemId(),
                "P" + row.getProductId(),
                row.getProductName(),
                money(row.getPrice()),
                row.getQuantity(),
                money(row.getTotalPrice())
            });
        }
        detailTotalLabel.setText("$ " + money(total));
    }

    private void viewOrderDetails() {
        OrderRecord row = selectedOrder();
        if (row == null) {
            showWarning("Please select an order first.");
            return;
        }
        showOrderDetails(row);
    }

    private void showOrderDetails(OrderRecord row) {
        selectedDetailOrderId = row.getOrderId();
        selectedOrderIdLabel.setText("Order ID :  " + orderCode(row.getOrderId()));
        selectedCustomerLabel.setText("Customer :  " + safe(row.getCustomerName()));
        selectedDateLabel.setText("Order Date :  " + safe(row.getOrderDate()));
        loadOrderItems();
    }

    private void showSelectedOrderSummary() {
        OrderRecord row = selectedOrder();
        if (row != null) {
            showOrderDetails(row);
        }
    }

    private void deleteOrder() {
        OrderRecord row = selectedOrder();
        if (row == null) {
            showWarning("Please select an order before deleting.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete " + orderCode(row.getOrderId()) + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        if (orderDAO.deleteOrder(row.getOrderId())) {
            JOptionPane.showMessageDialog(this, "Order deleted successfully.");
            loadOrders();
        } else {
            showWarning("Order could not be deleted.");
        }
    }

    private void updateStatus() {
        OrderRecord row = selectedOrder();
        if (row == null) {
            showWarning("Please select an order before updating the status.");
            return;
        }

        String[] statuses = {"Paid", "In Preparation", "Canceled", "Pending", "Completed", "Cancelled"};
        String selected = (String) JOptionPane.showInputDialog(
                this,
                "Select new status for " + orderCode(row.getOrderId()) + ":",
                "Update Order Status",
                JOptionPane.PLAIN_MESSAGE,
                null,
                statuses,
                normalizeStatus(row.getStatus())
        );

        if (selected == null || selected.isBlank()) {
            return;
        }

        if (orderDAO.updateStatus(row.getOrderId(), selected)) {
            JOptionPane.showMessageDialog(this, "Order status updated to " + selected + ".");
            loadOrders();
        } else {
            showWarning("Order status could not be updated.");
        }
    }

    private void refreshOrders() {
        loadOrders();
    }

    private void editPrice() {
        OrderItemRecord row = selectedItem();
        if (row == null) {
            showWarning("Please select an order item first.");
            return;
        }

        String value = JOptionPane.showInputDialog(
                this,
                "Enter new price for " + row.getProductName() + ":",
                money(row.getPrice())
        );

        if (value == null) {
            return;
        }

        try {
            double price = Double.parseDouble(value.trim());
            if (price < 0) {
                showWarning("Price must be zero or more.");
                return;
            }
            if (orderDAO.updateItemPrice(row.getOrderItemId(), price)) {
                JOptionPane.showMessageDialog(this, "Item price updated successfully.");
                loadOrderItems();
                loadOrdersKeepSelection();
            } else {
                showWarning("Item price could not be updated.");
            }
        } catch (NumberFormatException ex) {
            showWarning("Please enter a valid price.");
        }
    }

    private void editQuantity() {
        OrderItemRecord row = selectedItem();
        if (row == null) {
            showWarning("Please select an order item first.");
            return;
        }

        String value = JOptionPane.showInputDialog(
                this,
                "Enter new quantity for " + row.getProductName() + ":",
                String.valueOf(row.getQuantity())
        );

        if (value == null) {
            return;
        }

        try {
            int quantity = Integer.parseInt(value.trim());
            if (quantity <= 0) {
                showWarning("Quantity must be greater than zero.");
                return;
            }
            if (orderDAO.updateItemQuantity(row.getOrderItemId(), quantity)) {
                JOptionPane.showMessageDialog(this, "Item quantity updated successfully.");
                loadOrderItems();
                loadOrdersKeepSelection();
            } else {
                showWarning("Item quantity could not be updated.");
            }
        } catch (NumberFormatException ex) {
            showWarning("Please enter a valid quantity.");
        }
    }

    private void removeItem() {
        OrderItemRecord row = selectedItem();
        if (row == null) {
            showWarning("Please select an order item first.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to remove " + row.getProductName() + " from this order?",
                "Confirm Remove Item",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        if (orderDAO.removeItem(row.getOrderItemId())) {
            JOptionPane.showMessageDialog(this, "Order item removed successfully.");
            loadOrderItems();
            loadOrdersKeepSelection();
        } else {
            showWarning("Order item could not be removed.");
        }
    }

    private void loadOrdersKeepSelection() {
        int orderId = selectedDetailOrderId;
        currentOrders.clear();
        currentOrders.addAll(orderDAO.findOrders(
                selected(searchTypeBox),
                clean(searchField),
                selected(sortFieldBox),
                selected(sortOrderBox),
                selected(statusFilterBox),
                clean(fromDateField),
                clean(toDateField)
        ));

        orderModel.setRowCount(0);
        int selectedRow = -1;
        for (int i = 0; i < currentOrders.size(); i++) {
            OrderRecord row = currentOrders.get(i);
            if (row.getOrderId() == orderId) {
                selectedRow = i;
            }
            orderModel.addRow(new Object[]{
                orderCode(row.getOrderId()),
                customerCode(row.getCustomerId()),
                row.getCustomerName(),
                row.getOrderDate(),
                normalizeStatus(row.getStatus()),
                money(row.getTotalPrice()),
                row.getPaymentMethod(),
                row.getItemCount(),
                "View   Edit   Delete"
            });
        }

        if (selectedRow >= 0) {
            orderTable.setRowSelectionInterval(selectedRow, selectedRow);
        }
    }

    private void clearDetails() {
        selectedDetailOrderId = -1;
        selectedOrderIdLabel.setText("Order ID :  -");
        selectedCustomerLabel.setText("Customer :  -");
        selectedDateLabel.setText("Order Date :  -");
        detailModel.setRowCount(0);
        currentItems.clear();
        detailTotalLabel.setText("$ 0.00");
    }

    private void goBack() {
        if (backAction != null) {
            backAction.run();
        }
    }

    private OrderRecord selectedOrder() {
        int row = orderTable.getSelectedRow();
        if (row < 0 || row >= currentOrders.size()) {
            return null;
        }
        int modelRow = orderTable.convertRowIndexToModel(row);
        if (modelRow < 0 || modelRow >= currentOrders.size()) {
            return null;
        }
        return currentOrders.get(modelRow);
    }

    private OrderItemRecord selectedItem() {
        int row = detailTable.getSelectedRow();
        if (row < 0 || row >= currentItems.size()) {
            return null;
        }
        int modelRow = detailTable.convertRowIndexToModel(row);
        if (modelRow < 0 || modelRow >= currentItems.size()) {
            return null;
        }
        return currentItems.get(modelRow);
    }

    private JButton button(String text, String icon, Color accent) {
        JButton button = actionButton(text, icon, accent, null);
        button.setPreferredSize(new Dimension(text.length() > 8 ? 140 : 112, 38));
        button.addActionListener(e -> {
            if ("SEARCH".equals(text)) {
                loadOrders();
            } else if ("SORT".equals(text) && button.getParent() != null) {
                if (button.getParent().isAncestorOf(detailSortBox)) {
                    loadOrderItems();
                } else {
                    loadOrders();
                }
            } else if ("APPLY FILTER".equals(text)) {
                loadOrders();
            } else if ("REFRESH".equals(text)) {
                loadOrderItems();
            }
        });
        return button;
    }

    private JButton actionButton(String text, String icon, Color accent, Runnable action) {
        ActionButton button = new ActionButton(text, icon, accent);
        if (action != null) {
            button.addActionListener(e -> action.run());
        }
        return button;
    }

    private void styleTable(JTable table) {
        table.setOpaque(false);
        table.setFillsViewportHeight(true);
        table.setRowHeight(30);
        table.setShowGrid(true);
        table.setGridColor(new Color(255, 255, 255, 16));
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(new Color(118, 20, 20, 176));
        table.setSelectionForeground(Color.WHITE);
        table.setForeground(new Color(218, 220, 224));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setBorder(BorderFactory.createEmptyBorder());

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(10, 36));
        header.setDefaultRenderer(new HeaderRenderer());

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setOpaque(true);
                setBorder(new EmptyBorder(0, 12, 0, 8));
                setHorizontalAlignment(column == 2 ? SwingConstants.LEFT : SwingConstants.CENTER);
                setForeground(isSelected ? Color.WHITE : new Color(218, 220, 224));
                setBackground(isSelected
                        ? new Color(112, 24, 24, 176)
                        : (row % 2 == 0 ? new Color(10, 12, 14, 210) : new Color(14, 16, 18, 210)));
                return this;
            }
        };

        for (int i = 0; i < table.getColumnModel().getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
    }

    private JScrollPane scroll(JTable table) {
        JScrollPane pane = new JScrollPane(table);
        pane.setOpaque(false);
        pane.getViewport().setOpaque(false);
        pane.setColumnHeaderView(table.getTableHeader());
        pane.setBorder(BorderFactory.createEmptyBorder());
        pane.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        pane.getHorizontalScrollBar().setUI(new DarkScrollBarUI());
        return pane;
    }

    private JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        return label;
    }

    private String selected(JComboBox<String> box) {
        Object value = box.getSelectedItem();
        return value == null ? "" : value.toString();
    }

    private String clean(PlaceholderField field) {
        return field.isPlaceholderActive() ? "" : field.getText().trim();
    }

    private String orderCode(int id) {
        return "ORD" + (id >= 1000 ? id : id + 1000);
    }

    private String customerCode(int id) {
        return "CUST" + (id >= 1000 ? id : id + 1000);
    }

    private String money(double value) {
        return String.format("%.2f", value);
    }

    private String safe(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    private String normalizeStatus(String value) {
        if (value == null || value.isBlank()) {
            return "Pending";
        }
        if ("cancelled".equalsIgnoreCase(value)) {
            return "Canceled";
        }
        return value;
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "AdrenaSport", JOptionPane.WARNING_MESSAGE);
    }

    private static Graphics2D quality(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g2;
    }

    private static void drawString(Graphics2D g2, String text, int x, int y) {
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, x - fm.stringWidth(text) / 2, y);
    }

    private static String hex(Color color) {
        return String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
    }

    private static class HeaderPanel extends JPanel {
        HeaderPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(new Color(8, 9, 11, 228));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 18, 18);
            g2.setPaint(new LinearGradientPaint(0, 0, w, 0,
                    new float[]{0f, 0.58f, 1f},
                    new Color[]{new Color(232, 32, 32, 18),
                        new Color(232, 32, 32, 5),
                        new Color(232, 32, 32, 44)}));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 18, 18);
            g2.setColor(new Color(232, 32, 32, 82));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 18, 18);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class CartHeaderArt extends JPanel {
        CartHeaderArt() {
            setOpaque(false);
            setPreferredSize(new Dimension(320, 64));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();

            g2.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < 12; i++) {
                int y = 10 + i * 4;
                int len = 40 + i * 10;
                g2.setColor(new Color(232, 32, 32, Math.max(14, 120 - i * 8)));
                g2.drawLine(w - 50 - len, y, w - 84, y);
            }

            Graphics2D copy = (Graphics2D) g2.create();
            copy.translate(w - 72, h / 2 + 5);
            copy.setColor(RED_HOT);
            copy.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            copy.drawLine(-42, -26, -31, -26);
            copy.drawLine(-31, -26, -19, 14);
            copy.drawLine(-19, 14, 30, 14);
            copy.drawLine(-23, -10, 39, -10);
            copy.drawLine(39, -10, 27, 14);
            copy.drawLine(-5, -10, -5, 14);
            copy.drawLine(14, -10, 14, 14);
            copy.fillOval(-18, 22, 8, 8);
            copy.fillOval(24, 22, 8, 8);
            copy.dispose();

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
            int w = getWidth();
            int h = getHeight();
            g2.setPaint(new LinearGradientPaint(0, 0, 0, h,
                    new float[]{0f, 1f},
                    new Color[]{new Color(18, 19, 22, 230), new Color(8, 9, 11, 232)}));
            g2.fillRoundRect(0, 0, w - 1, h - 1, radius, radius);
            g2.setColor(new Color(232, 32, 32, 76));
            g2.drawRoundRect(0, 0, w - 1, h - 1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class SideActionsPanel extends JPanel {

        SideActionsPanel() {
            setOpaque(false);
            setLayout(null);
        }

        @Override
        public void doLayout() {
            int w = getWidth();
            int h = getHeight();
            int totalHeight = Math.min(74, Math.max(58, h / 3));
            int bottomGap = 0;
            int gap = 9;
            int buttonArea = Math.max(102, h - totalHeight - 18);
            int buttonHeight = Math.max(34, Math.min(40, (buttonArea - gap * 2) / 3));
            int y = 0;

            for (int i = 0; i < Math.min(3, getComponentCount()); i++) {
                getComponent(i).setBounds(0, y, w, buttonHeight);
                y += buttonHeight + gap;
            }

            if (getComponentCount() > 3) {
                getComponent(3).setBounds(0, h - totalHeight - bottomGap, w, totalHeight);
            }
        }
    }

    private static class TotalPanel extends JPanel {
        TotalPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(new Color(18, 18, 18, 235));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 10, 10);
            g2.setColor(new Color(232, 32, 32, 125));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class ActionButton extends JButton {
        private final String icon;
        private final Color accent;

        ActionButton(String text, String icon, Color accent) {
            super(text);
            this.icon = icon;
            this.accent = accent;
            setPreferredSize(new Dimension(140, 40));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(0, 36, 0, 10));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();
            boolean hover = getModel().isRollover();
            boolean strong = accent.getRed() > 220 && accent.getGreen() < 90;

            if (strong) {
                g2.setPaint(new LinearGradientPaint(0, 0, w, 0,
                        new float[]{0f, 1f},
                        new Color[]{new Color(153, 13, 24, hover ? 235 : 196),
                            new Color(35, 16, 18, hover ? 232 : 206)}));
            } else {
                g2.setPaint(new LinearGradientPaint(0, 0, w, h,
                        new float[]{0f, 1f},
                        new Color[]{new Color(24, 26, 30, hover ? 242 : 218),
                            new Color(11, 12, 15, hover ? 232 : 210)}));
            }
            g2.fillRoundRect(0, 0, w - 1, h - 1, 8, 8);
            g2.setColor(strong ? RED_HOT : new Color(255, 255, 255, 28));
            if (accent.equals(GREEN) || accent.equals(BLUE) || accent.equals(GOLD)) {
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), hover ? 210 : 130));
            }
            g2.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);
            drawTinyIcon(g2, icon, 24, h / 2, accent);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class FieldShell extends JPanel {
        FieldShell(JTextField field, int width, int height) {
            setOpaque(false);
            setLayout(new BorderLayout());
            setPreferredSize(new Dimension(width, height));
            setBorder(new EmptyBorder(0, 12, 0, 12));
            add(field, BorderLayout.CENTER);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();
            g2.setPaint(new LinearGradientPaint(0, 0, 0, h,
                    new float[]{0f, 1f},
                    new Color[]{new Color(18, 20, 23, 238), FIELD}));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 7, 7);
            g2.setColor(FIELD_LINE);
            g2.drawRoundRect(0, 0, w - 1, h - 1, 7, 7);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class ComboShell extends JPanel {
        ComboShell(JComboBox<String> combo, int width, int height) {
            setOpaque(false);
            setLayout(new BorderLayout());
            setPreferredSize(new Dimension(width, height));
            styleCombo(combo);
            add(combo, BorderLayout.CENTER);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();
            g2.setPaint(new LinearGradientPaint(0, 0, 0, h,
                    new float[]{0f, 1f},
                    new Color[]{new Color(18, 20, 23, 238), FIELD}));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 7, 7);
            g2.setColor(FIELD_LINE);
            g2.drawRoundRect(0, 0, w - 1, h - 1, 7, 7);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class PlaceholderField extends JTextField {
        private final String placeholder;
        private boolean placeholderActive = true;

        PlaceholderField(String placeholder) {
            this.placeholder = placeholder;
            setOpaque(false);
            setBorder(null);
            setFont(new Font("Segoe UI", Font.PLAIN, 12));
            setCaretColor(RED_HOT);
            setText(placeholder);
            setForeground(new Color(134, 138, 148));
            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    if (placeholderActive) {
                        setText("");
                        placeholderActive = false;
                        setForeground(TEXT);
                    }
                }

                @Override
                public void focusLost(FocusEvent e) {
                    if (getText().trim().isEmpty()) {
                        setText(placeholder);
                        placeholderActive = true;
                        setForeground(new Color(134, 138, 148));
                    }
                }
            });
        }

        @Override
        public void setText(String text) {
            super.setText(text);
            placeholderActive = placeholder.equals(text);
            setForeground(placeholderActive ? new Color(134, 138, 148) : TEXT);
        }

        boolean isPlaceholderActive() {
            return placeholderActive;
        }
    }

    private static void styleCombo(JComboBox<String> combo) {
        combo.setOpaque(true);
        combo.setBackground(FIELD);
        combo.setForeground(TEXT);
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        combo.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        combo.setFocusable(false);
        combo.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton button = new JButton("⌄");
                button.setBorder(BorderFactory.createEmptyBorder());
                button.setContentAreaFilled(false);
                button.setForeground(MUTED);
                return button;
            }

            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                Graphics2D g2 = quality(g);
                g2.setColor(FIELD);
                g2.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
                g2.dispose();
            }
        });
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(javax.swing.JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setOpaque(true);
                setBorder(new EmptyBorder(6, 8, 6, 8));
                setForeground(isSelected ? Color.WHITE : TEXT);
                setBackground(isSelected ? new Color(128, 24, 32) : FIELD);
                return this;
            }
        });
    }

    private static class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setOpaque(true);
            setBackground(new Color(19, 20, 23));
            setForeground(RED_HOT);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setHorizontalAlignment(SwingConstants.CENTER);
            setBorder(new EmptyBorder(0, 10, 0, 10));
            return this;
        }
    }

    private static class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String status = value == null ? "" : value.toString();
            Color color = statusColor(status);
            setHorizontalAlignment(SwingConstants.CENTER);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 11));
            setBorder(new EmptyBorder(4, 12, 4, 12));
            setBackground(isSelected ? new Color(112, 24, 24, 176)
                    : (row % 2 == 0 ? new Color(10, 12, 14, 210) : new Color(14, 16, 18, 210)));
            setText("<html><span style='background-color:" + hex(color) + ";"
                    + "padding:3px 9px;border-radius:7px;color:white'>" + status + "</span></html>");
            return this;
        }
    }

    private static Color statusColor(String status) {
        if ("Paid".equalsIgnoreCase(status) || "Completed".equalsIgnoreCase(status)) {
            return new Color(20, 120, 55);
        }
        if ("In Preparation".equalsIgnoreCase(status)) {
            return new Color(35, 95, 145);
        }
        if ("Canceled".equalsIgnoreCase(status) || "Cancelled".equalsIgnoreCase(status)) {
            return new Color(142, 28, 30);
        }
        return new Color(170, 96, 15);
    }

    private static class ActionTextRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.CENTER);
            setForeground(RED_HOT);
            setFont(new Font("Segoe UI", Font.BOLD, 11));
            setBackground(isSelected ? new Color(112, 24, 24, 176)
                    : (row % 2 == 0 ? new Color(10, 12, 14, 210) : new Color(14, 16, 18, 210)));
            setBorder(new EmptyBorder(0, 6, 0, 6));
            return this;
        }
    }

    private static class DarkScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(72, 28, 32);
            trackColor = new Color(10, 10, 12);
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

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            Graphics2D g2 = quality(g);
            g2.setColor(new Color(130, 32, 40, 170));
            g2.fillRoundRect(thumbBounds.x, thumbBounds.y, thumbBounds.width, thumbBounds.height, 8, 8);
            g2.dispose();
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
            g.setColor(new Color(10, 10, 12));
            g.fillRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height);
        }
    }

    private static class IconMini extends JPanel {
        private final String icon;
        private final Color color;

        IconMini(String icon, Color color) {
            this.icon = icon;
            this.color = color;
            setOpaque(false);
            setPreferredSize(new Dimension(46, 46));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            drawTinyIcon(g2, icon, getWidth() / 2, getHeight() / 2, color);
            g2.dispose();
        }
    }

    private static void drawTinyIcon(Graphics2D g2, String icon, int cx, int cy, Color color) {
        Graphics2D c = (Graphics2D) g2.create();
        c.translate(cx, cy);
        c.setColor(color);
        c.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (icon) {
            case "search" -> {
                c.drawOval(-9, -9, 15, 15);
                c.drawLine(2, 2, 11, 11);
            }
            case "delete" -> {
                c.drawRect(-8, -7, 16, 18);
                c.drawLine(-11, -10, 11, -10);
                c.drawLine(-4, -13, 4, -13);
                c.drawLine(-3, -3, -3, 7);
                c.drawLine(3, -3, 3, 7);
            }
            case "refresh" -> {
                c.drawArc(-11, -11, 22, 22, 40, 250);
                c.drawLine(8, -10, 12, -2);
                c.drawLine(8, -10, 0, -9);
            }
            case "filter" -> {
                Path2D p = new Path2D.Double();
                p.moveTo(-10, -10);
                p.lineTo(10, -10);
                p.lineTo(2, -1);
                p.lineTo(2, 9);
                p.lineTo(-3, 12);
                p.lineTo(-3, -1);
                p.closePath();
                c.draw(p);
            }
            case "sort" -> {
                c.drawLine(-7, -12, -7, 12);
                c.drawLine(-12, -7, -7, -12);
                c.drawLine(-2, -7, -7, -12);
                c.drawLine(7, -12, 7, 12);
                c.drawLine(2, 7, 7, 12);
                c.drawLine(12, 7, 7, 12);
            }
            case "view" -> {
                c.drawOval(-10, -7, 20, 14);
                c.fillOval(-3, -3, 6, 6);
            }
            case "edit" -> {
                c.drawRect(-11, -6, 15, 16);
                c.drawLine(-3, 8, 12, -7);
                c.drawLine(9, -10, 14, -5);
            }
            case "price" -> {
                c.drawRoundRect(-12, -10, 24, 20, 4, 4);
                c.drawLine(-6, -2, 6, -2);
                c.drawLine(0, -8, 0, 8);
            }
            case "back" -> {
                c.drawLine(-12, 0, 13, 0);
                c.drawLine(-12, 0, -2, -10);
                c.drawLine(-12, 0, -2, 10);
            }
            case "box" -> {
                Path2D p = new Path2D.Double();
                p.moveTo(0, -16);
                p.lineTo(15, -8);
                p.lineTo(15, 10);
                p.lineTo(0, 18);
                p.lineTo(-15, 10);
                p.lineTo(-15, -8);
                p.closePath();
                c.draw(p);
                c.drawLine(-15, -8, 0, 0);
                c.drawLine(15, -8, 0, 0);
                c.drawLine(0, 0, 0, 18);
            }
            case "receipt" -> {
                c.drawRoundRect(-13, -16, 26, 32, 4, 4);
                c.drawLine(-6, -6, 6, -6);
                c.drawLine(-6, 1, 6, 1);
                c.drawLine(-6, 8, 1, 8);
            }
            default -> c.drawOval(-10, -10, 20, 20);
        }
        c.dispose();
    }

    private static class FlowLayoutLeft extends java.awt.FlowLayout {
        FlowLayoutLeft(int hgap, int vgap) {
            super(java.awt.FlowLayout.LEFT, hgap, vgap);
        }
    }
}
