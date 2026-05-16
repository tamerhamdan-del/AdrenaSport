package adrenasport.view;

import adrenasport.dao.EmployeeDAO;
import adrenasport.model.EmployeeRecord;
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

public class EmployeeManagementPanel extends JPanel {

    private static final Color RED = new Color(232, 32, 32);
    private static final Color RED_HOT = new Color(255, 54, 72);
    private static final Color CARD = new Color(18, 18, 18, 226);
    private static final Color FIELD = new Color(14, 16, 19);
    private static final Color FIELD_LINE = new Color(72, 74, 82);
    private static final Color TEXT = new Color(240, 240, 240);
    private static final Color MUTED = new Color(166, 168, 174);
    private static final Image EMPLOYEE_RUNNERS = loadImage("employee-runners.png");
    private static final String LIST_PAGE = "LIST_PAGE";
    private static final String FORM_PAGE = "FORM_PAGE";

    private final Runnable backAction;
    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final CardLayout pageLayout = new CardLayout();
    private final JPanel pages = new JPanel(pageLayout);
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final List<EmployeeRecord> currentEmployees = new ArrayList<>();

    private final JComboBox<String> searchTypeBox =
            new JComboBox<>(new String[]{"Name", "ID", "Email", "Phone Number"});
    private final PlaceholderField searchField =
            new PlaceholderField("Enter search value...");
    private final JComboBox<String> sortFieldBox =
            new JComboBox<>(new String[]{"Employee ID", "Full Name", "Age", "Email", "Phone", "Gender", "Position", "Salary", "Date"});
    private final JComboBox<String> sortOrderBox =
            new JComboBox<>(new String[]{"Ascending", "Descending"});
    private final JComboBox<String> sortPositionBox =
            new JComboBox<>();
    private final JComboBox<String> genderFilter =
            new JComboBox<>(new String[]{"All Genders", "Male", "Female", "Other"});
    private final JComboBox<String> positionFilter =
            new JComboBox<>();

    public EmployeeManagementPanel(Runnable backAction) {
        this.backAction = backAction;
        setOpaque(false);
        setLayout(new BorderLayout(0, 12));
        setBorder(new EmptyBorder(26, 24, 26, 30));

        tableModel = new DefaultTableModel(
                new Object[]{"Employee ID", "Full Name", "Age", "Email", "Phone", "Gender", "Position", "Salary", "Date"},
                0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        buildUI();
        reloadPositions();
        loadEmployees();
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

        JLabel title = new JLabel("<html><span style='color:white'>EMPLOYEE </span>"
                + "<span style='color:#e82020'>MANAGEMENT</span></html>");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));

        JLabel subtitle = new JLabel("Manage all employees and system users.");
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
        panel.setPreferredSize(new Dimension(900, 106));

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
        GridBagConstraints sc = new GridBagConstraints();
        sc.gridy = 0;
        sc.insets = new Insets(0, 0, 0, 10);
        searchRow.add(new ComboShell(searchTypeBox, 124, 42), sc);
        sc.gridx = 1;
        sc.weightx = 1;
        sc.fill = GridBagConstraints.HORIZONTAL;
        searchRow.add(new FieldShell(searchField, 178, 42), sc);
        sc.gridx = 2;
        sc.weightx = 0;
        JButton searchButton = new RedButton("SEARCH");
        searchButton.setPreferredSize(new Dimension(112, 42));
        searchButton.addActionListener(e -> loadEmployees());
        searchRow.add(searchButton, sc);
        search.add(searchRow, BorderLayout.CENTER);

        gbc.gridx = 0;
        gbc.weightx = 0.85;
        panel.add(search, gbc);

        JPanel sort = new JPanel(new BorderLayout(10, 7));
        sort.setOpaque(false);
        JLabel sortLabel = label("SORT BY :");
        sortLabel.setForeground(RED_HOT);
        sort.add(sortLabel, BorderLayout.NORTH);

