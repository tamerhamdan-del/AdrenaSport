package adrenasport.view;

import adrenasport.dao.PaymentDAO;
import adrenasport.model.PaymentRecord;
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
import java.awt.print.PrinterException;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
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
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class PaymentManagementPanel extends JPanel {

    private static final Color RED = new Color(232, 32, 32);
    private static final Color RED_HOT = new Color(255, 54, 72);
    private static final Color GREEN = new Color(35, 220, 95);
    private static final Color GOLD = new Color(238, 168, 34);
    private static final Color CARD = new Color(18, 18, 18, 226);
    private static final Color FIELD = new Color(14, 16, 19);
    private static final Color FIELD_LINE = new Color(72, 74, 82);
    private static final Color TEXT = new Color(240, 240, 240);
    private static final Color MUTED = new Color(166, 168, 174);

    private final Runnable backAction;
    private final PaymentDAO paymentDAO = new PaymentDAO();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final List<PaymentRecord> currentPayments = new ArrayList<>();

    private final PlaceholderField openingDateField = new PlaceholderField("yyyy-mm-dd");
    private final PlaceholderField searchField = new PlaceholderField("Enter id...");
    private final PlaceholderField fromDateField = new PlaceholderField("Date from");
    private final PlaceholderField toDateField = new PlaceholderField("Date to");
    private final JComboBox<String> searchTypeBox =
            new JComboBox<>(new String[]{"Order ID", "Payment ID"});
    private final JComboBox<String> sortFieldBox =
            new JComboBox<>(new String[]{"Amount", "Date", "Payment Method", "Status", "Payment ID", "Order ID"});
    private final JComboBox<String> sortOrderBox =
            new JComboBox<>(new String[]{"Ascending", "Descending"});

    private JLabel daysLabel;
    private JLabel hoursLabel;
    private JLabel minutesLabel;
    private JLabel secondsLabel;
    private JLabel openingStatusLabel;
    private JLabel noticeLabel;
    private Timer countdownTimer;
    private LocalDate openingDate;

    public PaymentManagementPanel(Runnable backAction) {
        this.backAction = backAction;
        setOpaque(false);
        setLayout(new BorderLayout(0, 12));
        setBorder(new EmptyBorder(26, 24, 26, 30));

        openingDate = paymentDAO.getOpeningDate();
        openingDateField.setText(openingDate.toString());
        fromDateField.setText(openingDate.minusDays(2).toString());
        toDateField.setText(openingDate.toString());

        tableModel = new DefaultTableModel(
                new Object[]{"Payment ID", "Method", "Amount (USD)", "Discount", "Final Amount (USD)",
                    "Status", "Payment Date", "Customer ID", "Order ID", "Invoice"},
                0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        buildUI();
        loadPayments();
        startCountdown();
    }

    private void buildUI() {
        add(createHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);

        JPanel controls = new JPanel();
        controls.setOpaque(false);
        controls.setLayout(new GridLayout(2, 1, 0, 10));
        controls.add(createSearchSortPanel());
        controls.add(createDateFilterPanel());
        body.add(controls, BorderLayout.NORTH);

        JPanel lower = new JPanel(new BorderLayout(0, 12));
        lower.setOpaque(false);
        lower.add(createActionBar(), BorderLayout.NORTH);
        lower.add(createTablePanel(), BorderLayout.CENTER);
        body.add(lower, BorderLayout.CENTER);

        add(body, BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        HeaderPanel header = new HeaderPanel();
        header.setLayout(new BorderLayout(20, 0));
        header.setBorder(new EmptyBorder(18, 20, 18, 20));
        header.setPreferredSize(new Dimension(900, 126));

        JPanel text = new JPanel(new BorderLayout(0, 5));
        text.setOpaque(false);
        text.setPreferredSize(new Dimension(250, 86));

        JPanel titleWrap = new JPanel(new GridLayout(2, 1, 0, -2));
        titleWrap.setOpaque(false);
        JLabel title = new JLabel("PAYMENT");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        JLabel titleRed = new JLabel("MANAGEMENT");
        titleRed.setForeground(RED_HOT);
        titleRed.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleWrap.add(title);
        titleWrap.add(titleRed);

        JLabel subtitle = new JLabel("Manage all payment transactions.");
        subtitle.setForeground(new Color(212, 214, 220));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        text.add(titleWrap, BorderLayout.NORTH);
        text.add(subtitle, BorderLayout.CENTER);

        header.add(text, BorderLayout.WEST);
        header.add(createCelebrationPanel(), BorderLayout.CENTER);
        header.add(new PaymentCardArtPanel(), BorderLayout.EAST);
        return header;
    }

    private JPanel createCelebrationPanel() {
        GlassPanel panel = new GlassPanel(14);
        panel.setLayout(new BorderLayout(10, 4));
        panel.setBorder(new EmptyBorder(10, 14, 10, 14));
        panel.setPreferredSize(new Dimension(590, 96));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("STORE OPENING CELEBRATION");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 12));
        openingStatusLabel = new JLabel("", SwingConstants.RIGHT);
        openingStatusLabel.setForeground(RED_HOT);
        openingStatusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        top.add(title, BorderLayout.WEST);
        top.add(openingStatusLabel, BorderLayout.EAST);
        panel.add(top, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 8);

        JPanel dateWrap = new JPanel(new BorderLayout(8, 0));
        dateWrap.setOpaque(false);
        JLabel dateLabel = new JLabel("Opening Date:");
        dateLabel.setForeground(new Color(220, 222, 226));
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        dateWrap.add(dateLabel, BorderLayout.WEST);
        dateWrap.add(new FieldShell(openingDateField, 112, 30), BorderLayout.CENTER);
        JButton setDate = new RedButton("SET DATE");
        setDate.setPreferredSize(new Dimension(82, 30));
        setDate.addActionListener(e -> updateOpeningDate());
        dateWrap.add(setDate, BorderLayout.EAST);

        gbc.gridx = 0;
        gbc.weightx = 0.72;
        center.add(dateWrap, gbc);

        JPanel countdown = new JPanel(new GridLayout(1, 4, 7, 0));
        countdown.setOpaque(false);
        daysLabel = newCountdownBox("00", "Days");
        hoursLabel = newCountdownBox("00", "Hours");
        minutesLabel = newCountdownBox("00", "Minutes");
        secondsLabel = newCountdownBox("00", "Seconds");
        countdown.add(daysLabel);
        countdown.add(hoursLabel);
        countdown.add(minutesLabel);
        countdown.add(secondsLabel);

        gbc.gridx = 1;
        gbc.weightx = 0.58;
        center.add(countdown, gbc);

        panel.add(center, BorderLayout.CENTER);
        panel.add(new DiscountBadgePanel(), BorderLayout.EAST);
        return panel;
    }

    private JLabel newCountdownBox(String value, String label) {
        JLabel box = new JLabel("<html><center><b>" + value + "</b><br><span style='font-size:7px'>" + label + "</span></center></html>",
                SwingConstants.CENTER);
        box.setPreferredSize(new Dimension(44, 32));
        box.setMinimumSize(new Dimension(44, 32));
        box.setOpaque(true);
        box.setBackground(new Color(20, 12, 10));
        box.setForeground(GOLD);
        box.setBorder(BorderFactory.createLineBorder(new Color(238, 168, 34, 140)));
        box.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return box;
    }

    private JPanel createSearchSortPanel() {
        GlassPanel panel = new GlassPanel(16);
        panel.setLayout(new GridBagLayout());
        panel.setBorder(new EmptyBorder(14, 16, 14, 16));
        panel.setPreferredSize(new Dimension(900, 92));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 20);

        JPanel search = new JPanel(new BorderLayout(10, 7));
        search.setOpaque(false);
        JLabel searchLabel = label("SEARCH BY :");
        searchLabel.setForeground(RED_HOT);
        search.add(searchLabel, BorderLayout.NORTH);

        JPanel searchRow = new JPanel(new GridBagLayout());
        searchRow.setOpaque(false);
        GridBagConstraints sr = new GridBagConstraints();
        sr.gridy = 0;
        sr.fill = GridBagConstraints.HORIZONTAL;
        sr.insets = new Insets(0, 0, 0, 10);
        sr.gridx = 0;
        sr.weightx = 0.38;
        searchRow.add(new ComboShell(searchTypeBox, 150, 40), sr);
        sr.gridx = 1;
        sr.weightx = 0.44;
        searchRow.add(new FieldShell(searchField, 170, 40), sr);
        JButton searchButton = new RedButton("SEARCH");
        searchButton.setPreferredSize(new Dimension(112, 40));
        searchButton.addActionListener(e -> loadPayments());
        sr.gridx = 2;
        sr.weightx = 0.18;
        sr.insets = new Insets(0, 0, 0, 0);
        searchRow.add(searchButton, sr);
        search.add(searchRow, BorderLayout.CENTER);
        gbc.gridx = 0;
        gbc.weightx = 0.58;
        panel.add(search, gbc);

        JPanel sort = new JPanel(new BorderLayout(10, 7));
        sort.setOpaque(false);
        JLabel sortLabel = label("SORT BY :");
        sortLabel.setForeground(RED_HOT);
        sort.add(sortLabel, BorderLayout.NORTH);

        JPanel sortRow = new JPanel(new GridBagLayout());
        sortRow.setOpaque(false);
        GridBagConstraints sc = new GridBagConstraints();
        sc.gridy = 0;
        sc.fill = GridBagConstraints.HORIZONTAL;
        sc.insets = new Insets(0, 0, 0, 10);
        sc.gridx = 0;
        sc.weightx = 0.28;
        sortRow.add(new ComboShell(sortFieldBox, 150, 40), sc);
        sc.gridx = 1;
        sc.weightx = 0.28;
        sortRow.add(new ComboShell(sortOrderBox, 150, 40), sc);
        JButton sortButton = new DarkButton("SORT");
        sortButton.setPreferredSize(new Dimension(108, 40));
        sortButton.addActionListener(e -> loadPayments());
        sc.gridx = 2;
        sc.weightx = 0.2;
        sortRow.add(sortButton, sc);
        JButton sortSearch = new RedButton("SORT & SEARCH");
        sortSearch.setPreferredSize(new Dimension(132, 40));
        sortSearch.addActionListener(e -> loadPayments());
        sc.gridx = 3;
        sc.weightx = 0.24;
        sc.insets = new Insets(0, 0, 0, 0);
        sortRow.add(sortSearch, sc);
        sort.add(sortRow, BorderLayout.CENTER);
        gbc.gridx = 1;
        gbc.weightx = 1.52;
        panel.add(sort, gbc);

        return panel;
    }

    private JPanel createDateFilterPanel() {
        GlassPanel panel = new GlassPanel(16);
        panel.setLayout(new GridBagLayout());
        panel.setBorder(new EmptyBorder(14, 16, 14, 16));
        panel.setPreferredSize(new Dimension(900, 82));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 16);

        JLabel title = label("FILTER BY DATE :");
        title.setForeground(RED_HOT);
        gbc.gridx = 0;
        gbc.weightx = 0.3;
        panel.add(title, gbc);

        JPanel from = inlineField("Date From :", fromDateField, 220);
        gbc.gridx = 1;
        gbc.weightx = 0.65;
        panel.add(from, gbc);

        JPanel to = inlineField("Date To :", toDateField, 220);
        gbc.gridx = 2;
        gbc.weightx = 0.65;
        panel.add(to, gbc);

        JButton apply = new RedButton("APPLY DATE");
        apply.addActionListener(e -> loadPayments());
        gbc.gridx = 3;
        gbc.weightx = 0.42;
        panel.add(apply, gbc);

        JButton searchDate = new DarkButton("SEARCH & DATE");
        searchDate.addActionListener(e -> loadPayments());
        gbc.gridx = 4;
        gbc.weightx = 0.42;
        gbc.insets = new Insets(0, 0, 0, 0);
        panel.add(searchDate, gbc);
        return panel;
    }

    private JPanel inlineField(String text, JTextField field, int width) {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setOpaque(false);
        JLabel label = new JLabel(text);
        label.setForeground(TEXT);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(label, BorderLayout.WEST);
        panel.add(new FieldShell(field, width, 40), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createActionBar() {
        JPanel row = new JPanel(new GridLayout(1, 5, 10, 0));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(900, 46));

        JButton view = new RedButton("VIEW PAYMENT");
        view.addActionListener(e -> viewPayment());
        row.add(view);

        JButton delete = new DangerButton("DELETE PAYMENT");
        delete.addActionListener(e -> deletePayment());
        row.add(delete);

        JButton approve = new SuccessButton("APPROVE PAYMENT");
        approve.addActionListener(e -> approvePayment());
        row.add(approve);

        JButton invoice = new DarkButton("PRINT INVOICE");
        invoice.addActionListener(e -> printInvoice());
        row.add(invoice);

        JButton back = new DarkButton("BACK");
        back.addActionListener(e -> backAction.run());
        row.add(back);
        return row;
    }

    private JPanel createTablePanel() {
        GlassPanel panel = new GlassPanel(16);
        panel.setLayout(new BorderLayout(0, 10));
        panel.setBorder(new EmptyBorder(0, 8, 12, 8));

        table.setRowHeight(31);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowGrid(true);
        table.setGridColor(new Color(42, 43, 47));
        table.setBackground(new Color(8, 9, 11));
        table.setForeground(new Color(220, 220, 224));
        table.setSelectionBackground(new Color(118, 18, 27));
        table.setSelectionForeground(Color.WHITE);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setDefaultRenderer(Object.class, new DarkTableRenderer());
        table.getColumnModel().getColumn(3).setCellRenderer(new DiscountRenderer());
        table.getColumnModel().getColumn(5).setCellRenderer(new StatusRenderer());
        table.getColumnModel().getColumn(6).setCellRenderer(new DateOfferRenderer());
        table.getColumnModel().getColumn(9).setCellRenderer(new InvoiceRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(92);
        table.getColumnModel().getColumn(1).setPreferredWidth(130);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(84);
        table.getColumnModel().getColumn(4).setPreferredWidth(128);
        table.getColumnModel().getColumn(5).setPreferredWidth(96);
        table.getColumnModel().getColumn(6).setPreferredWidth(182);
        table.getColumnModel().getColumn(7).setPreferredWidth(90);
        table.getColumnModel().getColumn(8).setPreferredWidth(86);
        table.getColumnModel().getColumn(9).setPreferredWidth(76);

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

        JPanel legend = new JPanel(new GridLayout(1, 4, 12, 0));
        legend.setOpaque(false);
        legend.setBorder(new EmptyBorder(0, 16, 0, 16));
        legend.setPreferredSize(new Dimension(900, 44));
        legend.add(legendItem("Approved", "Payment approved and completed", GREEN));
        legend.add(legendItem("Pending", "Payment is pending confirmation", GOLD));
        legend.add(legendItem("Cancelled", "Payment has been cancelled", RED_HOT));
        noticeLabel = legendItem("10% OFF", "Opening day discount applied", GOLD);
        legend.add(noticeLabel);
        panel.add(legend, BorderLayout.SOUTH);
        return panel;
    }

    private JLabel legendItem(String title, String text, Color color) {
        JLabel label = new JLabel("<html><b style='color:" + hex(color) + "'>" + title
                + "</b><br><span style='color:#a6a8ae'>" + text + "</span></html>");
        label.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        return label;
    }

    private void loadPayments() {
        currentPayments.clear();
        currentPayments.addAll(paymentDAO.findPayments(
                String.valueOf(searchTypeBox.getSelectedItem()),
                valueOf(searchField),
                String.valueOf(sortFieldBox.getSelectedItem()),
                String.valueOf(sortOrderBox.getSelectedItem()),
                valueOf(fromDateField),
                valueOf(toDateField)
        ));

        tableModel.setRowCount(0);
        for (PaymentRecord payment : currentPayments) {
            tableModel.addRow(new Object[]{
                paymentId(payment),
                payment.getPaymentMethod(),
                money(payment.getAmount()),
                payment.getDiscountAmount() > 0 ? "-" + money(payment.getDiscountAmount()) : "-",
                money(payment.getFinalAmount()),
                payment.getPaymentStatus(),
                payment.getPaymentDate(),
                customerId(payment),
                orderId(payment),
                "PDF"
            });
        }

        if (noticeLabel != null) {
            long discounted = currentPayments.stream().filter(PaymentRecord::isOpeningDiscountApplied).count();
            noticeLabel.setText("<html><b style='color:" + hex(GOLD) + "'>10% OFF</b><br>"
                    + "<span style='color:#a6a8ae'>" + discounted + " payment(s) received opening discount</span></html>");
        }
    }

    private PaymentRecord selectedPayment() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a payment from the table.");
            return null;
        }
        return currentPayments.get(table.convertRowIndexToModel(row));
    }

    private void viewPayment() {
        PaymentRecord payment = selectedPayment();
        if (payment == null) {
            return;
        }

        String discountMessage = payment.isOpeningDiscountApplied()
                ? "\nOpening Offer: " + payment.getCustomerName() + " received 10% discount ("
                + money(payment.getDiscountAmount()) + " USD off)."
                : "\nOpening Offer: No opening-day discount for this payment.";

        JOptionPane.showMessageDialog(this,
                "Payment ID: " + paymentId(payment)
                + "\nOrder ID: " + orderId(payment)
                + "\nCustomer: " + payment.getCustomerName()
                + "\nMethod: " + payment.getPaymentMethod()
                + "\nAmount: " + money(payment.getAmount()) + " USD"
                + "\nDiscount: " + money(payment.getDiscountAmount()) + " USD"
                + "\nFinal Amount: " + money(payment.getFinalAmount()) + " USD"
                + "\nStatus: " + payment.getPaymentStatus()
                + "\nPayment Date: " + payment.getPaymentDate()
                + discountMessage,
                "Payment Details",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void deletePayment() {
        PaymentRecord payment = selectedPayment();
        if (payment == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete payment " + paymentId(payment) + "?",
                "Delete Payment",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        if (paymentDAO.deletePayment(payment.getPaymentId())) {
            loadPayments();
            JOptionPane.showMessageDialog(this, "Payment deleted successfully.");
        } else {
            JOptionPane.showMessageDialog(this, "Could not delete payment.");
        }
    }

    private void approvePayment() {
        PaymentRecord payment = selectedPayment();
        if (payment == null) {
            return;
        }

        if (paymentDAO.approvePayment(payment.getPaymentId())) {
            loadPayments();
            String message = "Payment " + paymentId(payment) + " approved successfully.";
            if (payment.isOpeningDiscountApplied()) {
                message += "\n" + payment.getCustomerName() + " received a 10% opening discount: "
                        + money(payment.getDiscountAmount()) + " USD.";
            }
            JOptionPane.showMessageDialog(this, message);
        } else {
            JOptionPane.showMessageDialog(this, "Could not approve payment.");
        }
    }

    private void printInvoice() {
        PaymentRecord payment = selectedPayment();
        if (payment == null) {
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Invoice PDF");
        chooser.setFileFilter(new FileNameExtensionFilter("PDF file", "pdf"));
        chooser.setSelectedFile(new File(payment.getInvoiceNumber() + ".pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = withExtension(chooser.getSelectedFile(), ".pdf");
        try {
            SimpleInvoicePdfExporter.export(file, payment);
            JOptionPane.showMessageDialog(this,
                    "Invoice PDF saved successfully."
                    + (payment.isOpeningDiscountApplied()
                    ? "\nInvoice includes the 10% opening discount for " + payment.getCustomerName() + "."
                    : ""));
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not create invoice PDF: " + e.getMessage());
        }
    }

    private void updateOpeningDate() {
        try {
            LocalDate newDate = LocalDate.parse(valueOf(openingDateField));
            if (paymentDAO.setOpeningDate(newDate)) {
                openingDate = newDate;
                fromDateField.setText(openingDate.minusDays(2).toString());
                toDateField.setText(openingDate.toString());
                updateCountdown();
                loadPayments();
                JOptionPane.showMessageDialog(this,
                        "Store opening date updated.\nPayments on " + openingDate
                        + " now receive the 10% opening discount automatically.");
            } else {
                JOptionPane.showMessageDialog(this, "Could not update opening date.");
            }
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Please enter the opening date as yyyy-mm-dd.");
        }
    }

    private void startCountdown() {
        countdownTimer = new Timer(1000, e -> updateCountdown());
        countdownTimer.start();
        updateCountdown();
    }

    private void updateCountdown() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime target = openingDate.atStartOfDay();
        Duration remaining = Duration.between(now, target);
        if (remaining.isNegative()) {
            remaining = Duration.ZERO;
        }

        long seconds = remaining.getSeconds();
        long days = seconds / 86400;
        long hours = (seconds % 86400) / 3600;
        long minutes = (seconds % 3600) / 60;
        long secs = seconds % 60;

        setCountdown(daysLabel, days, "Days");
        setCountdown(hoursLabel, hours, "Hours");
        setCountdown(minutesLabel, minutes, "Minutes");
        setCountdown(secondsLabel, secs, "Seconds");

        if (LocalDate.now().equals(openingDate)) {
            openingStatusLabel.setText("10% DISCOUNT ACTIVE!");
            openingStatusLabel.setForeground(GREEN);
        } else if (LocalDate.now().isBefore(openingDate)) {
            openingStatusLabel.setText("10% DISCOUNT SCHEDULED");
            openingStatusLabel.setForeground(RED_HOT);
        } else {
            openingStatusLabel.setText("OPENING OFFER APPLIED TO OPENING-DAY PAYMENTS");
            openingStatusLabel.setForeground(GOLD);
        }
    }

    private void setCountdown(JLabel label, long value, String name) {
        if (label != null) {
            label.setText("<html><center><b>" + String.format("%02d", value)
                    + "</b><br><span style='font-size:7px'>" + name + "</span></center></html>");
        }
    }

    private File withExtension(File file, String extension) {
        return file.getName().toLowerCase().endsWith(extension) ? file
                : new File(file.getParentFile(), file.getName() + extension);
    }

    private String valueOf(JTextField field) {
        return field.getText() == null ? "" : field.getText().trim();
    }

    private String paymentId(PaymentRecord payment) {
        return "PAY" + payment.getPaymentId();
    }

    private String orderId(PaymentRecord payment) {
        int id = payment.getOrderId();
        return "ORD" + (id >= 1000 ? id : id + 1000);
    }

    private String customerId(PaymentRecord payment) {
        int id = payment.getCustomerId();
        return "CUST" + (id >= 1000 ? id : id + 1000);
    }

    private String money(double value) {
        return String.format("%.2f", value);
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

    private static class HeaderPanel extends JPanel {
        HeaderPanel() {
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
            g2.setPaint(new LinearGradientPaint(w - 500, 0, w, h,
                    new float[]{0f, 1f},
                    new Color[]{new Color(232, 32, 32, 0), new Color(232, 32, 32, 34)}));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class PaymentCardArtPanel extends JPanel {
        PaymentCardArtPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(160, 86));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();

            g2.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < 6; i++) {
                g2.setColor(new Color(232, 32, 32, 22 + i * 6));
                int y = 16 + i * 9;
                g2.drawLine(0 + i * 9, y, 76 - i * 4, y);
            }

            g2.setPaint(new LinearGradientPaint(34, 0, w, h,
                    new float[]{0f, 1f},
                    new Color[]{new Color(232, 32, 32, 0), new Color(232, 32, 32, 52)}));
            g2.fillRoundRect(58, 5, w - 64, h - 10, 16, 16);

            g2.setColor(RED_HOT);
            g2.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int x = 76;
            int y = 22;
            g2.drawRoundRect(x, y, 76, 44, 7, 7);
            g2.drawLine(x, y + 15, x + 76, y + 15);
            g2.drawLine(x + 12, y + 29, x + 35, y + 29);
            g2.fillRoundRect(x + 53, y + 27, 13, 9, 3, 3);
            g2.dispose();
        }
    }

    private static class DiscountBadgePanel extends JPanel {
        DiscountBadgePanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(78, 66));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int cx = getWidth() / 2;
            int cy = getHeight() / 2;
            Path2D badge = new Path2D.Double();
            int points = 20;
            for (int i = 0; i < points; i++) {
                double angle = -Math.PI / 2 + i * Math.PI * 2 / points;
                double radius = i % 2 == 0 ? 31 : 25;
                double x = cx + Math.cos(angle) * radius;
                double y = cy + Math.sin(angle) * radius;
                if (i == 0) {
                    badge.moveTo(x, y);
                } else {
                    badge.lineTo(x, y);
                }
            }
            badge.closePath();
            g2.setColor(new Color(255, 58, 68, 34));
            g2.fill(badge);
            g2.setColor(RED_HOT);
            g2.setStroke(new BasicStroke(2.2f));
            g2.draw(badge);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
            g2.setColor(new Color(255, 218, 156));
            drawCentered(g2, "10%", cx, cy + 2);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 9));
            drawCentered(g2, "OFF", cx, cy + 17);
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

    private static class GridLayoutPanel extends JPanel {
        GridLayoutPanel(int columns, int gap) {
            super(new GridLayout(1, columns, gap, 0));
            setOpaque(false);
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

    private static class SuccessButton extends DarkButton {
        SuccessButton(String text) {
            super(text);
            setForeground(GREEN);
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

    private class DiscountRenderer extends DarkTableRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, selected, hasFocus, row, column);
            if (!selected && value != null && !"-".equals(String.valueOf(value))) {
                label.setForeground(RED_HOT);
            }
            label.setHorizontalAlignment(SwingConstants.CENTER);
            return label;
        }
    }

    private class DateOfferRenderer extends DarkTableRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, selected, hasFocus, row, column);
            int modelRow = table.convertRowIndexToModel(row);
            if (modelRow >= 0 && modelRow < currentPayments.size()
                    && currentPayments.get(modelRow).isOpeningDiscountApplied()) {
                label.setText(value + "  10% OFF");
                if (!selected) {
                    label.setForeground(GOLD);
                }
            }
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
            } else if ("Approved".equalsIgnoreCase(status)) {
                label.setBackground(new Color(24, 96, 42));
                label.setForeground(new Color(216, 255, 224));
            } else if ("Cancelled".equalsIgnoreCase(status)) {
                label.setBackground(new Color(112, 22, 28));
                label.setForeground(new Color(255, 222, 226));
            } else {
                label.setBackground(new Color(138, 86, 14));
                label.setForeground(new Color(255, 238, 210));
            }
            return label;
        }
    }

    private static class InvoiceRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, selected, hasFocus, row, column);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setFont(new Font("Segoe UI", Font.BOLD, 10));
            label.setText("PDF");
            label.setOpaque(true);
            if (selected) {
                label.setBackground(new Color(118, 18, 27));
                label.setForeground(Color.WHITE);
            } else {
                label.setBackground(new Color(112, 22, 28));
                label.setForeground(Color.WHITE);
            }
            return label;
        }
    }

    private static void drawCentered(Graphics2D g2, String text, int cx, int y) {
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, cx - fm.stringWidth(text) / 2, y);
    }

    private static class SimpleInvoicePdfExporter {

        static void export(File file, PaymentRecord payment) throws IOException {
            List<String> objects = new ArrayList<>();
            objects.add("<< /Type /Catalog /Pages 2 0 R >>");
            objects.add("<< /Type /Pages /Kids [5 0 R] /Count 1 >>");
            objects.add("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>");
            objects.add("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold >>");

            String content = pageContent(payment);
            objects.add("<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] "
                    + "/Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents 6 0 R >>");
            objects.add("<< /Length " + content.getBytes(StandardCharsets.ISO_8859_1).length + " >>\nstream\n"
                    + content + "endstream");
            writePdf(file, objects);
        }

        private static String pageContent(PaymentRecord p) {
            StringBuilder out = new StringBuilder();

            double subtotal = p.getLineTotal() > 0 ? p.getLineTotal() : p.getAmount();
            double tax = round(subtotal * 0.10);
            double discount = p.getDiscountAmount();
            double total = round(subtotal + tax - discount);

            out.append("0.9 w 28 24 539 792 re S\n");
            out.append(center(806, 12, true, "ADRENASPORT"));
            out.append(center(789, 11, true, "================ INVOICE ================"));

            out.append(pair(742, "Invoice ID:", String.valueOf(p.getPaymentId())));
            out.append(pair(720, "Order ID:", String.valueOf(p.getOrderId())));
            out.append(pair(698, "Date:", cleanDate(p.getOrderDate())));

            out.append(text(55, 662, 10, true, "Customer :"));
            out.append(pair(632, "Name :", safe(p.getCustomerName())));
            out.append(pair(610, "Email :", safe(p.getCustomerEmail())));
            out.append(pair(588, "Phone:", safe(p.getCustomerPhone())));

            int tableX = 45;
            int tableY = 535;
            int tableW = 505;
            int headerH = 24;
            int rowH = 30;
            out.append("0.7 w ").append(tableX).append(' ').append(tableY).append(' ')
                    .append(tableW).append(' ').append(headerH + rowH).append(" re S\n");
            out.append("0.95 g ").append(tableX).append(' ').append(tableY + rowH).append(' ')
                    .append(tableW).append(' ').append(headerH).append(" re f 0 g\n");
            int[] cols = {45, 125, 205, 305, 355, 425, 550};
            for (int x : cols) {
                out.append("0.4 w ").append(x).append(' ').append(tableY)
                        .append(" m ").append(x).append(' ').append(tableY + headerH + rowH).append(" l S\n");
            }
            out.append("0.4 w ").append(tableX).append(' ').append(tableY + rowH)
                    .append(" m ").append(tableX + tableW).append(' ').append(tableY + rowH).append(" l S\n");

            out.append(text(58, 552, 8, true, "Product"));
            out.append(text(138, 552, 8, true, "Category"));
            out.append(text(218, 552, 8, true, "Brand"));
            out.append(text(318, 552, 8, true, "QTY"));
            out.append(text(370, 552, 8, true, "Unit"));
            out.append(text(450, 552, 8, true, "Total"));

            out.append(text(55, 520, 8, false, limit(safe(p.getProductName()), 15)));
            out.append(text(132, 520, 8, false, limit(safe(p.getProductCategory()), 15)));
            out.append(text(212, 520, 8, false, limit(safe(p.getProductBrand()), 16)));
            out.append(text(320, 520, 8, false, String.valueOf(Math.max(1, p.getQuantity()))));
            out.append(text(366, 520, 8, false, money(p.getUnitPrice() > 0 ? p.getUnitPrice() : subtotal)));
            out.append(text(445, 520, 8, false, money(subtotal)));

            out.append(pair(472, "Subtotal:", money(subtotal)));
            out.append(pair(450, "Tax (10%):", money(tax)));
            if (p.isOpeningDiscountApplied()) {
                out.append(pair(428, "Opening Discount:", "-" + money(discount)));
            }
            out.append(pair(406, "Total:", money(total)));

            out.append(summaryRight(472, "Payment Method:", safe(p.getPaymentMethod())));
            out.append(summaryRight(450, "Payment Status:", safe(p.getPaymentStatus())));
            out.append(summaryRight(428, "Amount Paid:", money(total)));

            out.append(center(362, 9, true, "Payment Date:"));
            out.append(center(342, 9, false, safe(p.getPaymentDate())));
            if (p.isOpeningDiscountApplied()) {
                out.append(center(312, 9, true, "10% store opening discount was applied to this invoice."));
            }

            out.append(center(68, 8, false, "Thank you for shopping with AdrenaSport."));
            return out.toString();
        }

        private static String pair(int y, String label, String value) {
            return text(55, y, 8, true, label)
                    + text(145, y, 8, false, value);
        }

        private static String summaryRight(int y, String label, String value) {
            return text(320, y, 8, true, label)
                    + text(430, y, 8, false, value);
        }

        private static String center(int y, int size, boolean bold, String value) {
            int roughWidth = value == null ? 0 : value.length() * size / 2;
            int x = Math.max(45, 297 - roughWidth / 2);
            return text(x, y, size, bold, value);
        }

        private static String text(int x, int y, int size, boolean bold, String value) {
            return "BT " + (bold ? "/F2 " : "/F1 ") + size + " Tf "
                    + x + " " + y + " Td " + pdfText(value) + " Tj ET\n";
        }

        private static String pdfText(String value) {
            String safe = value == null ? "" : value;
            safe = safe.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
            safe = safe.replaceAll("[^\\x20-\\x7E]", "?");
            return "(" + safe + ")";
        }

        private static String safe(String value) {
            return value == null || value.isBlank() ? "-" : value.trim();
        }

        private static String cleanDate(String value) {
            return value == null || value.isBlank() ? "-" : value;
        }

        private static String money(double value) {
            return String.format("%.2f", value);
        }

        private static double round(double value) {
            return Math.round(value * 100.0) / 100.0;
        }

        private static String limit(String value, int size) {
            if (value == null || value.length() <= size) {
                return value;
            }
            return value.substring(0, Math.max(0, size - 3)) + "...";
        }

        private static void writePdf(File file, List<String> objects) throws IOException {
            ByteArrayOutputStream pdf = new ByteArrayOutputStream();
            pdf.write("%PDF-1.4\n".getBytes(StandardCharsets.ISO_8859_1));
            List<Integer> offsets = new ArrayList<>();
            offsets.add(0);
            for (int i = 0; i < objects.size(); i++) {
                offsets.add(pdf.size());
                pdf.write(((i + 1) + " 0 obj\n").getBytes(StandardCharsets.ISO_8859_1));
                pdf.write(objects.get(i).getBytes(StandardCharsets.ISO_8859_1));
                pdf.write("\nendobj\n".getBytes(StandardCharsets.ISO_8859_1));
            }
            int xref = pdf.size();
            pdf.write(("xref\n0 " + (objects.size() + 1) + "\n").getBytes(StandardCharsets.ISO_8859_1));
            pdf.write("0000000000 65535 f \n".getBytes(StandardCharsets.ISO_8859_1));
            for (int i = 1; i < offsets.size(); i++) {
                pdf.write(String.format("%010d 00000 n \n", offsets.get(i)).getBytes(StandardCharsets.ISO_8859_1));
            }
            pdf.write(("trailer\n<< /Size " + (objects.size() + 1) + " /Root 1 0 R >>\nstartxref\n"
                    + xref + "\n%%EOF").getBytes(StandardCharsets.ISO_8859_1));

            try (OutputStream out = new FileOutputStream(file)) {
                pdf.writeTo(out);
            }
        }
    }
}
