package adrenasport.view;

import adrenasport.dao.ReportDAO;
import adrenasport.model.OrderReportRecord;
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
import java.awt.Image;
import java.awt.Insets;
import java.awt.LinearGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.print.PrinterException;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.ImageIcon;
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
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class ReportManagementPanel extends JPanel {

    private static final Color RED = new Color(232, 32, 32);
    private static final Color RED_HOT = new Color(255, 54, 72);
    private static final Color CARD = new Color(18, 18, 18, 226);
    private static final Color FIELD = new Color(14, 16, 19);
    private static final Color FIELD_LINE = new Color(72, 74, 82);
    private static final Color TEXT = new Color(240, 240, 240);
    private static final Color MUTED = new Color(166, 168, 174);
    private static final Image REPORT_LINES = loadImage("report-lines.png");

    private final Runnable backAction;
    private final ReportDAO reportDAO = new ReportDAO();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final List<OrderReportRecord> currentRows = new ArrayList<>();

    private final PlaceholderField startDateField = new PlaceholderField("Start date");
    private final PlaceholderField endDateField = new PlaceholderField("End date");
    private final JComboBox<String> statusBox =
            new JComboBox<>(new String[]{"All Status", "Completed", "Cancelled", "Pending", "Binding"});
    private final PlaceholderField searchField =
            new PlaceholderField("Search by Order ID or Customer Name...");
    private JLabel totalOrdersLabel;

    public ReportManagementPanel(Runnable backAction) {
        this.backAction = backAction;
        setOpaque(false);
        setLayout(new BorderLayout(0, 12));
        setBorder(new EmptyBorder(26, 24, 26, 30));

        startDateField.setText("2025-01-01");
        endDateField.setText("2025-12-31");

        tableModel = new DefaultTableModel(
                new Object[]{"Order ID", "Customer Name", "Product Name", "Quantity", "Price (USD)", "Total (USD)", "Status", "Order Date"},
                0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        buildUI();
        loadReport();
    }

    private void buildUI() {
        add(createHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(createControlPanel(), BorderLayout.NORTH);

        JPanel lower = new JPanel(new BorderLayout(0, 12));
        lower.setOpaque(false);
        lower.add(createActionBar(), BorderLayout.NORTH);
        lower.add(createReportTablePanel(), BorderLayout.CENTER);
        body.add(lower, BorderLayout.CENTER);

        add(body, BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        HeaderPanel header = new HeaderPanel();
        header.setLayout(new BorderLayout(20, 0));
        header.setBorder(new EmptyBorder(20, 26, 20, 24));

        JPanel text = new JPanel(new BorderLayout(0, 5));
        text.setOpaque(false);

        JLabel title = new JLabel("<html><span style='color:white'>REPORT </span>"
                + "<span style='color:#e82020'>MANAGEMENT</span></html>");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));

        JLabel subtitle = new JLabel("View and export all customer orders report.");
        subtitle.setForeground(new Color(212, 214, 220));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        text.add(title, BorderLayout.NORTH);
        text.add(subtitle, BorderLayout.CENTER);
        header.add(text, BorderLayout.WEST);
        header.add(new ReportArtPanel(), BorderLayout.EAST);
        return header;
    }

    private JPanel createControlPanel() {
        GlassPanel panel = new GlassPanel(16);
        panel.setLayout(new GridBagLayout());
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        panel.setPreferredSize(new Dimension(900, 112));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 18);

        JPanel dates = new JPanel(new BorderLayout(10, 7));
        dates.setOpaque(false);
        JLabel dateLabel = label("DATE RANGE :");
        dateLabel.setForeground(RED_HOT);
        dates.add(dateLabel, BorderLayout.NORTH);
        JPanel dateRow = new JPanel(new GridBagLayout());
        dateRow.setOpaque(false);
        GridBagConstraints dc = new GridBagConstraints();
        dc.gridy = 0;
        dc.insets = new Insets(0, 0, 0, 8);
        dateRow.add(new FieldShell(startDateField, 145, 42), dc);
        dc.gridx = 1;
        JLabel dash = new JLabel("-", SwingConstants.CENTER);
        dash.setForeground(MUTED);
        dash.setPreferredSize(new Dimension(18, 42));
        dateRow.add(dash, dc);
        dc.gridx = 2;
        dateRow.add(new FieldShell(endDateField, 145, 42), dc);
        dates.add(dateRow, BorderLayout.CENTER);
        gbc.gridx = 0;
        gbc.weightx = 0.8;
        panel.add(dates, gbc);

        JPanel status = new JPanel(new BorderLayout(10, 7));
        status.setOpaque(false);
        JLabel statusLabel = label("STATUS :");
        statusLabel.setForeground(RED_HOT);
        status.add(statusLabel, BorderLayout.NORTH);
        status.add(new ComboShell(statusBox, 170, 42), BorderLayout.CENTER);
        gbc.gridx = 1;
        gbc.weightx = 0.42;
        panel.add(status, gbc);

        JPanel search = new JPanel(new BorderLayout(10, 7));
        search.setOpaque(false);
        JLabel searchLabel = label("SEARCH :");
        searchLabel.setForeground(RED_HOT);
        search.add(searchLabel, BorderLayout.NORTH);
        JPanel searchRow = new JPanel(new BorderLayout(10, 0));
        searchRow.setOpaque(false);
        searchRow.add(new FieldShell(searchField, 260, 42), BorderLayout.CENTER);
        JButton searchButton = new RedButton("SEARCH");
        searchButton.setPreferredSize(new Dimension(106, 42));
        searchButton.addActionListener(e -> loadReport());
        searchRow.add(searchButton, BorderLayout.EAST);
        search.add(searchRow, BorderLayout.CENTER);
        gbc.gridx = 2;
        gbc.weightx = 1;
        panel.add(search, gbc);

        JButton generate = new RedButton("GENERATE REPORT");
        generate.addActionListener(e -> {
            loadReport();
            JOptionPane.showMessageDialog(this, "Report generated successfully.");
        });
        gbc.gridx = 3;
        gbc.weightx = 0.45;
        gbc.insets = new Insets(22, 6, 0, 0);
        panel.add(generate, gbc);

        return panel;
    }

    private JPanel createActionBar() {
        JPanel row = new JPanel(new GridLayout(1, 5, 10, 0));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(900, 46));

        JButton pdf = new RedButton("DOWNLOAD PDF");
        pdf.addActionListener(e -> downloadPdf());
        row.add(pdf);

        JButton print = new DarkButton("PRINT REPORT");
        print.addActionListener(e -> printReport());
        row.add(print);

        JButton excel = new DarkButton("EXPORT EXCEL");
        excel.addActionListener(e -> exportExcelCsv());
        row.add(excel);

        JButton refresh = new DarkButton("REFRESH");
        refresh.addActionListener(e -> loadReport());
        row.add(refresh);

        JButton back = new DarkButton("BACK");
        back.addActionListener(e -> backAction.run());
        row.add(back);

        return row;
    }

    private JPanel createReportTablePanel() {
        GlassPanel panel = new GlassPanel(16);
        panel.setLayout(new BorderLayout(0, 10));
        panel.setBorder(new EmptyBorder(14, 14, 0, 14));

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        JLabel title = new JLabel("ALL ORDERS REPORT");
        title.setForeground(TEXT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        totalOrdersLabel = new JLabel("Total Orders : 0", SwingConstants.RIGHT);
        totalOrdersLabel.setForeground(RED_HOT);
        totalOrdersLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleRow.add(title, BorderLayout.WEST);
        titleRow.add(totalOrdersLabel, BorderLayout.EAST);
        panel.add(titleRow, BorderLayout.NORTH);

        table.setRowHeight(34);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowGrid(true);
        table.setGridColor(new Color(42, 43, 47));
        table.setBackground(new Color(8, 9, 11));
        table.setForeground(new Color(220, 220, 224));
        table.setSelectionBackground(new Color(118, 18, 27));
        table.setSelectionForeground(Color.WHITE);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setDefaultRenderer(Object.class, new DarkTableRenderer());
        table.getColumnModel().getColumn(6).setCellRenderer(new StatusRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(95);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(190);
        table.getColumnModel().getColumn(3).setPreferredWidth(85);
        table.getColumnModel().getColumn(4).setPreferredWidth(105);
        table.getColumnModel().getColumn(5).setPreferredWidth(105);
        table.getColumnModel().getColumn(6).setPreferredWidth(120);
        table.getColumnModel().getColumn(7).setPreferredWidth(150);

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

    private void loadReport() {
        currentRows.clear();
        currentRows.addAll(reportDAO.findOrderReport(
                valueOf(startDateField),
                valueOf(endDateField),
                String.valueOf(statusBox.getSelectedItem()),
                valueOf(searchField)
        ));

        tableModel.setRowCount(0);
        for (OrderReportRecord row : currentRows) {
            tableModel.addRow(new Object[]{
                "#" + row.getOrderId(),
                row.getCustomerName(),
                row.getProductName(),
                row.getQuantity(),
                formatMoney(row.getPrice()),
                formatMoney(row.getTotal()),
                row.getStatus(),
                row.getOrderDate()
            });
        }

        int count = reportDAO.countOrders(
                valueOf(startDateField),
                valueOf(endDateField),
                String.valueOf(statusBox.getSelectedItem()),
                valueOf(searchField));
        totalOrdersLabel.setText("Total Orders : " + count);
    }

    private void downloadPdf() {
        if (currentRows.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No report data to export.");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Report PDF");
        chooser.setFileFilter(new FileNameExtensionFilter("PDF file", "pdf"));
        chooser.setSelectedFile(new File("adrenasport-orders-report.pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = withExtension(chooser.getSelectedFile(), ".pdf");
        try {
            SimplePdfExporter.export(file, currentRows);
            JOptionPane.showMessageDialog(this, "PDF report saved successfully.");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not export PDF: " + e.getMessage());
        }
    }

    private void printReport() {
        try {
            table.print(JTable.PrintMode.FIT_WIDTH);
        } catch (PrinterException e) {
            JOptionPane.showMessageDialog(this, "Could not print report: " + e.getMessage());
        }
    }

    private void exportExcelCsv() {
        if (currentRows.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No report data to export.");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Excel CSV");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV file", "csv"));
        chooser.setSelectedFile(new File("adrenasport-orders-report.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = withExtension(chooser.getSelectedFile(), ".csv");
        try (OutputStream out = new FileOutputStream(file)) {
            StringBuilder csv = new StringBuilder();
            csv.append("Order ID,Customer Name,Product Name,Quantity,Price (USD),Total (USD),Status,Order Date\n");
            for (OrderReportRecord row : currentRows) {
                csv.append(row.getOrderId()).append(',')
                        .append(csv(row.getCustomerName())).append(',')
                        .append(csv(row.getProductName())).append(',')
                        .append(row.getQuantity()).append(',')
                        .append(formatMoney(row.getPrice())).append(',')
                        .append(formatMoney(row.getTotal())).append(',')
                        .append(csv(row.getStatus())).append(',')
                        .append(csv(row.getOrderDate())).append('\n');
            }
            out.write(csv.toString().getBytes(StandardCharsets.UTF_8));
            JOptionPane.showMessageDialog(this, "Excel CSV exported successfully.");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not export CSV: " + e.getMessage());
        }
    }

    private File withExtension(File file, String extension) {
        return file.getName().toLowerCase().endsWith(extension) ? file
                : new File(file.getParentFile(), file.getName() + extension);
    }

    private String csv(String value) {
        String safe = value == null ? "" : value.replace("\"", "\"\"");
        return "\"" + safe + "\"";
    }

    private String valueOf(JTextField field) {
        return field.getText() == null ? "" : field.getText().trim();
    }

    private String formatMoney(double value) {
        return String.format("%.2f", value);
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
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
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
            g2.setPaint(new LinearGradientPaint(w - 380, 0, w, h,
                    new float[]{0f, 1f},
                    new Color[]{new Color(232, 32, 32, 0), new Color(232, 32, 32, 34)}));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class ReportArtPanel extends JPanel {
        ReportArtPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(390, 84));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();

            g2.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < 7; i++) {
                int y = 14 + i * 9;
                int start = 12 + i * 14;
                int end = w - 110 - i * 8;
                g2.setColor(new Color(232, 32, 32, 18 + i * 5));
                g2.drawLine(start, y, Math.max(start + 24, end), y);
            }

            g2.setPaint(new LinearGradientPaint(w - 185, 0, w, h,
                    new float[]{0f, 1f},
                    new Color[]{new Color(232, 32, 32, 0), new Color(232, 32, 32, 42)}));
            g2.fillRoundRect(w - 190, 6, 178, h - 12, 18, 18);

            drawReportLogo(g2, w - 116, h / 2 - 28, 1.18);
            g2.dispose();
        }

        private void drawReportLogo(Graphics2D g2, int x, int y, double scale) {
            Graphics2D c = (Graphics2D) g2.create();
            c.translate(x, y);
            c.scale(scale, scale);
            c.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            c.setColor(RED_HOT);

            c.drawRoundRect(0, 0, 48, 56, 5, 5);
            c.drawLine(34, 0, 48, 14);
            c.drawLine(34, 0, 34, 14);
            c.drawLine(34, 14, 48, 14);

            c.drawLine(10, 17, 27, 17);
            c.drawLine(10, 25, 36, 25);
            c.drawLine(10, 33, 22, 33);

            c.drawLine(10, 48, 10, 40);
            c.drawLine(20, 48, 20, 34);
            c.drawLine(30, 48, 30, 28);
            c.drawLine(40, 48, 40, 21);
            c.drawLine(10, 39, 20, 34);
            c.drawLine(20, 34, 30, 28);
            c.drawLine(30, 28, 40, 21);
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
            g2.setColor(new Color(232, 32, 32, hover ? 150 : 78));
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(w / 2 - 17, h - 8, w / 2 + 17, h - 8);
            paintText(g2);
            g2.dispose();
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
            setBorder(new EmptyBorder(0, 12, 0, 8));

            if (column == 6) {
                setHorizontalAlignment(SwingConstants.CENTER);
            } else {
                setHorizontalAlignment(SwingConstants.LEFT);
            }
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
            label.setBorder(new EmptyBorder(0, 12, 0, 8));
            return label;
        }
    }

    private static class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, selected, hasFocus, row, column);
            String status = value == null ? "" : String.valueOf(value);
            label.setText(status);
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setFont(new Font("Segoe UI", Font.BOLD, 11));
            label.setBorder(new EmptyBorder(0, 8, 0, 8));
            label.setOpaque(true);

            if (selected) {
                label.setBackground(new Color(118, 18, 27));
                label.setForeground(Color.WHITE);
                return label;
            }

            if ("Completed".equalsIgnoreCase(status)) {
                label.setBackground(new Color(24, 96, 42));
                label.setForeground(new Color(216, 255, 224));
            } else if ("Cancelled".equalsIgnoreCase(status) || "Cancel".equalsIgnoreCase(status)) {
                label.setBackground(new Color(112, 22, 28));
                label.setForeground(new Color(255, 222, 226));
            } else if ("Binding".equalsIgnoreCase(status)) {
                label.setBackground(new Color(68, 62, 122));
                label.setForeground(new Color(232, 229, 255));
            } else {
                label.setBackground(new Color(138, 86, 14));
                label.setForeground(new Color(255, 238, 210));
            }
            return label;
        }
    }

    private static Image loadImage(String name) {
        URL resource = ReportManagementPanel.class.getResource("/adrenasport/assets/" + name);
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

    private static class SimplePdfExporter {
        private static final int ROWS_PER_PAGE = 28;

        static void export(File file, List<OrderReportRecord> rows) throws IOException {
            List<String> objects = new ArrayList<>();
            List<Integer> pageObjectIds = new ArrayList<>();
            int pageCount = Math.max(1, (int) Math.ceil(rows.size() / (double) ROWS_PER_PAGE));
            int pagesObjectId = 2;
            int fontObjectId = 3;
            int nextObjectId = 4;

            objects.add("<< /Type /Catalog /Pages 2 0 R >>");
            objects.add("");
            objects.add("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>");

            for (int page = 0; page < pageCount; page++) {
                int pageObjectId = nextObjectId++;
                int contentObjectId = nextObjectId++;
                pageObjectIds.add(pageObjectId);
                String content = pageContent(rows, page);
                objects.add("<< /Type /Page /Parent " + pagesObjectId + " 0 R /MediaBox [0 0 842 595] "
                        + "/Resources << /Font << /F1 " + fontObjectId + " 0 R >> >> "
                        + "/Contents " + contentObjectId + " 0 R >>");
                objects.add("<< /Length " + content.getBytes(StandardCharsets.ISO_8859_1).length + " >>\nstream\n"
                        + content + "endstream");
            }

            StringBuilder kids = new StringBuilder();
            for (int id : pageObjectIds) {
                kids.append(id).append(" 0 R ");
            }
            objects.set(1, "<< /Type /Pages /Kids [" + kids + "] /Count " + pageObjectIds.size() + " >>");

            writePdf(file, objects);
        }

        private static String pageContent(List<OrderReportRecord> rows, int page) {
            StringBuilder out = new StringBuilder();
            out.append("BT /F1 18 Tf 40 555 Td (AdrenaSport Orders Report) Tj ET\n");
            out.append("BT /F1 9 Tf 40 535 Td (Order ID) Tj 105 0 Td (Customer) Tj 120 0 Td (Product) Tj 165 0 Td (Qty) Tj 45 0 Td (Price) Tj 65 0 Td (Total) Tj 70 0 Td (Status) Tj 80 0 Td (Date) Tj ET\n");
            out.append("0.7 w 40 528 m 802 528 l S\n");
            int start = page * ROWS_PER_PAGE;
            int end = Math.min(rows.size(), start + ROWS_PER_PAGE);
            int y = 512;
            for (int i = start; i < end; i++) {
                OrderReportRecord r = rows.get(i);
                out.append("BT /F1 8 Tf 40 ").append(y).append(" Td ")
                        .append(text("#" + r.getOrderId())).append(" Tj 65 0 Td ")
                        .append(text(limit(r.getCustomerName(), 18))).append(" Tj 120 0 Td ")
                        .append(text(limit(r.getProductName(), 24))).append(" Tj 165 0 Td ")
                        .append(text(String.valueOf(r.getQuantity()))).append(" Tj 45 0 Td ")
                        .append(text(String.format("%.2f", r.getPrice()))).append(" Tj 65 0 Td ")
                        .append(text(String.format("%.2f", r.getTotal()))).append(" Tj 70 0 Td ")
                        .append(text(r.getStatus())).append(" Tj 80 0 Td ")
                        .append(text(r.getOrderDate())).append(" Tj ET\n");
                y -= 16;
            }
            out.append("BT /F1 8 Tf 40 28 Td (Page ").append(page + 1).append(") Tj ET\n");
            return out.toString();
        }

        private static String text(String value) {
            String safe = value == null ? "" : value;
            safe = safe.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
            safe = safe.replaceAll("[^\\x20-\\x7E]", "?");
            return "(" + safe + ")";
        }

        private static String limit(String value, int length) {
            if (value == null) {
                return "";
            }
            return value.length() <= length ? value : value.substring(0, length - 3) + "...";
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