        JPanel sortRow = new JPanel(new GridLayout(1, 4, 12, 0));
        sortRow.setOpaque(false);
        sortRow.add(new ComboShell(sortFieldBox, 150, 42));
        sortRow.add(new ComboShell(sortOrderBox, 150, 42));
        sortRow.add(new ComboShell(sortPositionBox, 150, 42));
        JButton sortButton = new DarkButton("SORT");
        sortButton.addActionListener(e -> loadEmployees());
        sortRow.add(sortButton);
        sort.add(sortRow, BorderLayout.CENTER);

        gbc.gridx = 1;
        gbc.weightx = 1.15;
        gbc.insets = new Insets(0, 0, 0, 0);
        panel.add(sort, gbc);

        return panel;
    }

    private JPanel createFilterPanel() {
        GlassPanel panel = new GlassPanel(18);
        panel.setLayout(new GridBagLayout());
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        panel.setPreferredSize(new Dimension(900, 96));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 18);

        JPanel gender = fieldWithLabel("Gender :", new ComboShell(genderFilter, 260, 42));
        gbc.gridx = 0;
        gbc.weightx = 0.8;
        panel.add(gender, gbc);

        JPanel position = fieldWithLabel("Position :", new ComboShell(positionFilter, 300, 42));
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(position, gbc);

        JButton apply = new RedButton("APPLY ALL FILTERS");
        apply.addActionListener(e -> loadEmployees());
        gbc.gridx = 2;
        gbc.weightx = 0.6;
        gbc.insets = new Insets(20, 12, 0, 0);
        panel.add(apply, gbc);

        return panel;
    }

    private JPanel fieldWithLabel(String text, JComponent field) {
        JPanel panel = new JPanel(new BorderLayout(10, 6));
        panel.setOpaque(false);
        panel.add(labelPlain(text), BorderLayout.WEST);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createActionBar() {
        JPanel row = new JPanel(new GridLayout(1, 5, 10, 0));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(900, 46));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        JButton add = new RedButton("+  ADD EMPLOYEE");
        add.addActionListener(e -> showEmployeeForm(null));
        row.add(add);

        JButton edit = new DarkButton("EDIT EMPLOYEE");
        edit.addActionListener(e -> editEmployee());
        row.add(edit);

        JButton delete = new DangerButton("DELETE EMPLOYEE");
        delete.addActionListener(e -> deleteEmployee());
        row.add(delete);

        JButton refresh = new DarkButton("REFRESH TABLE");
        refresh.addActionListener(e -> {
            reloadPositions();
            loadEmployees();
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

        table.setRowHeight(36);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowGrid(true);
        table.setGridColor(new Color(42, 43, 47));
        table.setBackground(new Color(8, 9, 11));
        table.setForeground(new Color(220, 220, 224));
        table.setSelectionBackground(new Color(118, 18, 27));
        table.setSelectionForeground(Color.WHITE);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setDefaultRenderer(Object.class, new DarkTableRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(90);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(62);
        table.getColumnModel().getColumn(3).setPreferredWidth(180);
        table.getColumnModel().getColumn(4).setPreferredWidth(120);
        table.getColumnModel().getColumn(5).setPreferredWidth(92);
        table.getColumnModel().getColumn(6).setPreferredWidth(128);
        table.getColumnModel().getColumn(7).setPreferredWidth(100);
        table.getColumnModel().getColumn(8).setPreferredWidth(110);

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

    private void reloadPositions() {
        Object selectedSortPosition = sortPositionBox.getSelectedItem();
        Object selectedFilterPosition = positionFilter.getSelectedItem();

        sortPositionBox.removeAllItems();
        sortPositionBox.addItem("All Positions");
        positionFilter.removeAllItems();
        positionFilter.addItem("All Positions");

        for (String position : employeeDAO.findPositions()) {
            sortPositionBox.addItem(position);
            positionFilter.addItem(position);
        }

        restoreComboSelection(sortPositionBox, selectedSortPosition);
        restoreComboSelection(positionFilter, selectedFilterPosition);

        styleCombo(searchTypeBox);
        styleCombo(sortFieldBox);
        styleCombo(sortOrderBox);
        styleCombo(sortPositionBox);
        styleCombo(genderFilter);
        styleCombo(positionFilter);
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

    private void loadEmployees() {
        currentEmployees.clear();
        currentEmployees.addAll(employeeDAO.findEmployees(
                String.valueOf(searchTypeBox.getSelectedItem()),
                valueOf(searchField),
                String.valueOf(genderFilter.getSelectedItem()),
                String.valueOf(positionFilter.getSelectedItem()),
                String.valueOf(sortFieldBox.getSelectedItem()),
                String.valueOf(sortOrderBox.getSelectedItem()),
                String.valueOf(sortPositionBox.getSelectedItem())
        ));

        tableModel.setRowCount(0);
        for (EmployeeRecord employee : currentEmployees) {
            tableModel.addRow(new Object[]{
                employee.getEmployeeId(),
                employee.getFullName(),
                employee.getAge(),
                employee.getEmail(),
                employee.getPhone(),
                employee.getGender(),
                employee.getPosition(),
                employee.getSalary(),
                employee.getHireDate()
            });
        }
    }

    public void refreshData() {
        reloadPositions();
        loadEmployees();
    }

    private void editEmployee() {
        EmployeeRecord selected = selectedEmployee();
        if (selected != null) {
            showEmployeeForm(selected);
        }
    }

    private void deleteEmployee() {
        EmployeeRecord selected = selectedEmployee();
        if (selected == null) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete employee: " + selected.getFullName() + "?",
                "Delete Employee",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        if (employeeDAO.deleteEmployee(selected.getEmployeeId())) {
            reloadPositions();
            loadEmployees();
            JOptionPane.showMessageDialog(this, "Employee deleted successfully.");
        } else {
            JOptionPane.showMessageDialog(this, "Could not delete employee.");
        }
    }

    private EmployeeRecord selectedEmployee() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an employee from the table.");
            return null;
        }
        return currentEmployees.get(table.convertRowIndexToModel(row));
    }

    private void showEmployeeForm(EmployeeRecord source) {
        EmployeeForm form = new EmployeeForm(source);
        form.saveButton.addActionListener(e -> {
            EmployeeRecord employee = form.toEmployee();
            if (employee == null) {
                return;
            }

            boolean success;
            if (source == null) {
                success = employeeDAO.addEmployee(employee);
            } else {
                employee.setEmployeeId(source.getEmployeeId());
                success = employeeDAO.updateEmployee(employee);
            }

            if (success) {
                clearFilters();
                reloadPositions();
                loadEmployees();
                showEmployeeList();
                JOptionPane.showMessageDialog(this,
                        source == null ? "Employee added successfully." : "Employee updated successfully.");
            } else {
                JOptionPane.showMessageDialog(this,
                        "Could not save employee. Check if the email already exists.");
            }
        });
        form.cancelButton.addActionListener(e -> showEmployeeList());

        JPanel formPage = createEmployeeFormPage(form, source == null, source);
        removePage(FORM_PAGE);
        pages.add(formPage, FORM_PAGE);
        pageLayout.show(pages, FORM_PAGE);
    }

    private JPanel createEmployeeFormPage(EmployeeForm form, boolean addMode, EmployeeRecord source) {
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
                ? "<html><span style='color:white'>ADD </span><span style='color:#e82020'>EMPLOYEE</span></html>"
                : "<html><span style='color:white'>EDIT </span><span style='color:#e82020'>EMPLOYEE</span></html>");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        JLabel subtitle = new JLabel(addMode
                ? "Enter employee details and save them to the system."
                : "Update employee #" + source.getEmployeeId() + " information, then save changes.");
        subtitle.setForeground(new Color(212, 214, 220));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        text.add(title, BorderLayout.NORTH);
        text.add(subtitle, BorderLayout.CENTER);

        JButton back = new DarkButton("BACK TO EMPLOYEES");
        back.setPreferredSize(new Dimension(190, 42));
        back.addActionListener(e -> showEmployeeList());

        header.add(text, BorderLayout.WEST);
        header.add(back, BorderLayout.EAST);
        page.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        GlassPanel card = new GlassPanel(20);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(8, 10, 8, 10));
        card.setPreferredSize(new Dimension(760, 620));
        card.setMinimumSize(new Dimension(760, 620));
        card.add(form, BorderLayout.CENTER);
        center.add(card);
        page.add(center, BorderLayout.CENTER);
        return page;
    }

    private void showEmployeeList() {
        pageLayout.show(pages, LIST_PAGE);
    }

    private void clearFilters() {
        searchField.setText("");
        genderFilter.setSelectedIndex(0);
        positionFilter.setSelectedIndex(0);
        sortPositionBox.setSelectedIndex(0);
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

    private String valueOf(JTextField field) {
        return field.getText() == null ? "" : field.getText().trim();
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
                int start = 12 + i * 12;
                int end = w - 98 - i * 7;
                g2.setColor(new Color(232, 32, 32, 18 + i * 5));
                g2.drawLine(start, y, Math.max(start + 28, end), y);
            }

            g2.setPaint(new LinearGradientPaint(w - 185, 0, w, h,
                    new float[]{0f, 1f},
                    new Color[]{new Color(232, 32, 32, 0), new Color(232, 32, 32, 44)}));
            g2.fillRoundRect(w - 190, 6, 178, h - 12, 18, 18);

            g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(232, 32, 32, 125));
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

    private static class EmployeeForm extends JPanel {

        private final PlaceholderField firstName = new PlaceholderField("First name");
        private final PlaceholderField lastName = new PlaceholderField("Last name");
        private final PlaceholderField email = new PlaceholderField("Email address");
        private final PlaceholderField password = new PlaceholderField("Password");
        private final PlaceholderField phone = new PlaceholderField("Phone number");
        private final JComboBox<String> gender = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        private final PlaceholderField birthDate = new PlaceholderField("Birth date: yyyy-mm-dd");
        private final PlaceholderField position = new PlaceholderField("Position");
        private final PlaceholderField salary = new PlaceholderField("Salary");
        private final PlaceholderField hireDate = new PlaceholderField("Hire date: yyyy-mm-dd");
        private final JButton saveButton = new RedButton("SAVE EMPLOYEE");
        private final JButton cancelButton = new DarkButton("CANCEL");

        EmployeeForm(EmployeeRecord employee) {
            setLayout(new GridBagLayout());
            setOpaque(false);
            setBorder(new EmptyBorder(24, 28, 24, 28));
            setPreferredSize(new Dimension(690, 570));
            styleCombo(gender);

            if (employee != null) {
                firstName.setText(employee.getFirstName());
                lastName.setText(employee.getLastName());
                email.setText(employee.getEmail());
                password.setText(employee.getPassword());
                phone.setText(employee.getPhone());
                gender.setSelectedItem(employee.getGender());
                birthDate.setText(employee.getBirthDate());
                position.setText(employee.getPosition());
                salary.setText(String.valueOf(employee.getSalary()));
                hireDate.setText(employee.getHireDate());
            } else {
                birthDate.setText("2000-01-01");
                hireDate.setText(String.valueOf(java.time.LocalDate.now()));
            }

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.weightx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;

            addTitle(employee == null ? "ADD EMPLOYEE" : "EDIT EMPLOYEE", gbc);
            addRow(gbc, 2, "First Name", firstName, "Last Name", lastName);
            addSingle(gbc, 4, "Email", email);
            addRow(gbc, 6, "Password", password, "Phone", phone);
            addRow(gbc, 8, "Gender", gender, "Birth Date", birthDate);
            addRow(gbc, 10, "Position", position, "Salary", salary);
            addSingle(gbc, 12, "Hire Date", hireDate);

            JPanel actions = new JPanel(new GridLayout(1, 2, 12, 0));
            actions.setOpaque(false);
            actions.add(saveButton);
            actions.add(cancelButton);
            gbc.gridx = 0;
            gbc.gridy = 14;
            gbc.gridwidth = 2;
            gbc.insets = new Insets(12, 0, 0, 0);
            add(actions, gbc);
        }

        private void addTitle(String text, GridBagConstraints gbc) {
            JLabel title = new JLabel(text, SwingConstants.CENTER);
            title.setForeground(RED_HOT);
            title.setFont(new Font("Segoe UI", Font.BOLD, 22));
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.gridwidth = 2;
            gbc.insets = new Insets(0, 0, 18, 0);
            add(title, gbc);
        }

        private void addRow(GridBagConstraints gbc, int row, String leftLabel, JComponent left,
                            String rightLabel, JComponent right) {
            gbc.gridwidth = 1;
            gbc.gridy = row;
            gbc.insets = new Insets(row == 2 ? 0 : 4, 0, 5, 8);
            gbc.gridx = 0;
            add(formLabel(leftLabel), gbc);
            gbc.gridx = 1;
            gbc.insets = new Insets(row == 2 ? 0 : 4, 8, 5, 0);
            add(formLabel(rightLabel), gbc);

            gbc.gridy = row + 1;
            gbc.gridx = 0;
            gbc.insets = new Insets(0, 0, 8, 8);
            add(wrapField(left), gbc);
            gbc.gridx = 1;
            gbc.insets = new Insets(0, 8, 8, 0);
            add(wrapField(right), gbc);
        }

        private void addSingle(GridBagConstraints gbc, int row, String text, JComponent field) {
            gbc.gridx = 0;
            gbc.gridy = row;
            gbc.gridwidth = 2;
            gbc.insets = new Insets(row == 4 ? 0 : 4, 0, 5, 0);
            add(formLabel(text), gbc);
            gbc.gridy = row + 1;
            gbc.insets = new Insets(0, 0, 8, 0);
            add(wrapField(field), gbc);
        }

        private JLabel formLabel(String text) {
            JLabel label = new JLabel(text);
            label.setForeground(TEXT);
            label.setFont(new Font("Segoe UI", Font.BOLD, 12));
            return label;
        }

        private FieldShell wrapField(JComponent component) {
            return new FieldShell(component, 305, 40);
        }

        EmployeeRecord toEmployee() {
            if (firstName.getText().trim().isEmpty()
                    || lastName.getText().trim().isEmpty()
                    || email.getText().trim().isEmpty()
                    || password.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name, email, and password are required.");
                return null;
            }

            try {
                EmployeeRecord employee = new EmployeeRecord();
                employee.setFirstName(firstName.getText().trim());
                employee.setLastName(lastName.getText().trim());
                employee.setEmail(email.getText().trim());
                employee.setPassword(password.getText().trim());
                employee.setPhone(phone.getText().trim());
                employee.setGender(String.valueOf(gender.getSelectedItem()));
                employee.setBirthDate(birthDate.getText().trim());
                employee.setPosition(position.getText().trim());
                employee.setSalary(Double.parseDouble(salary.getText().trim()));
                employee.setHireDate(hireDate.getText().trim());
                java.sql.Date.valueOf(employee.getBirthDate());
                java.sql.Date.valueOf(employee.getHireDate());
                return employee;
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this,
                        "Salary must be a number, and dates must use yyyy-mm-dd.");
                return null;
            }
        }
    }

    private static Image loadImage(String name) {
        URL resource = EmployeeManagementPanel.class.getResource("/adrenasport/assets/" + name);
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
