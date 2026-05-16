package adrenasport.view;

import adrenasport.dao.JobApplicationDAO;
import adrenasport.model.JobApplication;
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
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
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

public class JobApplicationsPanel extends JPanel {

    private static final Color RED = new Color(232, 32, 32);
    private static final Color RED_HOT = new Color(255, 54, 72);
    private static final Color GREEN = new Color(35, 220, 95);
    private static final Color GOLD = new Color(238, 168, 34);
    private static final Color BLUE = new Color(52, 140, 220);
    private static final Color FIELD = new Color(14, 16, 19);
    private static final Color FIELD_LINE = new Color(72, 74, 82);
    private static final Color TEXT = new Color(240, 240, 240);
    private static final Color MUTED = new Color(166, 168, 174);

    private final Runnable backAction;
    private final Runnable employeesChanged;
    private final JobApplicationDAO jobApplicationDAO = new JobApplicationDAO();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final List<JobApplication> currentApplications = new ArrayList<>();

    private final JComboBox<String> searchTypeBox =
            new JComboBox<>(new String[]{"Applicant Name", "Email", "Phone", "Position", "ID"});
    private final PlaceholderField searchField = new PlaceholderField("Enter name...");
    private final JComboBox<String> statusFilter =
            new JComboBox<>(new String[]{"All Status", "Pending", "Accepted", "Rejected"});
    private final PlaceholderField fromDateField = new PlaceholderField("From date");
    private final PlaceholderField toDateField = new PlaceholderField("To date");
    private final JComboBox<String> sortFieldBox =
            new JComboBox<>(new String[]{"Date Applied", "Applicant Name", "Status", "Position", "ID"});
    private final JComboBox<String> sortOrderBox =
            new JComboBox<>(new String[]{"Descending", "Ascending"});

    private JLabel totalLabel;
    private JLabel pendingLabel;
    private JLabel acceptedLabel;
    private JLabel rejectedLabel;
    private JLabel reviewedRateCardLabel;
    private DonutChartPanel statusChart;
    private JLabel pendingOverviewLabel;
    private JLabel acceptedOverviewLabel;
    private JLabel rejectedOverviewLabel;
    private JLabel reviewRateLabel;
    private JobTrendPanel trendPanel;
    private PerformanceRingPanel performanceRing;
    private JLabel performanceSummaryLabel;
    private JLabel filteredQueueLabel;
    private JPanel positionListPanel;
    private JPanel recentActivityPanel;
    private JLabel detailName;
    private JTextArea detailEmail;
    private JTextArea detailPhone;
    private JTextArea detailPosition;
    private JTextArea detailExperience;
    private JTextArea detailDate;
    private StatusBadge detailStatus;
    private JTextArea detailNotes;

    public JobApplicationsPanel() {
        this(null, null);
    }

    public JobApplicationsPanel(Runnable backAction) {
        this(backAction, null);
    }

