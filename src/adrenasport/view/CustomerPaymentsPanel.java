package adrenasport.view;

import adrenasport.dao.CustomerPaymentDAO;
import adrenasport.model.OrderItemRecord;
import adrenasport.model.PaymentRecord;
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
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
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
import javax.swing.JFileChooser;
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
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class CustomerPaymentsPanel extends JPanel {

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
    private final CustomerPaymentDAO paymentDAO = new CustomerPaymentDAO();
    private final List<PaymentRecord> currentPayments = new ArrayList<>();

    private final PlaceholderField searchField = new PlaceholderField("Enter order ID...");
    private final PlaceholderField fromDateField = new PlaceholderField("YYYY-MM-DD");
    private final PlaceholderField toDateField = new PlaceholderField("YYYY-MM-DD");
    private final JComboBox<String> sortByBox =
            new JComboBox<>(new String[]{"Amount", "Date", "Payment Method", "Payment ID", "Order ID"});
    private final JComboBox<String> sortDirectionBox =
            new JComboBox<>(new String[]{"Descending", "Ascending"});

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Payment ID", "Method", "Amount", "Status", "Payment Date", "Order ID", "Invoice"},
            0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private JLabel countLabel;
    private JLabel totalPaymentsValue;
    private JLabel completedValue;
    private JLabel pendingValue;
    private JLabel failedValue;
    private InvoicePreview invoicePreview;

    public CustomerPaymentsPanel(User user, Runnable backAction) {
        this.user = user;
        this.backAction = backAction;
        setOpaque(false);
        buildUI();
        refreshData();
    }

    public void refreshData() {
        loadPayments();
        loadSummary();
    }

    private void buildUI() {
        setLayout(new BorderLayout());

        JPanel main = new JPanel(new BorderLayout(10, 0));
        main.setOpaque(false);
        main.setBorder(new EmptyBorder(18, 20, 20, 24));

        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setOpaque(false);
        content.add(new PaymentsHero(), BorderLayout.NORTH);
        content.add(createControlsAndTable(), BorderLayout.CENTER);

        main.add(content, BorderLayout.CENTER);
        main.add(new RightPreviewPanel(), BorderLayout.EAST);
        add(main, BorderLayout.CENTER);
    }

    private JPanel createControlsAndTable() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);
        panel.add(createControls(), BorderLayout.NORTH);
        panel.add(createTablePanel(), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createControls() {
        GlassPanel panel = new GlassPanel(14);
        panel.setLayout(new GridLayout(1, 3, 10, 0));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        panel.setPreferredSize(new Dimension(820, 150));

        panel.add(searchCard());
        panel.add(sortCard());
        panel.add(dateCard());
        return panel;
    }

    private JPanel searchCard() {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setOpaque(false);
        card.add(sectionTitle("SEARCH BY"), BorderLayout.NORTH);
        JPanel body = new JPanel(new GridLayout(3, 1, 0, 8));
        body.setOpaque(false);
        body.add(labelPlain("Order ID"));
        body.add(new FieldShell(searchField, 210, 38));
        JButton search = new RedButton("SEARCH");
        search.addActionListener(e -> loadPayments());
        body.add(search);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel sortCard() {
        JPanel card = new JPanel(new GridLayout(4, 1, 0, 8));
        card.setOpaque(false);
        styleCombo(sortByBox);
        styleCombo(sortDirectionBox);
        card.add(sectionTitle("SORT BY"));
        card.add(new ComboShell(sortByBox, 210, 38));
        card.add(new ComboShell(sortDirectionBox, 210, 38));
        JButton sort = new DarkButton("SORT");
        sort.addActionListener(e -> loadPayments());
        card.add(sort);
        return card;
    }

    private JPanel dateCard() {
        JPanel card = new JPanel(new GridLayout(4, 1, 0, 8));
        card.setOpaque(false);
        card.add(sectionTitle("FILTER BY DATE"));
        card.add(new FieldShell(fromDateField, 210, 38));
        card.add(new FieldShell(toDateField, 210, 38));
        JButton apply = new RedButton("APPLY DATE");
        apply.addActionListener(e -> loadPayments());
        card.add(apply);
        return card;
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
        table.setDefaultRenderer(Object.class, new PaymentsTableRenderer());
        table.getSelectionModel().addListSelectionListener(e -> {
            PaymentRecord payment = selectedPayment(false);
            if (payment != null && invoicePreview != null) {
                invoicePreview.setPayment(payment);
            }
        });

        int[] widths = {92, 106, 104, 112, 144, 92, 76};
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
        countLabel = new JLabel("Showing payments");
        countLabel.setForeground(MUTED);
        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footer.add(countLabel, BorderLayout.WEST);
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    private void loadPayments() {
        currentPayments.clear();
        currentPayments.addAll(paymentDAO.findPayments(
                user,
                value(searchField),
                String.valueOf(sortByBox.getSelectedItem()),
                String.valueOf(sortDirectionBox.getSelectedItem()),
                value(fromDateField),
                value(toDateField)
        ));

        tableModel.setRowCount(0);
        for (PaymentRecord payment : currentPayments) {
            tableModel.addRow(new Object[]{
                payment.getPaymentId(),
                payment.getPaymentMethod(),
                MONEY.format(payment.getFinalAmount()),
                displayStatus(payment.getPaymentStatus()),
                payment.getPaymentDate(),
                payment.getOrderId(),
                "PDF"
            });
        }

        if (countLabel != null) {
            int total = currentPayments.size();
            countLabel.setText(total == 0
                    ? "Showing 0 payments"
                    : "Showing 1 to " + total + " of " + total + " payment(s)");
        }

        if (!currentPayments.isEmpty()) {
            table.setRowSelectionInterval(0, 0);
            if (invoicePreview != null) {
                invoicePreview.setPayment(currentPayments.get(0));
            }
        } else if (invoicePreview != null) {
            invoicePreview.setPayment(null);
        }
    }

    private void loadSummary() {
        CustomerPaymentDAO.PaymentSummary summary = paymentDAO.loadSummary(user);
        if (totalPaymentsValue != null) {
            totalPaymentsValue.setText(MONEY.format(summary.total()));
            completedValue.setText(MONEY.format(summary.completed()));
            pendingValue.setText(MONEY.format(summary.pending()));
            failedValue.setText(MONEY.format(summary.failed()));
        }
    }

    private PaymentRecord selectedPayment(boolean showMessage) {
        int row = table.getSelectedRow();
        if (row < 0) {
            if (showMessage) {
                JOptionPane.showMessageDialog(this, "Please select a payment first.");
            }
            return null;
        }
        return currentPayments.get(table.convertRowIndexToModel(row));
    }

    private void viewSelectedInvoice() {
        PaymentRecord payment = selectedPayment(true);
        if (payment == null) {
            return;
        }
        invoicePreview.setPayment(payment);
        JOptionPane.showMessageDialog(this, "Invoice loaded in the preview panel.");
    }

    private void viewSelectedOrder() {
        PaymentRecord payment = selectedPayment(true);
        if (payment == null) {
            return;
        }
        List<OrderItemRecord> items = paymentDAO.findOrderItems(payment.getOrderId());
        StringBuilder details = new StringBuilder();
        details.append("Order ID: ").append(payment.getOrderId()).append("\n\n");
        if (items.isEmpty()) {
            details.append("No order items found.");
        } else {
            for (OrderItemRecord item : items) {
                details.append("- ")
                        .append(item.getProductName())
                        .append(" | Qty: ").append(item.getQuantity())
                        .append(" | Unit: ").append(MONEY.format(item.getPrice()))
                        .append(" | Total: ").append(MONEY.format(item.getTotalPrice()))
                        .append("\n");
            }
        }
        JOptionPane.showMessageDialog(this, details.toString(), "Order Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private void saveSelectedInvoice() {
        PaymentRecord payment = selectedPayment(true);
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
            JOptionPane.showMessageDialog(this, "Invoice PDF saved successfully.");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not create invoice PDF: " + e.getMessage());
        }
    }

    private void printInvoicePreview() {
        PaymentRecord payment = selectedPayment(true);
        if (payment == null) {
            return;
        }
        invoicePreview.setPayment(payment);
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName("AdrenaSport Invoice " + payment.getInvoiceNumber());
        job.setPrintable((graphics, pageFormat, pageIndex) -> {
            if (pageIndex > 0) {
                return java.awt.print.Printable.NO_SUCH_PAGE;
            }
            Graphics2D g2 = (Graphics2D) graphics.create();
            double scale = Math.min(
                    pageFormat.getImageableWidth() / invoicePreview.getWidth(),
                    pageFormat.getImageableHeight() / invoicePreview.getHeight());
            g2.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
            g2.scale(scale, scale);
            invoicePreview.printAll(g2);
            g2.dispose();
            return java.awt.print.Printable.PAGE_EXISTS;
        });
        if (!job.printDialog()) {
            return;
        }
        try {
            job.print();
        } catch (PrinterException e) {
            JOptionPane.showMessageDialog(this, "Could not print invoice: " + e.getMessage());
        }
    }

    private File withExtension(File file, String extension) {
        return file.getName().toLowerCase().endsWith(extension)
                ? file
                : new File(file.getParentFile(), file.getName() + extension);
    }

    private String displayStatus(String status) {
        if (status == null || status.isBlank()) {
            return "Pending";
        }
        if (status.equalsIgnoreCase("Approved") || status.equalsIgnoreCase("Paid")) {
            return "Completed";
        }
        return status;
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

    private class PaymentsHero extends JPanel {
        PaymentsHero() {
            setOpaque(false);
            setPreferredSize(new Dimension(820, 178));
            setLayout(new BorderLayout(18, 0));
            setBorder(new EmptyBorder(22, 22, 22, 22));

            JPanel left = new JPanel(new BorderLayout(0, 8));
            left.setOpaque(false);
            JLabel title = new JLabel("<html><span style='color:white'>PAY</span>"
                    + "<span style='color:#e82020'>MENTS</span></html>");
            title.setFont(new Font("Segoe UI", Font.BOLD, 30));
            JLabel sub = new JLabel("Track payments, view orders, and preview AdrenaSport invoices.");
            sub.setForeground(new Color(218, 220, 226));
            sub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            left.add(title, BorderLayout.NORTH);
            left.add(sub, BorderLayout.CENTER);

            JPanel buttons = new JPanel(new GridLayout(1, 4, 12, 0));
            buttons.setOpaque(false);
            JButton invoice = new RedButton("VIEW INVOICE");
            invoice.addActionListener(e -> viewSelectedInvoice());
            JButton order = new DarkButton("VIEW ORDER");
            order.addActionListener(e -> viewSelectedOrder());
            JButton refresh = new DarkButton("REFRESH");
            refresh.addActionListener(e -> refreshData());
            JButton back = new DarkButton("BACK");
            back.addActionListener(e -> backAction.run());
            buttons.add(invoice);
            buttons.add(order);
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
            drawBrand(g2, w - 320, 34, 0.48);
            g2.setColor(new Color(232, 32, 32, 90));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private class RightPreviewPanel extends JPanel {
        RightPreviewPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(348, 800));
            setLayout(new BorderLayout(0, 10));

            JPanel profile = new GlassPanel(12);
            profile.setPreferredSize(new Dimension(348, 72));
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

            add(profile, BorderLayout.NORTH);

            JPanel body = new JPanel();
            body.setOpaque(false);
            body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
            body.add(sizedCard(summaryCard(), 148));
            body.add(Box.createVerticalStrut(10));
            JPanel invoiceCard = new GlassPanel(12);
            invoiceCard.setLayout(new BorderLayout(0, 10));
            invoiceCard.setBorder(new EmptyBorder(14, 14, 14, 14));
            invoiceCard.add(sectionTitle("INVOICE PREVIEW"), BorderLayout.NORTH);
            invoicePreview = new InvoicePreview();
            invoiceCard.add(invoicePreview, BorderLayout.CENTER);
            JPanel actions = new JPanel(new GridLayout(1, 2, 10, 0));
            actions.setOpaque(false);
            JButton download = new RedButton("DOWNLOAD PDF");
            download.addActionListener(e -> saveSelectedInvoice());
            JButton print = new DarkButton("PRINT");
            print.addActionListener(e -> printInvoicePreview());
            actions.add(download);
            actions.add(print);
            invoiceCard.add(actions, BorderLayout.SOUTH);
            body.add(sizedCard(invoiceCard, 560));
            add(body, BorderLayout.CENTER);
        }

        private JPanel sizedCard(JPanel card, int height) {
            card.setPreferredSize(new Dimension(348, height));
            card.setMaximumSize(new Dimension(348, height));
            card.setMinimumSize(new Dimension(348, height));
            return card;
        }

        private JPanel summaryCard() {
            GlassPanel card = new GlassPanel(12);
            card.setLayout(new BorderLayout(0, 10));
            card.setBorder(new EmptyBorder(16, 16, 16, 16));
            card.add(sectionTitle("PAYMENT SUMMARY"), BorderLayout.NORTH);
            JPanel row = new JPanel(new GridLayout(1, 4, 8, 0));
            row.setOpaque(false);
            totalPaymentsValue = summaryValue("$0.00", BLUE);
            completedValue = summaryValue("$0.00", GREEN);
            pendingValue = summaryValue("$0.00", GOLD);
            failedValue = summaryValue("$0.00", HOT_RED);
            row.add(summaryBox("Total", totalPaymentsValue));
            row.add(summaryBox("Completed", completedValue));
            row.add(summaryBox("Pending", pendingValue));
            row.add(summaryBox("Failed", failedValue));
            card.add(row, BorderLayout.CENTER);
            return card;
        }

        private JPanel summaryBox(String title, JLabel value) {
            JPanel panel = new JPanel(new BorderLayout(0, 6));
            panel.setOpaque(false);
            JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
            titleLabel.setForeground(MUTED);
            titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            panel.add(value, BorderLayout.CENTER);
            panel.add(titleLabel, BorderLayout.SOUTH);
            return panel;
        }

        private JLabel summaryValue(String text, Color color) {
            JLabel label = new JLabel(text, SwingConstants.CENTER);
            label.setForeground(color);
            label.setFont(new Font("Segoe UI", Font.BOLD, 13));
            return label;
        }
    }

    private class InvoicePreview extends JPanel {
        private PaymentRecord payment;

        InvoicePreview() {
            setOpaque(false);
        }

        void setPayment(PaymentRecord payment) {
            this.payment = payment;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(new Color(8, 8, 10));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 10, 10);
            g2.setColor(new Color(232, 32, 32, 76));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);

            if (payment == null) {
                g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
                g2.setColor(MUTED);
                drawCentered(g2, "Select a payment to preview invoice", w / 2, h / 2);
                g2.dispose();
                return;
            }

            int x = 20;
            int right = w - x;
            int y = 32;
            g2.setFont(new Font("Segoe UI", Font.BOLD | Font.ITALIC, 26));
            g2.setColor(Color.WHITE);
            g2.drawString("ADRENA", x, y);
            g2.setColor(RED);
            g2.drawString("SPORT", x, y + 30);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 21));
            g2.setColor(Color.WHITE);
            drawRightText(g2, "INVOICE", right - 4, y + 18, 130);

            g2.setColor(new Color(255, 255, 255, 36));
            g2.drawLine(x, 92, right, 92);

            int line = 122;
            int gap = 14;
            int colW = (w - (x * 2) - gap) / 2;
            int rightCol = x + colW + gap;
            int labelW = 62;
            int valueW = Math.max(42, colW - labelW - 4);
            drawPair(g2, x, line, labelW, valueW, "Invoice ID:", payment.getInvoiceNumber());
            drawPair(g2, x, line + 24, labelW, valueW, "Order ID:", String.valueOf(payment.getOrderId()));
            drawPair(g2, x, line + 48, labelW, valueW, "Date:", payment.getPaymentDate());
            drawPair(g2, rightCol, line, labelW, valueW, "Customer:", payment.getCustomerName());
            drawPair(g2, rightCol, line + 24, labelW, valueW, "Email:", payment.getCustomerEmail());
            drawPair(g2, rightCol, line + 48, labelW, valueW, "Phone:", payment.getCustomerPhone());

            int tableY = 214;
            int tableW = w - (x * 2);
            int productX = x + 10;
            int brandX = x + Math.round(tableW * 0.33f);
            int qtyX = x + Math.round(tableW * 0.56f);
            int unitX = x + Math.round(tableW * 0.69f);
            int totalX = x + Math.round(tableW * 0.84f);
            int productW = brandX - productX - 8;
            int brandW = qtyX - brandX - 8;
            int qtyW = unitX - qtyX - 8;
            int unitW = totalX - unitX - 8;
            int totalW = right - totalX - 8;

            g2.setColor(new Color(90, 8, 12, 170));
            g2.fillRect(x, tableY, tableW, 32);
            g2.setColor(new Color(232, 32, 32, 90));
            g2.drawRect(x, tableY, tableW, 86);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            g2.setColor(Color.WHITE);
            drawFittedText(g2, "Product", productX, tableY + 21, productW);
            drawFittedText(g2, "Brand", brandX, tableY + 21, brandW);
            drawFittedText(g2, "QTY", qtyX, tableY + 21, qtyW);
            drawFittedText(g2, "Unit", unitX, tableY + 21, unitW);
            drawFittedText(g2, "Total", totalX, tableY + 21, totalW);

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g2.setColor(new Color(230, 232, 236));
            int rowY = tableY + 58;
            drawFittedText(g2, payment.getProductName(), productX, rowY, productW);
            drawFittedText(g2, payment.getProductBrand(), brandX, rowY, brandW);
            drawFittedText(g2, String.valueOf(Math.max(1, payment.getQuantity())), qtyX, rowY, qtyW);
            drawFittedText(g2, money(payment.getUnitPrice()), unitX, rowY, unitW);
            drawFittedText(g2, money(payment.getLineTotal()), totalX, rowY, totalW);

            int sumY = tableY + 126;
            drawPair(g2, x, sumY, labelW, valueW, "Subtotal:", money(payment.getLineTotal()));
            drawPair(g2, x, sumY + 26, labelW, valueW, "Tax (10%):", money(payment.getLineTotal() * 0.10));
            if (payment.getDiscountAmount() > 0) {
                drawPair(g2, x, sumY + 52, labelW, valueW, "Discount:", "-" + money(payment.getDiscountAmount()));
            }
            drawPair(g2, rightCol, sumY, labelW, valueW, "Method:", payment.getPaymentMethod());
            drawPair(g2, rightCol, sumY + 26, labelW, valueW, "Status:", displayStatus(payment.getPaymentStatus()));
            drawPair(g2, rightCol, sumY + 52, labelW, valueW, "Paid:", money(payment.getFinalAmount()));

            g2.setColor(new Color(255, 255, 255, 36));
            g2.drawLine(x, h - 58, w - x, h - 58);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g2.setColor(MUTED);
            drawCentered(g2, "Thank you for shopping with AdrenaSport", w / 2, h - 32);
            g2.dispose();
        }

        private void drawPair(Graphics2D g2, int x, int y, int labelWidth, int valueWidth, String label, String value) {
            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            g2.setColor(TEXT);
            drawFittedText(g2, label, x, y, labelWidth);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g2.setColor(new Color(220, 222, 226));
            drawFittedText(g2, value, x + labelWidth + 4, y, valueWidth);
        }

        private void drawRightText(Graphics2D g2, String text, int right, int y, int maxWidth) {
            String fitted = fitText(g2, text, maxWidth);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(fitted, right - fm.stringWidth(fitted), y);
        }

        private void drawFittedText(Graphics2D g2, String value, int x, int y, int maxWidth) {
            g2.drawString(fitText(g2, value, maxWidth), x, y);
        }

        private String fitText(Graphics2D g2, String value, int maxWidth) {
            String text = value == null || value.isBlank() ? "-" : value;
            FontMetrics fm = g2.getFontMetrics();
            if (fm.stringWidth(text) <= maxWidth) {
                return text;
            }
            String suffix = "...";
            int suffixWidth = fm.stringWidth(suffix);
            int end = text.length();
            while (end > 0 && fm.stringWidth(text.substring(0, end)) + suffixWidth > maxWidth) {
                end--;
            }
            return end <= 0 ? suffix : text.substring(0, end) + suffix;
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

    private static void paintButtonText(Graphics2D g2, JButton button) {
        g2.setFont(button.getFont());
        g2.setColor(button.getForeground());
        FontMetrics fm = g2.getFontMetrics();
        int x = (button.getWidth() - fm.stringWidth(button.getText())) / 2;
        int y = (button.getHeight() - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(button.getText(), x, y);
    }

    private static class PaymentsTableRenderer extends DefaultTableCellRenderer {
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
            if (column == 2) {
                label.setForeground(GREEN);
                label.setFont(new Font("Segoe UI", Font.BOLD, 12));
            }
            if (column == 3) {
                String status = String.valueOf(value);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                if (status.equalsIgnoreCase("Completed") || status.equalsIgnoreCase("Approved")) {
                    label.setForeground(GREEN);
                } else if (status.equalsIgnoreCase("Failed") || status.equalsIgnoreCase("Cancelled")) {
                    label.setForeground(HOT_RED);
                } else {
                    label.setForeground(GOLD);
                }
                label.setFont(new Font("Segoe UI", Font.BOLD, 12));
            } else if (column == 6) {
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setForeground(Color.WHITE);
                label.setBackground(selected ? new Color(104, 18, 25) : new Color(84, 16, 21));
                label.setFont(new Font("Segoe UI", Font.BOLD, 11));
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

    private static void drawCentered(Graphics2D g2, String text, int cx, int y) {
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, cx - fm.stringWidth(text) / 2, y);
    }

    private static String money(double value) {
        return String.format("%.2f", value);
    }

    private static String limit(String value, int size) {
        if (value == null || value.length() <= size) {
            return value == null ? "-" : value;
        }
        return value.substring(0, Math.max(0, size - 3)) + "...";
    }

    private static Image loadImage(String name) {
        URL resource = CustomerPaymentsPanel.class.getResource("/adrenasport/assets/" + name);
        if (resource != null) {
            return new ImageIcon(resource).getImage();
        }
        File file = new File("src/adrenasport/assets/" + name);
        return file.exists() ? new ImageIcon(file.getAbsolutePath()).getImage() : null;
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
            out.append(center(806, 13, true, "ADRENASPORT"));
            out.append(center(789, 11, true, "================ INVOICE ================"));
            out.append(pair(742, "Invoice ID:", safe(p.getInvoiceNumber())));
            out.append(pair(720, "Order ID:", String.valueOf(p.getOrderId())));
            out.append(pair(698, "Date:", safe(p.getPaymentDate())));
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
            if (discount > 0) {
                out.append(pair(428, "Discount:", "-" + money(discount)));
            }
            out.append(pair(406, "Total:", money(total)));
            out.append(summaryRight(472, "Payment Method:", safe(p.getPaymentMethod())));
            out.append(summaryRight(450, "Payment Status:", safe(p.getPaymentStatus())));
            out.append(summaryRight(428, "Amount Paid:", money(p.getFinalAmount())));
            out.append(center(362, 9, true, "Payment Date:"));
            out.append(center(342, 9, false, safe(p.getPaymentDate())));
            out.append(center(68, 8, false, "Thank you for shopping with AdrenaSport."));
            return out.toString();
        }

        private static String pair(int y, String label, String value) {
            return text(55, y, 8, true, label) + text(145, y, 8, false, value);
        }

        private static String summaryRight(int y, String label, String value) {
            return text(320, y, 8, true, label) + text(430, y, 8, false, value);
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

        private static double round(double value) {
            return Math.round(value * 100.0) / 100.0;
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