    public JobApplicationsPanel(Runnable backAction, Runnable employeesChanged) {
        this.backAction = backAction;
        this.employeesChanged = employeesChanged;
        setOpaque(false);
        setLayout(new BorderLayout(0, 12));
        setBorder(new EmptyBorder(22, 18, 22, 24));

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Applicant Name", "Email", "Phone", "Position Applied",
                    "Experience", "Date Applied", "Status", "Actions"},
                0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        buildUI();
        loadApplications();
    }

    private void buildUI() {
        JPanel dashboard = new JPanel(new BorderLayout(0, 14));
        dashboard.setOpaque(false);
        dashboard.add(createHeader(), BorderLayout.NORTH);
        dashboard.add(createDashboardGrid(), BorderLayout.CENTER);

        JScrollPane scrollPane = new JScrollPane(dashboard);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        scrollPane.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        scrollPane.getHorizontalScrollBar().setUI(new DarkScrollBarUI());
        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(18, 0));
        header.setOpaque(false);
        header.setPreferredSize(new Dimension(900, 68));

        JPanel text = new JPanel(new BorderLayout(0, 5));
        text.setOpaque(false);
        text.setBorder(new EmptyBorder(0, 2, 0, 0));

        JPanel title = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
        title.setOpaque(false);
        JLabel white = new JLabel("JOB ");
        white.setForeground(Color.WHITE);
        white.setFont(new Font("Segoe UI", Font.BOLD, 30));
        JLabel red = new JLabel("DASHBOARD");
        red.setForeground(RED_HOT);
        red.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.add(white);
        title.add(red);

        JLabel subtitle = new JLabel("Review applicants, track status, and move accepted candidates into the team.");
        subtitle.setForeground(new Color(212, 214, 220));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        text.add(title, BorderLayout.NORTH);
        text.add(subtitle, BorderLayout.CENTER);

        JPanel tools = new JPanel(new GridLayout(1, 2, 10, 0));
        tools.setOpaque(false);
        tools.setPreferredSize(new Dimension(330, 52));
        tools.add(createHeaderPill("May 12 - May 18, 2026", "calendar"));
        tools.add(createHeaderPill("3 Alerts", "clock"));

        header.add(text, BorderLayout.CENTER);
        header.add(tools, BorderLayout.EAST);
        return header;
    }

    private JPanel createHeaderPill(String text, String icon) {
        GlassPanel pill = new GlassPanel(12);
        pill.setLayout(new BorderLayout(8, 0));
        pill.setBorder(new EmptyBorder(8, 12, 8, 12));
        JLabel label = new JLabel(text);
        label.setForeground(new Color(226, 228, 233));
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        pill.add(new IconPanel(icon, RED_HOT), BorderLayout.WEST);
        pill.add(label, BorderLayout.CENTER);
        return pill;
    }

    private JPanel createKpiRow() {
        JPanel stats = new JPanel(new GridLayout(1, 5, 10, 0));
        stats.setOpaque(false);
        stats.setPreferredSize(new Dimension(900, 116));
        stats.add(createStatCard("TOTAL APPLICATIONS", "All submitted forms", RED_HOT, "users"));
        stats.add(createStatCard("PENDING REVIEW", "Awaiting decision", GOLD, "clock"));
        stats.add(createStatCard("ACCEPTED", "Moved to employees", GREEN, "accept"));
        stats.add(createStatCard("REJECTED", "Not selected", RED_HOT, "reject"));
        stats.add(createStatCard("REVIEWED RATE", "Accepted + rejected", BLUE, "analytics"));
        return stats;
    }

    private JPanel createStatCard(String title, String subtitle, Color accent, String icon) {
        GlassPanel card = new GlassPanel(10);
        card.setLayout(new BorderLayout(12, 4));
        card.setPreferredSize(new Dimension(210, 104));
        card.setBorder(new EmptyBorder(14, 16, 10, 14));

        JLabel value = new JLabel("0");
        value.setForeground(Color.WHITE);
        value.setFont(new Font("Segoe UI", Font.BOLD, 27));
        if (title.startsWith("TOTAL APPLICATIONS")) {
            totalLabel = value;
        } else if (title.startsWith("PENDING")) {
            pendingLabel = value;
        } else if (title.equals("ACCEPTED")) {
            acceptedLabel = value;
        } else if (title.equals("REJECTED")) {
            rejectedLabel = value;
        } else {
            reviewedRateCardLabel = value;
        }

        JPanel info = new JPanel(new GridLayout(3, 1, 0, 0));
        info.setOpaque(false);
        JLabel top = new JLabel(title);
        top.setForeground(new Color(226, 228, 233));
        top.setFont(new Font("Segoe UI", Font.BOLD, 10));
        JLabel bottom = new JLabel(subtitle);
        bottom.setForeground(accent);
        bottom.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        info.add(top);
        info.add(value);
        info.add(bottom);
        card.add(info, BorderLayout.CENTER);
        card.add(new IconPanel(icon, accent), BorderLayout.EAST);
        card.add(new SparklinePanel(accent), BorderLayout.SOUTH);
        return card;
    }

    private JPanel createDashboardGrid() {
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 12, 0);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 4;
        gbc.weightx = 1;
        gbc.weighty = 0;
        grid.add(createKpiRow(), gbc);

        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 0.50;
        gbc.weighty = 0.26;
        gbc.insets = new Insets(0, 0, 12, 10);
        grid.add(createTrendCard(), gbc);

        gbc.gridx = 2;
        gbc.gridwidth = 1;
        gbc.weightx = 0.25;
        grid.add(createReviewPerformanceCard(), gbc);

        gbc.gridx = 3;
        gbc.insets = new Insets(0, 0, 12, 0);
        grid.add(createStatusOverviewPanel(), gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.weightx = 0.50;
        gbc.weighty = 0.34;
        gbc.insets = new Insets(0, 0, 12, 10);
        grid.add(createTablePanel(), gbc);

        gbc.gridx = 2;
        gbc.gridwidth = 1;
        gbc.weightx = 0.25;
        grid.add(createPositionDemandCard(), gbc);

        gbc.gridx = 3;
        gbc.insets = new Insets(0, 0, 12, 0);
        grid.add(createRecentActivityCard(), gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.weightx = 0.50;
        gbc.weighty = 0.18;
        gbc.insets = new Insets(0, 0, 0, 10);
        grid.add(createFilterPanel(), gbc);

        gbc.gridx = 2;
        gbc.gridwidth = 1;
        gbc.weightx = 0.25;
        grid.add(createApplicantSpotlightPanel(), gbc);

        gbc.gridx = 3;
        gbc.insets = new Insets(0, 0, 0, 0);
        grid.add(createWorkflowPanel(), gbc);
        return grid;
    }

    private JPanel createTrendCard() {
        GlassPanel panel = new GlassPanel(14);
        panel.setLayout(new BorderLayout(0, 8));
        panel.setBorder(new EmptyBorder(14, 16, 14, 16));
        JPanel title = cardTitle("APPLICATION TREND", "Submitted vs reviewed flow");
        trendPanel = new JobTrendPanel();
        panel.add(title, BorderLayout.NORTH);
        panel.add(trendPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createReviewPerformanceCard() {
        GlassPanel panel = new GlassPanel(14);
        panel.setLayout(new BorderLayout(0, 8));
        panel.setBorder(new EmptyBorder(14, 16, 14, 16));
        panel.add(cardTitle("REVIEW VS HIRE", "Hiring conversion"), BorderLayout.NORTH);
        performanceRing = new PerformanceRingPanel();
        panel.add(performanceRing, BorderLayout.CENTER);
        performanceSummaryLabel = new JLabel("0 accepted / 0 reviewed");
        performanceSummaryLabel.setForeground(MUTED);
        performanceSummaryLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        performanceSummaryLabel.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(performanceSummaryLabel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createPositionDemandCard() {
        GlassPanel panel = new GlassPanel(14);
        panel.setLayout(new BorderLayout(0, 10));
        panel.setBorder(new EmptyBorder(14, 16, 14, 16));
        panel.add(cardTitle("POSITIONS IN DEMAND", "Top requested roles"), BorderLayout.NORTH);
        positionListPanel = new JPanel(new GridLayout(5, 1, 0, 7));
        positionListPanel.setOpaque(false);
        panel.add(positionListPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createRecentActivityCard() {
        GlassPanel panel = new GlassPanel(14);
        panel.setLayout(new BorderLayout(0, 10));
        panel.setBorder(new EmptyBorder(14, 16, 14, 16));
        panel.add(cardTitle("RECENT ACTIVITY", "Latest applications"), BorderLayout.NORTH);
        recentActivityPanel = new JPanel(new GridLayout(4, 1, 0, 8));
        recentActivityPanel.setOpaque(false);
        panel.add(recentActivityPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createApplicantSpotlightPanel() {
        GlassPanel panel = new GlassPanel(14);
        panel.setLayout(new BorderLayout(0, 10));
        panel.setBorder(new EmptyBorder(14, 16, 14, 16));
        panel.add(cardTitle("SELECTED APPLICANT", "Profile snapshot"), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(12, 0));
        body.setOpaque(false);
        body.add(new AvatarPanel(), BorderLayout.WEST);

        JPanel nameBlock = new JPanel(new GridBagLayout());
        nameBlock.setOpaque(false);
        detailName = detailLabel("-", 16, Color.WHITE, true);
        detailEmail = detailValueArea("-", 12, new Color(230, 232, 236), false);
        detailPhone = detailValueArea("-", 12, new Color(230, 232, 236), false);
        detailPosition = detailValueArea("-", 13, TEXT, true);
        detailExperience = detailValueArea("-", 13, TEXT, false);
        detailDate = detailValueArea("-", 13, TEXT, false);
        detailStatus = new StatusBadge("-");
        detailNotes = new JTextArea();
        detailNotes.setEditable(false);
        detailNotes.setLineWrap(true);
        detailNotes.setWrapStyleWord(true);
        detailNotes.setOpaque(false);
        detailNotes.setForeground(MUTED);
        detailNotes.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.insets = new Insets(0, 0, 4, 0);
        gbc.gridy = 0;
        nameBlock.add(detailName, gbc);
        gbc.gridy = 1;
        nameBlock.add(detailEmail, gbc);
        gbc.gridy = 2;
        nameBlock.add(detailPhone, gbc);
        gbc.gridy = 3;
        nameBlock.add(detailPosition, gbc);
        gbc.gridy = 4;
        nameBlock.add(detailStatus, gbc);
        gbc.gridy = 5;
        nameBlock.add(detailDate, gbc);
        gbc.gridy = 6;
        gbc.weighty = 1;
        nameBlock.add(detailNotes, gbc);

        body.add(nameBlock, BorderLayout.CENTER);
        panel.add(body, BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(1, 2, 8, 0));
        actions.setOpaque(false);
        JButton accept = new ActionButton("ACCEPT", "accept", GREEN);
        accept.addActionListener(e -> acceptSelected());
        JButton reject = new ActionButton("REJECT", "reject", RED_HOT);
        reject.addActionListener(e -> rejectSelected());
        actions.add(accept);
        actions.add(reject);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel cardTitle(String titleText, String subtitleText) {
        JPanel title = new JPanel(new BorderLayout(0, 2));
        title.setOpaque(false);
        JLabel titleLabel = new JLabel(titleText);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        JLabel subtitle = new JLabel(subtitleText);
        subtitle.setForeground(MUTED);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        title.add(titleLabel, BorderLayout.NORTH);
        title.add(subtitle, BorderLayout.SOUTH);
        return title;
    }

    private JPanel createFilterPanel() {
        GlassPanel panel = new GlassPanel(16);
        panel.setLayout(new GridBagLayout());
        panel.setPreferredSize(new Dimension(900, 104));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel search = labeledBlock("SEARCH BY :");
        JPanel searchRow = new JPanel(new GridBagLayout());
        searchRow.setOpaque(false);
        GridBagConstraints sc = new GridBagConstraints();
        sc.gridy = 0;
        sc.fill = GridBagConstraints.HORIZONTAL;
        sc.insets = new Insets(0, 0, 0, 8);
        sc.gridx = 0;
        searchRow.add(new ComboShell(searchTypeBox, 132, 40), sc);
        sc.gridx = 1;
        sc.weightx = 1;
        searchRow.add(new FieldShell(searchField, 160, 40), sc);
        sc.gridx = 2;
        sc.weightx = 0;
        JButton searchButton = new ActionButton("SEARCH", "search", RED_HOT);
        searchButton.addActionListener(e -> loadApplications());
        searchRow.add(searchButton, sc);
        search.add(searchRow, BorderLayout.CENTER);

        JPanel status = labeledBlock("FILTER BY STATUS :");
        status.add(new ComboShell(statusFilter, 132, 40), BorderLayout.CENTER);

        JPanel date = labeledBlock("FILTER BY DATE :");
        JPanel dateRow = new JPanel(new GridLayout(1, 2, 8, 0));
        dateRow.setOpaque(false);
        dateRow.add(new FieldShell(fromDateField, 160, 40));
        dateRow.add(new FieldShell(toDateField, 160, 40));
        date.add(dateRow, BorderLayout.CENTER);

        JPanel sort = labeledBlock("SORT BY :");
        JPanel sortRow = new JPanel(new GridLayout(1, 3, 8, 0));
        sortRow.setOpaque(false);
        sortRow.add(new ComboShell(sortFieldBox, 128, 40));
        sortRow.add(new ComboShell(sortOrderBox, 126, 40));
        JButton sortButton = new ActionButton("SORT", "sort", Color.WHITE);
        sortButton.addActionListener(e -> loadApplications());
        sortRow.add(sortButton);
        sort.add(sortRow, BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 14);
        gbc.gridx = 0;
        gbc.weightx = 0.34;
        panel.add(search, gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.15;
        panel.add(status, gbc);
        gbc.gridx = 2;
        gbc.weightx = 0.30;
        panel.add(date, gbc);
        gbc.gridx = 3;
        gbc.weightx = 0.21;
        gbc.insets = new Insets(0, 0, 0, 0);
        panel.add(sort, gbc);

        statusFilter.addActionListener(e -> loadApplications());
        return panel;
    }

    private JPanel labeledBlock(String title) {
        JPanel block = new JPanel(new BorderLayout(0, 7));
        block.setOpaque(false);
        JLabel label = new JLabel(title);
        label.setForeground(RED_HOT);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        block.add(label, BorderLayout.NORTH);
        return block;
    }

    private JPanel createActionBar() {
        JPanel bar = new JPanel(new GridLayout(1, 4, 10, 0));
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(700, 42));

        JButton view = new ActionButton("VIEW DETAILS", "view", Color.WHITE);
        view.addActionListener(e -> showSelectedDetails());
        JButton accept = new ActionButton("ACCEPT", "accept", GREEN);
        accept.addActionListener(e -> acceptSelected());
        JButton reject = new ActionButton("REJECT", "reject", RED_HOT);
        reject.addActionListener(e -> rejectSelected());
        JButton refresh = new ActionButton("REFRESH", "refresh", Color.WHITE);
        refresh.addActionListener(e -> loadApplications());

        bar.add(view);
        bar.add(accept);
        bar.add(reject);
        bar.add(refresh);
        return bar;
    }

    private JPanel createTablePanel() {
        GlassPanel panel = new GlassPanel(14);
        panel.setLayout(new BorderLayout(0, 10));
        panel.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel title = new JPanel(new BorderLayout());
        title.setOpaque(false);
        JLabel heading = new JLabel("APPLICATION QUEUE");
        heading.setForeground(Color.WHITE);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 16));
        JLabel hint = new JLabel("Select a row to review the applicant profile.");
        hint.setForeground(MUTED);
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        title.add(heading, BorderLayout.WEST);
        title.add(hint, BorderLayout.EAST);

        styleTable(table);
        table.getColumnModel().getColumn(7).setCellRenderer(new StatusRenderer());
        table.getColumnModel().getColumn(8).setCellRenderer(new ActionTextRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(52);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(180);
        table.getColumnModel().getColumn(4).setPreferredWidth(132);
        table.getColumnModel().getColumn(5).setPreferredWidth(94);
        table.getColumnModel().getColumn(8).setPreferredWidth(132);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateDetails(selectedApplication(false));
            }
        });

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        top.add(title, BorderLayout.NORTH);
        top.add(createActionBar(), BorderLayout.SOUTH);
        panel.add(top, BorderLayout.NORTH);
        panel.add(scroll(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createDetailsPanel() {
        JPanel wrap = new JPanel(new BorderLayout(0, 12));
        wrap.setOpaque(false);
        wrap.setPreferredSize(new Dimension(370, 620));

        GlassPanel details = new GlassPanel(14);
        details.setLayout(new BorderLayout(0, 10));
        details.setBorder(new EmptyBorder(16, 16, 16, 16));
        details.setPreferredSize(new Dimension(370, 330));

        JPanel title = new JPanel(new BorderLayout());
        title.setOpaque(false);
        JLabel heading = new JLabel("APPLICANT DETAILS");
        heading.setForeground(RED_HOT);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.add(heading, BorderLayout.WEST);
        details.add(title, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setOpaque(false);
        top.setBorder(new EmptyBorder(2, 0, 2, 0));
        top.add(new AvatarPanel(), BorderLayout.WEST);

        JPanel nameBlock = new JPanel(new GridBagLayout());
        nameBlock.setOpaque(false);
        detailName = detailLabel("-", 16, Color.WHITE, true);
        detailEmail = detailValueArea("-", 12, new Color(230, 232, 236), false);
        detailPhone = detailValueArea("-", 12, new Color(230, 232, 236), false);

        GridBagConstraints nameGbc = new GridBagConstraints();
        nameGbc.gridx = 0;
        nameGbc.fill = GridBagConstraints.HORIZONTAL;
        nameGbc.weightx = 1;
        nameGbc.insets = new Insets(0, 0, 2, 0);
        nameGbc.gridy = 0;
        nameBlock.add(detailName, nameGbc);
        nameGbc.gridy = 1;
        nameBlock.add(detailEmail, nameGbc);
        nameGbc.gridy = 2;
        nameBlock.add(detailPhone, nameGbc);
        top.add(nameBlock, BorderLayout.CENTER);
        body.add(top, BorderLayout.NORTH);

        JPanel facts = new JPanel(new GridBagLayout());
        facts.setOpaque(false);
        detailPosition = detailValueArea("-", 13, TEXT, true);
        detailExperience = detailValueArea("-", 13, TEXT, false);
        detailDate = detailValueArea("-", 13, TEXT, false);
        detailStatus = new StatusBadge("-");

        GridBagConstraints factsGbc = new GridBagConstraints();
        factsGbc.gridx = 0;
        factsGbc.fill = GridBagConstraints.HORIZONTAL;
        factsGbc.weightx = 1;
        factsGbc.insets = new Insets(0, 0, 8, 0);
        factsGbc.gridy = 0;
        facts.add(detailRow("Position Applied", detailPosition), factsGbc);
        factsGbc.gridy = 1;
        facts.add(detailRow("Experience", detailExperience), factsGbc);
        factsGbc.gridy = 2;
        facts.add(detailRow("Date Applied", detailDate), factsGbc);
        factsGbc.gridy = 3;
        factsGbc.insets = new Insets(0, 0, 0, 0);
        facts.add(detailRow("Status", detailStatus), factsGbc);
        body.add(facts, BorderLayout.CENTER);

        JPanel notesPanel = new JPanel(new BorderLayout(0, 6));
        notesPanel.setOpaque(false);
        JLabel notesTitle = new JLabel("EXPERIENCE NOTES :");
        notesTitle.setForeground(RED_HOT);
        notesTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        detailNotes = new JTextArea();
        detailNotes.setEditable(false);
        detailNotes.setLineWrap(true);
        detailNotes.setWrapStyleWord(true);
        detailNotes.setForeground(TEXT);
        detailNotes.setBackground(new Color(12, 14, 18));
        detailNotes.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        detailNotes.setRows(3);
        detailNotes.setBorder(new EmptyBorder(9, 10, 9, 10));
        notesPanel.add(notesTitle, BorderLayout.NORTH);
        notesPanel.add(detailNotes, BorderLayout.CENTER);
        body.add(notesPanel, BorderLayout.SOUTH);

        details.add(body, BorderLayout.CENTER);

        GlassPanel quick = new GlassPanel(14);
        quick.setLayout(new GridLayout(3, 1, 0, 10));
        quick.setBorder(new EmptyBorder(14, 14, 14, 14));
        quick.setPreferredSize(new Dimension(360, 164));

        JButton accept = new ActionButton("ACCEPT APPLICATION", "accept", GREEN);
        accept.addActionListener(e -> acceptSelected());
        JButton reject = new ActionButton("REJECT APPLICATION", "reject", RED_HOT);
        reject.addActionListener(e -> rejectSelected());
        JButton back = new ActionButton("BACK", "back", Color.WHITE);
        back.addActionListener(e -> {
            if (backAction != null) {
                backAction.run();
            }
        });
        quick.add(accept);
        quick.add(reject);
        quick.add(back);

        wrap.add(createStatusOverviewPanel(), BorderLayout.NORTH);
        wrap.add(details, BorderLayout.CENTER);
        wrap.add(quick, BorderLayout.SOUTH);
        return wrap;
    }

    private JPanel createStatusOverviewPanel() {
        GlassPanel panel = new GlassPanel(14);
        panel.setLayout(new BorderLayout(14, 0));
        panel.setPreferredSize(new Dimension(370, 164));
        panel.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel text = new JPanel(new BorderLayout(0, 8));
        text.setOpaque(false);

        JLabel title = new JLabel("REVIEW STATUS");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        text.add(title, BorderLayout.NORTH);

        JPanel legend = new JPanel(new GridLayout(3, 1, 0, 6));
        legend.setOpaque(false);
        pendingOverviewLabel = overviewLegend("Pending", GOLD);
        acceptedOverviewLabel = overviewLegend("Accepted", GREEN);
        rejectedOverviewLabel = overviewLegend("Rejected", RED_HOT);
        legend.add(pendingOverviewLabel);
        legend.add(acceptedOverviewLabel);
        legend.add(rejectedOverviewLabel);
        text.add(legend, BorderLayout.CENTER);

        reviewRateLabel = new JLabel("0% reviewed");
        reviewRateLabel.setForeground(MUTED);
        reviewRateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        text.add(reviewRateLabel, BorderLayout.SOUTH);

        statusChart = new DonutChartPanel();
        panel.add(statusChart, BorderLayout.WEST);
        panel.add(text, BorderLayout.CENTER);
        return panel;
    }

    private JLabel overviewLegend(String label, Color color) {
        JLabel value = new JLabel(label + " 0");
        value.setForeground(color);
        value.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return value;
    }

    private JLabel detailLabel(String text, int size, Color color, boolean bold) {
        JLabel label = new JLabel(text);
        label.setForeground(color);
        label.setFont(new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, size));
        return label;
    }

    private JTextArea detailValueArea(String text, int size, Color color, boolean bold) {
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setForeground(color);
        area.setFont(new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, size));
        area.setBorder(BorderFactory.createEmptyBorder());
        area.setRows(1);
        return area;
    }

    private JPanel detailRow(String title, JComponent value) {
        DetailInfoPanel row = new DetailInfoPanel();
        row.setLayout(new BorderLayout(0, 4));
        row.setBorder(new EmptyBorder(7, 9, 7, 9));

        JLabel label = new JLabel(title.toUpperCase());
        label.setForeground(RED_HOT);
        label.setFont(new Font("Segoe UI", Font.BOLD, 10));

        row.add(label, BorderLayout.NORTH);
        row.add(value, BorderLayout.CENTER);
        return row;
    }

    private JPanel createWorkflowPanel() {
        GlassPanel panel = new GlassPanel(14);
        panel.setLayout(new GridLayout(1, 4, 10, 0));
        panel.setPreferredSize(new Dimension(900, 94));
        panel.setBorder(new EmptyBorder(14, 16, 14, 16));
        panel.add(workflowStep("1", "User applies from Login", "briefcase", RED_HOT));
        panel.add(workflowStep("2", "Application appears here", "report", RED_HOT));
        panel.add(workflowStep("3", "Admin accepts or rejects", "accept", GREEN));
        panel.add(workflowStep("4", "Accepted applicant becomes employee", "users", Color.WHITE));
        return panel;
    }

    private JPanel workflowStep(String number, String text, String icon, Color accent) {
        JPanel step = new JPanel(new BorderLayout(10, 0));
        step.setOpaque(false);
        step.add(new IconPanel(icon, accent), BorderLayout.WEST);
        JLabel label = new JLabel("<html><span style='color:" + hex(accent) + "'>STEP " + number + "</span><br>"
                + "<span style='color:#d5d7dc'>" + text + "</span></html>");
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        step.add(label, BorderLayout.CENTER);
        return step;
    }

    private void loadApplications() {
        currentApplications.clear();
        currentApplications.addAll(jobApplicationDAO.findApplications(
                selected(searchTypeBox),
                valueOf(searchField),
                selected(statusFilter),
                valueOf(fromDateField),
                valueOf(toDateField),
                selected(sortFieldBox),
                selected(sortOrderBox)
        ));

        tableModel.setRowCount(0);
        for (JobApplication application : currentApplications) {
            tableModel.addRow(new Object[]{
                application.getApplicationId(),
                application.getFullName(),
                application.getEmail(),
                application.getPhone(),
                application.getPosition(),
                shortText(application.getExperience(), 14),
                format(application.getSubmittedAt()),
                application.getStatus(),
                "View   Accept   Reject"
            });
        }

        updateStats();
        if (!currentApplications.isEmpty()) {
            table.setRowSelectionInterval(0, 0);
            updateDetails(currentApplications.get(0));
        } else {
            updateDetails(null);
        }
    }

    public void refreshData() {
        loadApplications();
    }

    private void updateStats() {
        Map<String, Integer> stats = jobApplicationDAO.getStatusCounts();
        int total = stats.getOrDefault("Total", 0);
        int pending = stats.getOrDefault("Pending", 0);
        int accepted = stats.getOrDefault("Accepted", 0);
        int rejected = stats.getOrDefault("Rejected", 0);
        totalLabel.setText(String.valueOf(total));
        pendingLabel.setText(String.valueOf(pending));
        acceptedLabel.setText(String.valueOf(accepted));
        rejectedLabel.setText(String.valueOf(rejected));
        if (statusChart != null) {
            statusChart.setValues(pending, accepted, rejected);
        }
        if (pendingOverviewLabel != null) {
            pendingOverviewLabel.setText("Pending " + pending);
        }
        if (acceptedOverviewLabel != null) {
            acceptedOverviewLabel.setText("Accepted " + accepted);
        }
        if (rejectedOverviewLabel != null) {
            rejectedOverviewLabel.setText("Rejected " + rejected);
        }
        if (reviewRateLabel != null) {
            int reviewed = accepted + rejected;
            int rate = total == 0 ? 0 : Math.round(reviewed * 100f / total);
            reviewRateLabel.setText(rate + "% reviewed");
            if (reviewedRateCardLabel != null) {
                reviewedRateCardLabel.setText(rate + "%");
            }
            if (performanceRing != null) {
                int hireRate = reviewed == 0 ? 0 : Math.round(accepted * 100f / reviewed);
                performanceRing.setValue(hireRate);
            }
            if (performanceSummaryLabel != null) {
                performanceSummaryLabel.setText(accepted + " accepted / " + reviewed + " reviewed");
            }
        }
        if (trendPanel != null) {
            trendPanel.setApplications(currentApplications);
        }
        updatePositionDemand();
        updateRecentActivity();
    }

    private void updatePositionDemand() {
        if (positionListPanel == null) {
            return;
        }
        positionListPanel.removeAll();
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (JobApplication application : currentApplications) {
            String position = safe(application.getPosition());
            counts.put(position, counts.getOrDefault(position, 0) + 1);
        }
        if (counts.isEmpty()) {
            positionListPanel.add(metricRow("No applications yet", "0", FIELD_LINE));
        } else {
            counts.entrySet().stream()
                    .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                    .limit(5)
                    .forEach(entry -> positionListPanel.add(metricRow(entry.getKey(), String.valueOf(entry.getValue()), RED_HOT)));
        }
        while (positionListPanel.getComponentCount() < 5) {
            positionListPanel.add(metricRow("-", "-", FIELD_LINE));
        }
        positionListPanel.revalidate();
        positionListPanel.repaint();
    }

    private void updateRecentActivity() {
        if (recentActivityPanel == null) {
            return;
        }
        recentActivityPanel.removeAll();
        currentApplications.stream()
                .limit(4)
                .forEach(application -> recentActivityPanel.add(activityRow(application)));
        while (recentActivityPanel.getComponentCount() < 4) {
            recentActivityPanel.add(activityRow(null));
        }
        recentActivityPanel.revalidate();
        recentActivityPanel.repaint();
    }

    private JPanel metricRow(String label, String value, Color accent) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(5, 0, 5, 0));
        JLabel name = new JLabel(shortText(label, 24));
        name.setForeground(TEXT);
        name.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JLabel count = new JLabel(value);
        count.setForeground(accent);
        count.setFont(new Font("Segoe UI", Font.BOLD, 13));
        count.setHorizontalAlignment(SwingConstants.RIGHT);
        row.add(name, BorderLayout.CENTER);
        row.add(count, BorderLayout.EAST);
        return row;
    }

    private JPanel activityRow(JobApplication application) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(4, 0, 4, 0));
        String status = application == null ? "-" : safe(application.getStatus());
        Color color = "-".equals(status) ? FIELD_LINE : statusColor(status);
        row.add(new IconPanel(statusIcon(status), color), BorderLayout.WEST);

        JPanel text = new JPanel(new GridLayout(2, 1, 0, 0));
        text.setOpaque(false);
        JLabel title = new JLabel(application == null ? "No activity" : safe(application.getFullName()) + " - " + status);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JLabel sub = new JLabel(application == null ? "-" : safe(application.getPosition()) + " / " + format(application.getSubmittedAt()));
        sub.setForeground(MUTED);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        text.add(title);
        text.add(sub);
        row.add(text, BorderLayout.CENTER);
        return row;
    }

    private String statusIcon(String status) {
        if ("Accepted".equalsIgnoreCase(status)) {
            return "accept";
        }
        if ("Rejected".equalsIgnoreCase(status)) {
            return "reject";
        }
        return "clock";
    }

    private void showSelectedDetails() {
        JobApplication selected = selectedApplication(true);
        if (selected != null) {
            updateDetails(selected);
        }
    }

    private void updateDetails(JobApplication application) {
        if (application == null) {
            detailName.setText("-");
            detailEmail.setText("-");
            detailPhone.setText("-");
            detailPosition.setText("-");
            detailExperience.setText("-");
            detailDate.setText("-");
            detailStatus.setStatus("-");
            detailNotes.setText("");
            return;
        }

        detailName.setText(safe(application.getFullName()));
        detailEmail.setText(safe(application.getEmail()));
        detailPhone.setText(safe(application.getPhone()));
        detailPosition.setText(safe(application.getPosition()));
        detailExperience.setText(safe(application.getExperience()));
        detailDate.setText(format(application.getSubmittedAt()));
        detailStatus.setStatus(safe(application.getStatus()));
        detailNotes.setText(safe(application.getExperience()));
        detailNotes.setCaretPosition(0);
    }

    private void acceptSelected() {
        JobApplication selected = selectedApplication(true);
        if (selected == null) {
            return;
        }

        if ("Accepted".equalsIgnoreCase(selected.getStatus())) {
            JOptionPane.showMessageDialog(this, "This application is already accepted.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Accept " + selected.getFullName() + " and move applicant to Employee Management?",
                "Accept Application",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        String message = jobApplicationDAO.acceptApplication(selected.getApplicationId());
        if (message == null) {
            if (employeesChanged != null) {
                employeesChanged.run();
            }
            JOptionPane.showMessageDialog(this,
                    "Application accepted. Applicant was added to Employee Management.\nDefault password: 123456");
            loadApplications();
        } else {
            JOptionPane.showMessageDialog(this, message, "AdrenaSport", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void rejectSelected() {
        JobApplication selected = selectedApplication(true);
        if (selected == null) {
            return;
        }

        if ("Accepted".equalsIgnoreCase(selected.getStatus())) {
            JOptionPane.showMessageDialog(this,
                    "This applicant is already an employee. Remove or edit them from Employee Management if needed.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Reject application for " + selected.getFullName() + "?",
                "Reject Application",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        if (jobApplicationDAO.updateStatus(selected.getApplicationId(), "Rejected")) {
            JOptionPane.showMessageDialog(this, "Application marked as Rejected.");
            loadApplications();
        } else {
            JOptionPane.showMessageDialog(this, "Could not reject application.", "AdrenaSport",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private JobApplication selectedApplication(boolean warn) {
        int row = table.getSelectedRow();
        if (row < 0) {
            if (warn) {
                JOptionPane.showMessageDialog(this, "Please select an application first.");
            }
            return null;
        }

        int modelRow = table.convertRowIndexToModel(row);
        if (modelRow < 0 || modelRow >= currentApplications.size()) {
            return null;
        }
        return currentApplications.get(modelRow);
    }

    private void styleTable(JTable table) {
        table.setOpaque(false);
        table.setFillsViewportHeight(true);
        table.setRowHeight(34);
        table.setShowGrid(true);
        table.setGridColor(new Color(255, 255, 255, 16));
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(new Color(112, 24, 24, 176));
        table.setSelectionForeground(Color.WHITE);
        table.setForeground(new Color(218, 220, 224));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setBorder(BorderFactory.createEmptyBorder());

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(10, 40));
        header.setDefaultRenderer(new HeaderRenderer());

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setOpaque(true);
                setBorder(new EmptyBorder(0, 10, 0, 8));
                setHorizontalAlignment(column == 1 || column == 2 || column == 4
                        ? SwingConstants.LEFT : SwingConstants.CENTER);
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

    private String selected(JComboBox<String> box) {
        Object value = box.getSelectedItem();
        return value == null ? "" : value.toString();
    }

    private String valueOf(PlaceholderField field) {
        return field.isPlaceholderActive() ? "" : field.getText().trim();
    }

    private String shortText(String text, int max) {
        if (text == null) {
            return "";
        }
        return text.length() <= max ? text : text.substring(0, max) + "...";
    }

    private String safe(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    private String format(Timestamp timestamp) {
        return timestamp == null ? "-" : String.valueOf(timestamp).substring(0, 16);
    }

    private static Graphics2D quality(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g2;
    }

    private static String hex(Color color) {
        return String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue());
    }

    private static class SparklinePanel extends JPanel {
        private final Color accent;
        private final int[] points = {7, 14, 10, 19, 12, 16, 11, 22, 13, 17, 12};

        SparklinePanel(Color accent) {
            this.accent = accent;
            setOpaque(false);
            setPreferredSize(new Dimension(10, 24));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();
            int usableW = Math.max(1, w - 12);
            int step = usableW / Math.max(1, points.length - 1);
            Path2D line = new Path2D.Double();
            for (int i = 0; i < points.length; i++) {
                int x = 6 + i * step;
                int y = h - 3 - Math.min(h - 6, points[i]);
                if (i == 0) {
                    line.moveTo(x, y);
                } else {
                    line.lineTo(x, y);
                }
            }
            g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 52));
            g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(line);
            g2.setColor(accent);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(line);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class JobTrendPanel extends JPanel {
        private int[] submitted = new int[7];
        private int[] reviewed = new int[7];
        private final DateTimeFormatter labelFormat = DateTimeFormatter.ofPattern("E");

        JobTrendPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(420, 220));
        }

        void setApplications(List<JobApplication> applications) {
            submitted = new int[7];
            reviewed = new int[7];
            LocalDate today = LocalDate.now();
            for (JobApplication application : applications) {
                LocalDate submittedDate = toDate(application.getSubmittedAt());
                LocalDate reviewedDate = toDate(application.getReviewedAt());
                int submittedIndex = dayIndex(today, submittedDate);
                int reviewedIndex = dayIndex(today, reviewedDate);
                if (submittedIndex >= 0) {
                    submitted[submittedIndex]++;
                }
                if (reviewedIndex >= 0) {
                    reviewed[reviewedIndex]++;
                }
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();
            int left = 44;
            int right = 18;
            int top = 18;
            int bottom = 34;
            int plotW = Math.max(1, w - left - right);
            int plotH = Math.max(1, h - top - bottom);
            int max = 4;
            for (int value : submitted) {
                max = Math.max(max, value);
            }
            for (int value : reviewed) {
                max = Math.max(max, value);
            }

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g2.setColor(new Color(255, 255, 255, 24));
            for (int i = 0; i <= 4; i++) {
                int y = top + Math.round(plotH * i / 4f);
                g2.drawLine(left, y, left + plotW, y);
                g2.setColor(MUTED);
                String label = String.valueOf(Math.round(max * (4 - i) / 4f));
                g2.drawString(label, 14, y + 4);
                g2.setColor(new Color(255, 255, 255, 24));
            }

            drawTrend(g2, submitted, left, top, plotW, plotH, max, RED_HOT);
            drawTrend(g2, reviewed, left, top, plotW, plotH, max, GREEN);

            LocalDate start = LocalDate.now().minusDays(6);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            for (int i = 0; i < 7; i++) {
                int x = left + Math.round(plotW * i / 6f);
                String label = start.plusDays(i).format(labelFormat);
                g2.setColor(i == 6 ? Color.WHITE : MUTED);
                g2.drawString(label, x - 10, h - 10);
            }

            drawLegend(g2, left, 4, "Submitted", RED_HOT);
            drawLegend(g2, left + 95, 4, "Reviewed", GREEN);
            g2.dispose();
            super.paintComponent(g);
        }

        private void drawTrend(Graphics2D g2, int[] values, int left, int top, int plotW, int plotH,
                               int max, Color color) {
            Path2D path = new Path2D.Double();
            for (int i = 0; i < values.length; i++) {
                int x = left + Math.round(plotW * i / 6f);
                int y = top + plotH - Math.round(plotH * values[i] / (float) max);
                if (i == 0) {
                    path.moveTo(x, y);
                } else {
                    path.lineTo(x, y);
                }
            }
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 46));
            g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(path);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(path);
            for (int i = 0; i < values.length; i++) {
                int x = left + Math.round(plotW * i / 6f);
                int y = top + plotH - Math.round(plotH * values[i] / (float) max);
                g2.fillOval(x - 3, y - 3, 6, 6);
            }
        }

        private void drawLegend(Graphics2D g2, int x, int y, String label, Color color) {
            g2.setColor(color);
            g2.fillRect(x, y, 8, 8);
            g2.setColor(MUTED);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g2.drawString(label, x + 13, y + 9);
        }

        private static LocalDate toDate(Timestamp timestamp) {
            return timestamp == null ? null : timestamp.toLocalDateTime().toLocalDate();
        }

        private static int dayIndex(LocalDate today, LocalDate date) {
            if (date == null) {
                return -1;
            }
            long days = java.time.temporal.ChronoUnit.DAYS.between(today.minusDays(6), date);
            return days < 0 || days > 6 ? -1 : (int) days;
        }
    }

    private static class PerformanceRingPanel extends JPanel {
        private int value;

        PerformanceRingPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(150, 150));
        }

        void setValue(int value) {
            this.value = Math.max(0, Math.min(100, value));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int size = Math.min(getWidth(), getHeight()) - 22;
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;
            g2.setStroke(new BasicStroke(14f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(54, 58, 68));
            g2.drawArc(x, y, size, size, 90, -360);
            g2.setColor(value >= 60 ? GREEN : value >= 35 ? GOLD : RED_HOT);
            g2.drawArc(x, y, size, size, 90, -Math.round(value * 3.6f));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 28));
            g2.setColor(Color.WHITE);
            String text = value + "%";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, (getWidth() - fm.stringWidth(text)) / 2,
                    getHeight() / 2 + fm.getAscent() / 2 - 5);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g2.setColor(MUTED);
            String label = "Hire rate";
            fm = g2.getFontMetrics();
            g2.drawString(label, (getWidth() - fm.stringWidth(label)) / 2, getHeight() / 2 + 24);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class DonutChartPanel extends JPanel {
        private int pending;
        private int accepted;
        private int rejected;

        DonutChartPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(124, 124));
        }

        void setValues(int pending, int accepted, int rejected) {
            this.pending = Math.max(0, pending);
            this.accepted = Math.max(0, accepted);
            this.rejected = Math.max(0, rejected);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int size = Math.min(getWidth(), getHeight()) - 10;
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;
            int total = pending + accepted + rejected;

            g2.setColor(new Color(36, 39, 46));
            g2.fillOval(x, y, size, size);

            if (total > 0) {
                int start = 90;
                start = drawSlice(g2, x, y, size, start, accepted, total, GREEN);
                start = drawSlice(g2, x, y, size, start, pending, total, GOLD);
                drawSlice(g2, x, y, size, start, rejected, total, RED_HOT);
            } else {
                g2.setColor(new Color(82, 84, 92));
                g2.fillArc(x, y, size, size, 0, 360);
            }

            int inner = Math.max(48, size - 34);
            int ix = (getWidth() - inner) / 2;
            int iy = (getHeight() - inner) / 2;
            g2.setColor(new Color(10, 12, 16));
            g2.fillOval(ix, iy, inner, inner);
            g2.setColor(new Color(255, 255, 255, 24));
            g2.drawOval(ix, iy, inner, inner);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 21));
            g2.setColor(Color.WHITE);
            String value = String.valueOf(total);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(value, (getWidth() - fm.stringWidth(value)) / 2,
                    getHeight() / 2 + fm.getAscent() / 2 - 6);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g2.setColor(MUTED);
            String label = "Total";
            fm = g2.getFontMetrics();
            g2.drawString(label, (getWidth() - fm.stringWidth(label)) / 2, getHeight() / 2 + 23);
            g2.dispose();
            super.paintComponent(g);
        }

        private int drawSlice(Graphics2D g2, int x, int y, int size, int start, int value, int total, Color color) {
            if (value <= 0) {
                return start;
            }
            int angle = Math.max(2, Math.round(value * 360f / total));
            g2.setColor(color);
            g2.fillArc(x, y, size, size, start, -angle);
            return start - angle;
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

    private static class DetailInfoPanel extends JPanel {
        DetailInfoPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(new Color(9, 11, 15, 178));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 9, 9);
            g2.setColor(new Color(255, 255, 255, 30));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 9, 9);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class StatusBadge extends JLabel {
        private Color badgeColor = FIELD_LINE;

        StatusBadge(String status) {
            setOpaque(false);
            setHorizontalAlignment(SwingConstants.CENTER);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setBorder(new EmptyBorder(5, 12, 5, 12));
            setStatus(status);
        }

        void setStatus(String status) {
            String value = status == null || status.isBlank() ? "-" : status;
            setText(value);
            if ("-".equals(value)) {
                badgeColor = new Color(70, 72, 80);
            } else {
                badgeColor = statusColor(value);
            }
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            g2.setColor(new Color(badgeColor.getRed(), badgeColor.getGreen(), badgeColor.getBlue(), 210));
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g2.setColor(new Color(badgeColor.getRed(), badgeColor.getGreen(), badgeColor.getBlue(), 245));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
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
            g2.setPaint(new LinearGradientPaint(0, 0, 0, getHeight(),
                    new float[]{0f, 1f},
                    new Color[]{new Color(18, 20, 23, 238), FIELD}));
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 7, 7);
            g2.setColor(FIELD_LINE);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 7, 7);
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
            g2.setPaint(new LinearGradientPaint(0, 0, 0, getHeight(),
                    new float[]{0f, 1f},
                    new Color[]{new Color(18, 20, 23, 238), FIELD}));
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 7, 7);
            g2.setColor(FIELD_LINE);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 7, 7);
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

    private static class ActionButton extends JButton {
        private final String icon;
        private final Color accent;

        ActionButton(String text, String icon, Color accent) {
            super(text);
            this.icon = icon;
            this.accent = accent;
            setPreferredSize(new Dimension(128, 40));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(0, 34, 0, 8));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();
            boolean hover = getModel().isRollover();
            boolean red = accent.getRed() > 220 && accent.getGreen() < 95;

            if (red) {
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
            g2.setColor(red ? RED_HOT : new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 150));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);
            drawIcon(g2, icon, 22, h / 2, accent, 0.72);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class IconPanel extends JPanel {
        private final String icon;
        private final Color color;

        IconPanel(String icon, Color color) {
            this.icon = icon;
            this.color = color;
            setOpaque(false);
            setPreferredSize(new Dimension(46, 46));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            drawIcon(g2, icon, getWidth() / 2, getHeight() / 2, color, 1.0);
            g2.dispose();
        }
    }

    private static class AvatarPanel extends JPanel {
        AvatarPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(58, 58));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int cx = getWidth() / 2;
            int cy = getHeight() / 2;
            g2.setPaint(new LinearGradientPaint(0, 0, getWidth(), getHeight(),
                    new float[]{0f, 1f},
                    new Color[]{new Color(50, 54, 62), new Color(17, 18, 22)}));
            g2.fillOval(cx - 26, cy - 26, 52, 52);
            g2.setColor(RED_HOT);
            g2.drawOval(cx - 26, cy - 26, 52, 52);
            drawIcon(g2, "users", cx, cy, Color.WHITE, 0.8);
            g2.dispose();
        }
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
            String status = value == null ? "Pending" : value.toString();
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

    private static Color statusColor(String status) {
        if ("Accepted".equalsIgnoreCase(status)) {
            return new Color(20, 120, 55);
        }
        if ("Rejected".equalsIgnoreCase(status)) {
            return new Color(142, 28, 30);
        }
        return new Color(170, 96, 15);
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

    private static void drawIcon(Graphics2D g2, String icon, int cx, int cy, Color color, double scale) {
        Graphics2D c = (Graphics2D) g2.create();
        c.translate(cx, cy);
        c.scale(scale, scale);
        c.setColor(color);
        c.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (icon) {
            case "search" -> {
                c.drawOval(-9, -9, 15, 15);
                c.drawLine(2, 2, 11, 11);
            }
            case "users" -> {
                c.drawOval(-18, -11, 17, 17);
                c.drawArc(-26, 6, 32, 22, 25, 130);
                c.drawOval(6, -11, 17, 17);
                c.drawArc(-2, 6, 32, 22, 25, 130);
            }
            case "clock" -> {
                c.drawOval(-16, -16, 32, 32);
                c.drawLine(0, 0, 0, -10);
                c.drawLine(0, 0, 9, 6);
            }
            case "calendar" -> {
                c.drawRoundRect(-14, -13, 28, 27, 4, 4);
                c.drawLine(-14, -5, 14, -5);
                c.drawLine(-7, -17, -7, -9);
                c.drawLine(7, -17, 7, -9);
                c.drawLine(-7, 2, -2, 2);
                c.drawLine(4, 2, 9, 2);
                c.drawLine(-7, 8, -2, 8);
            }
            case "analytics" -> {
                c.drawLine(-14, 12, -14, -10);
                c.drawLine(-14, 12, 14, 12);
                c.drawLine(-9, 6, -3, -1);
                c.drawLine(-3, -1, 4, 3);
                c.drawLine(4, 3, 11, -9);
                c.fillOval(-11, 4, 4, 4);
                c.fillOval(-5, -3, 4, 4);
                c.fillOval(2, 1, 4, 4);
                c.fillOval(9, -11, 4, 4);
            }
            case "accept" -> {
                c.drawOval(-15, -15, 30, 30);
                c.drawLine(-8, 0, -2, 7);
                c.drawLine(-2, 7, 10, -8);
            }
            case "reject" -> {
                c.drawOval(-15, -15, 30, 30);
                c.drawLine(-8, -8, 8, 8);
                c.drawLine(8, -8, -8, 8);
            }
            case "refresh" -> {
                c.drawArc(-12, -12, 24, 24, 40, 250);
                c.drawLine(8, -11, 12, -3);
                c.drawLine(8, -11, 0, -10);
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
            case "briefcase" -> {
                c.drawRect(-13, -8, 26, 18);
                c.drawLine(-5, -8, -5, -14);
                c.drawLine(5, -8, 5, -14);
                c.drawLine(-5, -14, 5, -14);
            }
            case "report" -> {
                c.drawRoundRect(-13, -16, 26, 32, 4, 4);
                c.drawLine(-6, -6, 6, -6);
                c.drawLine(-6, 1, 6, 1);
                c.drawLine(-6, 8, 1, 8);
            }
            case "back" -> {
                c.drawLine(-12, 0, 13, 0);
                c.drawLine(-12, 0, -2, -10);
                c.drawLine(-12, 0, -2, 10);
            }
            default -> {
                Path2D p = new Path2D.Double();
                p.moveTo(0, -16);
                p.lineTo(15, -8);
                p.lineTo(15, 10);
                p.lineTo(0, 18);
                p.lineTo(-15, 10);
                p.lineTo(-15, -8);
                p.closePath();
                c.draw(p);
            }
        }
        c.dispose();
    }
}
