package adrenasport.view;

import adrenasport.dao.UserDAO;
import adrenasport.database.DBConnection;
import adrenasport.model.User;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.LinearGradientPaint;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

public class LoginFrame extends JFrame {

    private static final Color RED = new Color(239, 35, 60);
    private static final Color HOT_RED = new Color(255, 72, 48);
    private static final Color DARK = new Color(8, 9, 11);
    private static final Color PANEL = new Color(17, 18, 22, 218);
    private static final Color MUTED = new Color(166, 171, 181);

    private JLabel titleLabel;
    private ShakeWrapper loginShakeWrapper;
    private final WarningBar warningBar;
    
    private final JTextField emailField;
    private final JPasswordField passwordField;
    private final JButton loginButton;
    private final JCheckBox showPasswordCheckBox;
    private final char defaultPasswordEchoChar;
    private final UserDAO userDAO;

    public LoginFrame() {
        userDAO = new UserDAO();
        emailField = createTextField("Enter your email");
        passwordField = createPasswordField("Enter your password");
        defaultPasswordEchoChar = passwordField.getEchoChar();
        loginButton = createPrimaryButton("LOGIN");
        showPasswordCheckBox = new CyberCheckBox("Show Password");
        warningBar = new WarningBar();

        setTitle("AdrenaSport - Login");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                SessionExitScreen.showExit(LoginFrame.this);
            }
        });
        setMinimumSize(new Dimension(1120, 740));
        setSize(new Dimension(1280, 780));
        setContentPane(new AnimatedLoginBackground());

        buildUI();
        startTypingAnimation();
        setLocationRelativeTo(null);
        loginButton.addActionListener(e -> login());
        passwordField.addActionListener(e -> login());
        installErrorAutoClear();
    }

    private void buildUI() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setOpaque(false);
        root.setBorder(new EmptyBorder(34, 34, 34, 34));

        GridBagConstraints gbc = new GridBagConstraints();
gbc.gridx = 0;
gbc.gridy = 0;
gbc.weightx = 1;
gbc.weighty = 1;

gbc.insets = new Insets(0, 0, 0, 0);
gbc.anchor = GridBagConstraints.CENTER;

gbc.fill = GridBagConstraints.NONE;

        root.add(createSplitWrap(), gbc);
        add(root, BorderLayout.CENTER);
    }

    private JPanel createSplitWrap() {
        SplitWrapPanel wrap = new SplitWrapPanel();
        wrap.setLayout(new BorderLayout());
        wrap.setPreferredSize(new Dimension(1180, 680));
        wrap.setBorder(new EmptyBorder(0, 0, 0, 0));

        JPanel hero = new HeroPanel();
        hero.setPreferredSize(new Dimension(620, 680));

        JPanel login = createLoginPanel();
        login.setPreferredSize(new Dimension(560, 680));

        loginShakeWrapper = new ShakeWrapper();
        loginShakeWrapper.setLayout(new BorderLayout());
        loginShakeWrapper.setOpaque(false);
        loginShakeWrapper.setPreferredSize(new Dimension(500, 680));
        loginShakeWrapper.add(login, BorderLayout.CENTER);

        wrap.add(hero, BorderLayout.WEST);
        wrap.add(loginShakeWrapper, BorderLayout.CENTER);
        return wrap;
    }

    private JPanel createLoginPanel() {
        LoginSidePanel card = new LoginSidePanel();
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(74, 40, 56, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 0);

       titleLabel = new JLabel("");

titleLabel.setForeground(Color.WHITE);

titleLabel.setFont(new Font("Arial Black", Font.BOLD, 42));

gbc.gridy = 0;

card.add(titleLabel, gbc);

        JLabel subtitle = new JLabel("Welcome back - Enter your account details");
        subtitle.setForeground(MUTED);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        gbc.gridy = 1;
        gbc.insets = new Insets(4, 0, 14, 0);
        card.add(subtitle, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 18, 0);
        card.add(warningBar, gbc);

        gbc.insets = new Insets(0, 0, 8, 0);
        gbc.gridy = 3;
        card.add(createFieldLabel("EMAIL ADDRESS"), gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 22, 0);
        card.add(new InputShell(emailField, FieldIcon.MAIL), gbc);

        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 8, 0);
        card.add(createFieldLabel("PASSWORD"), gbc);

        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 18, 0);
        card.add(new InputShell(passwordField, FieldIcon.LOCK), gbc);

        JPanel options = new JPanel(new BorderLayout());
        options.setOpaque(false);
        showPasswordCheckBox.setOpaque(false);
        showPasswordCheckBox.setForeground(MUTED);
        showPasswordCheckBox.setFont(new Font("Segoe UI", Font.BOLD, 11));
        showPasswordCheckBox.setFocusPainted(false);
        showPasswordCheckBox.addActionListener(e -> togglePasswordVisibility());
        options.add(showPasswordCheckBox, BorderLayout.WEST);
        options.add(createLinkButton("Forgot Password?"), BorderLayout.EAST);

        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 22, 0);
        card.add(options, gbc);

        gbc.gridy = 8;
        gbc.insets = new Insets(0, 0, 16, 0);
        card.add(loginButton, gbc);

        gbc.gridy = 9;
        gbc.insets = new Insets(0, 0, 12, 0);
        card.add(new DividerPanel("ACCOUNT ACCESS"), gbc);

        JPanel actions = new JPanel(new GridBagLayout());
        actions.setOpaque(false);
        GridBagConstraints actionGbc = new GridBagConstraints();
        actionGbc.gridx = 0;
        actionGbc.gridy = 0;
        actionGbc.fill = GridBagConstraints.HORIZONTAL;
        actionGbc.insets = new Insets(0, 0, 8, 0);
        actions.add(createSecondaryButton("SIGN UP"), actionGbc);
        actionGbc.gridy = 1;
        actionGbc.insets = new Insets(0, 0, 0, 0);
        actions.add(createSecondaryButton("APPLY FOR A JOB"), actionGbc);

        gbc.gridy = 10;
        gbc.insets = new Insets(0, 0, 18, 0);
        card.add(actions, gbc);

        JLabel pulse = new JLabel("FUEL YOUR PERFORMANCE", SwingConstants.CENTER);
        pulse.setForeground(new Color(129, 140, 152));
        pulse.setFont(new Font("Segoe UI", Font.BOLD, 11));
        gbc.gridy = 11;
        gbc.insets = new Insets(0, 0, 0, 0);
        card.add(pulse, gbc);

        return card;
    }

    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(new Color(180, 185, 196));
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        return label;
    }

    private JTextField createTextField(String placeholder) {
        JTextField field = new PlaceholderTextField(placeholder);
        styleInput(field);
        return field;
    }

    private JPasswordField createPasswordField(String placeholder) {
        JPasswordField field = new PlaceholderPasswordField(placeholder);
        styleInput(field);
        return field;
    }

    private void styleInput(JTextField field) {
        field.setPreferredSize(new Dimension(390, 48));
        field.setOpaque(false);
        field.setBackground(new Color(0, 0, 0, 0));
        field.setForeground(Color.WHITE);
        field.setCaretColor(HOT_RED);
        field.setSelectionColor(new Color(160, 28, 45));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(new EmptyBorder(0, 0, 0, 0));
    }

    private JButton createPrimaryButton(String text) {
        JButton button = new GradientButton(text, true);
        button.setPreferredSize(new Dimension(470, 54));
        return button;
    }

    private JButton createSecondaryButton(String text) {
        JButton button = new GradientButton(text, false);
        button.addActionListener(e -> {
            if ("SIGN UP".equals(text)) {
                showSignUpMessage();
            } else {
                new ApplyJobDialog(this).setVisible(true);
            }
        });
        return button;
    }

    private JButton createLinkButton(String text) {
        JButton button = new JButton(text);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        
        button.setFocusPainted(false);
        button.setForeground(RED);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(e -> showForgotPasswordMessage());
        return button;
    }

    private void togglePasswordVisibility() {
        passwordField.setEchoChar(showPasswordCheckBox.isSelected() ? (char) 0 : defaultPasswordEchoChar);
    }

    private void showForgotPasswordMessage() {
        new ForgotPasswordDialog(this).setVisible(true);
    }

    private void showSignUpMessage() {
        new SignUpDialog(this).setVisible(true);
    }

    private void login() {
        clearLoginError();

        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            showLoginError("Please enter both email and password.");
            return;
        }

        loginButton.setEnabled(false);
        User user = userDAO.login(email, password);

        if (user == null) {
            loginButton.setEnabled(true);
            String databaseError = DBConnection.getLastErrorMessage();
            showLoginError(databaseError == null || databaseError.isBlank()
                    ? "Invalid email or password. Please try again."
                    : "Database connection failed: " + databaseError);
            return;
        }

        clearLoginError();
        openDashboard(user);
    }

    private void installErrorAutoClear() {
        javax.swing.event.DocumentListener clearListener = new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                clearLoginError();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                clearLoginError();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                clearLoginError();
            }
        };

        emailField.getDocument().addDocumentListener(clearListener);
        passwordField.getDocument().addDocumentListener(clearListener);
    }

    private void showLoginError(String message) {
        warningBar.showMessage(message);
        revalidate();
        repaint();
        shakeWindow();
        passwordField.selectAll();
        passwordField.requestFocusInWindow();
    }

    private void clearLoginError() {
        if (warningBar != null && warningBar.isVisible()) {
            warningBar.clearMessage();
            revalidate();
            repaint();
        }
    }

    private void shakeWindow() {
        // Shake only the login form section, not the whole JFrame.
        if (loginShakeWrapper != null) {
            loginShakeWrapper.shake();
        }
    }

    private void openDashboard(User user) {
        String role = user.getRole() == null ? "" : user.getRole().trim().toLowerCase();

        boolean knownRole = switch (role) {
            case "admin", "employee", "customer" -> true;
            default -> false;
        };

        if (!knownRole) {
            loginButton.setEnabled(true);
            showLoginError("Unknown user role: " + user.getRole());
            return;
        }

        setTitle("AdrenaSport - Loading");
        setContentPane(new LoadingFrame(this, user, role));
        revalidate();
        repaint();
    }

    private static class ShakeWrapper extends JPanel {
        private int offsetX = 0;
        private Timer shakeTimer;

        ShakeWrapper() {
            setOpaque(false);
        }

        void shake() {
            if (shakeTimer != null && shakeTimer.isRunning()) {
                shakeTimer.stop();
            }

            final int[] offsets = {0, -12, 12, -10, 10, -7, 7, -4, 4, 0};
            final int[] index = {0};

            shakeTimer = new Timer(24, e -> {
                offsetX = offsets[index[0]];
                repaint();
                index[0]++;

                if (index[0] >= offsets.length) {
                    shakeTimer.stop();
                    offsetX = 0;
                    repaint();
                }
            });

            shakeTimer.start();
        }

        @Override
        protected void paintChildren(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.translate(offsetX, 0);
            super.paintChildren(g2);
            g2.dispose();
        }
    }

    private static class WarningBar extends JPanel {

        private String message = "";

        WarningBar() {
            setOpaque(false);
            setVisible(false);
            setPreferredSize(new Dimension(470, 42));
            setMinimumSize(new Dimension(470, 42));
        }

        void showMessage(String message) {
            this.message = message == null || message.isBlank()
                    ? "Invalid email or password. Please try again."
                    : message;
            setVisible(true);
            repaint();
        }

        void clearMessage() {
            message = "";
            setVisible(false);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            g2.setColor(new Color(255, 35, 60, 42));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 11, 11);

            g2.setPaint(new LinearGradientPaint(0, 0, w, 0,
                    new float[]{0f, 0.55f, 1f},
                    new Color[]{new Color(120, 0, 18, 230), new Color(70, 8, 16, 220), new Color(30, 8, 12, 210)}));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 11, 11);

            g2.setColor(new Color(255, 72, 92, 210));
            g2.setStroke(new BasicStroke(1.3f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 11, 11);

            g2.setColor(new Color(255, 255, 255, 34));
            g2.drawLine(42, 8, 42, h - 8);

            int cx = 22;
            int cy = h / 2;
            Polygon triangle = new Polygon();
            triangle.addPoint(cx, cy - 10);
            triangle.addPoint(cx - 11, cy + 10);
            triangle.addPoint(cx + 11, cy + 10);
            g2.setColor(new Color(255, 214, 92));
            g2.fillPolygon(triangle);
            g2.setColor(new Color(45, 20, 0));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g2.drawString("!", cx - 2, cy + 7);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2.setColor(Color.WHITE);
            g2.drawString(clipMessage(g2, message, w - 58), 54, cy + 5);

            g2.dispose();
            super.paintComponent(g);
        }

        private String clipMessage(Graphics2D g2, String text, int maxWidth) {
            FontMetrics fm = g2.getFontMetrics();
            if (text == null || fm.stringWidth(text) <= maxWidth) {
                return text == null ? "" : text;
            }
            while (text.length() > 4 && fm.stringWidth(text + "...") > maxWidth) {
                text = text.substring(0, text.length() - 1);
            }
            return text + "...";
        }
    }

    private static class LoadingFrame extends LoadingBackgroundPanel {

        private final JFrame loginFrame;
        private final User user;
        private final String role;
        private final LoadingProgressBar progressBar = new LoadingProgressBar();
        private final JLabel percentLabel = new JLabel("0%", SwingConstants.CENTER);
        private final JLabel statusLabel = new JLabel("Starting secure session...", SwingConstants.CENTER);
        private JFrame dashboard;
        private int progress;
        private int tick;
        private int completedTicks;

        LoadingFrame(JFrame loginFrame, User user, String role) {
            this.loginFrame = loginFrame;
            this.user = user;
            this.role = role;
            buildUI();
            startLoading();
        }

        private void buildUI() {
            JPanel root = new JPanel(new GridBagLayout());
            root.setOpaque(false);
            root.setBorder(new EmptyBorder(42, 70, 42, 70));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.weightx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.anchor = GridBagConstraints.CENTER;

            JPanel brand = new JPanel(new GridBagLayout());
            brand.setOpaque(false);
            GridBagConstraints bc = new GridBagConstraints();
            bc.gridx = 0;
            bc.gridy = 0;

            JLabel logo = new JLabel("<html><span style='color:white'>ADRENA</span><span style='color:#ef233c'>SPORT</span></html>",
                    SwingConstants.CENTER);
            logo.setFont(new Font("Arial Black", Font.BOLD, 46));
            brand.add(logo, bc);

            JLabel fuel = new JLabel("FUEL YOUR PERFORMANCE", SwingConstants.CENTER);
            fuel.setForeground(new Color(235, 238, 244));
            fuel.setFont(new Font("Segoe UI", Font.BOLD, 17));
            bc.gridy++;
            bc.insets = new Insets(4, 0, 58, 0);
            brand.add(fuel, bc);
            root.add(brand, gbc);

            JLabel welcome = new JLabel("WELCOME BACK!", SwingConstants.CENTER);
            welcome.setForeground(Color.WHITE);
            welcome.setFont(new Font("Arial Black", Font.BOLD, 40));
            gbc.gridy++;
            gbc.insets = new Insets(0, 0, 10, 0);
            root.add(welcome, gbc);

            JLabel userLine = new JLabel("Preparing " + ownerPhrase(user) + roleName(user) + " experience",
                    SwingConstants.CENTER);
            userLine.setForeground(new Color(230, 234, 242));
            userLine.setFont(new Font("Segoe UI", Font.PLAIN, 20));
            gbc.gridy++;
            gbc.insets = new Insets(0, 0, 34, 0);
            root.add(userLine, gbc);

            percentLabel.setForeground(new Color(255, 92, 112));
            percentLabel.setFont(new Font("Arial Black", Font.BOLD, 70));
            gbc.gridy++;
            gbc.insets = new Insets(0, 0, 20, 0);
            root.add(percentLabel, gbc);

            progressBar.setPreferredSize(new Dimension(760, 50));
            gbc.gridy++;
            gbc.insets = new Insets(0, 0, 12, 0);
            root.add(progressBar, gbc);

            statusLabel.setForeground(new Color(232, 235, 242));
            statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
            gbc.gridy++;
            gbc.insets = new Insets(0, 0, 54, 0);
            root.add(statusLabel, gbc);

            JPanel features = new JPanel(new GridBagLayout());
            features.setOpaque(false);
            String[][] items = {
                    {"PREMIUM GEAR", "Top quality products"},
                    {"TRUSTED ACCESS", "Role checked securely"},
                    {"FAST PERFORMANCE", "Dashboard is loading"},
                    {"SECURE & RELIABLE", "Your data is protected"}
            };

            for (int i = 0; i < items.length; i++) {
                LoadingFeature feature = new LoadingFeature(items[i][0], items[i][1], i);
                feature.setPreferredSize(new Dimension(210, 116));
                GridBagConstraints fc = new GridBagConstraints();
                fc.gridx = i;
                fc.gridy = 0;
                fc.weightx = 1;
                fc.insets = new Insets(0, 14, 0, 14);
                features.add(feature, fc);
            }

            gbc.gridy++;
            gbc.insets = new Insets(0, 0, 48, 0);
            root.add(features, gbc);

            JLabel quote = new JLabel("<html><span style='color:#e9edf5'>\"It's not just a store, it's </span>"
                    + "<span style='color:#ef233c'>your edge.</span><span style='color:#e9edf5'>\"</span></html>",
                    SwingConstants.CENTER);
            quote.setFont(new Font("Segoe UI", Font.PLAIN, 18));
            gbc.gridy++;
            gbc.insets = new Insets(0, 0, 0, 0);
            root.add(quote, gbc);

            add(root, BorderLayout.CENTER);
        }

        private String displayName(User user) {
            String first = user.getFirstName() == null ? "" : user.getFirstName().trim();
            String last = user.getLastName() == null ? "" : user.getLastName().trim();
            String name = (first + " " + last).trim();
            return name.isEmpty() ? "your" : name;
        }

        private String ownerPhrase(User user) {
            String name = displayName(user);
            return "your".equals(name) ? "your " : name + "'s ";
        }

        private String roleName(User user) {
            String role = user.getRole() == null ? "account" : user.getRole().trim();
            return role.isEmpty() ? "account" : role.toLowerCase() + " dashboard";
        }

        private void startLoading() {
            Timer timer = new Timer(20, null);
            timer.addActionListener(e -> {
                tick++;

                if (progress < 100) {
                    int step = progress < 40 ? 3 : progress < 82 ? 2 : 4;
                    progress = Math.min(100, progress + step);
                    updateStatus();
                    if (progress >= 70 && dashboard == null) {
                        statusLabel.setText("Building your dashboard...");
                        dashboard = createDashboard();
                    }
                } else {
                    completedTicks++;
                    statusLabel.setText("Ready. Opening your dashboard...");
                    if (completedTicks >= 6) {
                        timer.stop();
                        if (dashboard == null) {
                            dashboard = createDashboard();
                        }
                        dashboard.setLocationRelativeTo(loginFrame);
                        dashboard.setVisible(true);
                        NeonToast.show(dashboard, welcomeTitle(), welcomeSubtitle());
                        loginFrame.dispose();
                    }
                }

                percentLabel.setText(progress + "%");
                progressBar.setProgress(progress, tick);
            });
            timer.start();
        }

        private JFrame createDashboard() {
            return switch (role) {
                case "admin" -> new AdminDashboard(user);
                case "employee" -> new EmployeeDashboard(user);
                case "customer" -> new CustomerDashboard(user);
                default -> throw new IllegalStateException("Unknown user role: " + role);
            };
        }

        private String welcomeTitle() {
            String name = displayName(user);
            if ("admin".equals(role)) {
                return "Welcome Admin";
            }
            if ("employee".equals(role)) {
                return "Welcome " + ("your".equals(name) ? "Employee" : name);
            }
            return "Welcome " + ("your".equals(name) ? "Customer" : name);
        }

        private String welcomeSubtitle() {
            return switch (role) {
                case "admin" -> "Command center is ready.";
                case "employee" -> "Your team workspace is ready.";
                case "customer" -> "Your sport dashboard is ready.";
                default -> "Your workspace is ready.";
            };
        }

        private void updateStatus() {
            if (progress < 28) {
                statusLabel.setText("Verifying your account...");
            } else if (progress < 55) {
                statusLabel.setText("Checking permissions and role access...");
            } else if (progress < 82) {
                statusLabel.setText("Preparing your AdrenaSport workspace...");
            } else if (progress < 100) {
                statusLabel.setText("Almost there...");
            } else {
                statusLabel.setText("Ready. Opening your dashboard...");
            }
        }
    }

    private static class LoadingBackgroundPanel extends JPanel {

        private final Image background;
        private int tick;

        LoadingBackgroundPanel() {
            setLayout(new BorderLayout());
            setBackground(DARK);
            background = loadAsset("dashboard_bg.png", "background_login_full.png");
            Timer timer = new Timer(45, e -> {
                tick++;
                repaint();
            });
            timer.start();
        }

        private Image loadAsset(String primary, String fallback) {
            Image image = loadOne(primary);
            return image == null ? loadOne(fallback) : image;
        }

        private Image loadOne(String name) {
            java.net.URL resource = LoginFrame.class.getResource("/adrenasport/assets/" + name);
            if (resource != null) {
                return new ImageIcon(resource).getImage();
            }

            File src = new File("src/adrenasport/assets/" + name);
            if (src.exists()) {
                return new ImageIcon(src.getAbsolutePath()).getImage();
            }

            File build = new File("build/classes/adrenasport/assets/" + name);
            if (build.exists()) {
                return new ImageIcon(build.getAbsolutePath()).getImage();
            }

            return null;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            if (background != null) {
                paintCoverImage(g2, background, w, h);
            } else {
                g2.setPaint(new LinearGradientPaint(0, 0, w, h,
                        new float[]{0f, 0.45f, 1f},
                        new Color[]{new Color(4, 5, 8), new Color(17, 4, 7), new Color(4, 5, 8)}));
                g2.fillRect(0, 0, w, h);
            }

            g2.setPaint(new LinearGradientPaint(0, 0, 0, h,
                    new float[]{0f, 0.42f, 1f},
                    new Color[]{new Color(0, 0, 0, 142), new Color(0, 0, 0, 80), new Color(0, 0, 0, 190)}));
            g2.fillRect(0, 0, w, h);

            int sweep = Math.floorMod(tick * 8, Math.max(w + 360, 1)) - 180;
            g2.setPaint(new LinearGradientPaint(sweep, 0, sweep + 360, h,
                    new float[]{0f, 0.5f, 1f},
                    new Color[]{new Color(255, 0, 0, 0), new Color(255, 40, 64, 42),
                            new Color(255, 0, 0, 0)}));
            g2.fillRect(0, 0, w, h);

            paintHudFrame(g2, w, h);
            paintParticles(g2, w, h);

            g2.dispose();
        }

        private void paintCoverImage(Graphics2D g2, Image image, int w, int h) {
            int iw = image.getWidth(this);
            int ih = image.getHeight(this);
            if (iw <= 0 || ih <= 0) {
                return;
            }

            double scale = Math.max(w / (double) iw, h / (double) ih);
            int drawW = (int) Math.ceil(iw * scale);
            int drawH = (int) Math.ceil(ih * scale);
            int x = (w - drawW) / 2;
            int y = (h - drawH) / 2;
            g2.drawImage(image, x, y, drawW, drawH, this);
        }

        private void paintHudFrame(Graphics2D g2, int w, int h) {
            g2.setStroke(new BasicStroke(2f));
            g2.setColor(new Color(239, 35, 60, 175));

            int pad = 38;
            int len = 130;
            g2.drawLine(pad, pad, pad + len, pad);
            g2.drawLine(pad, pad, pad, pad + 70);
            g2.drawLine(w - pad, pad, w - pad - len, pad);
            g2.drawLine(w - pad, pad, w - pad, pad + 70);
            g2.drawLine(pad, h - pad, pad + len, h - pad);
            g2.drawLine(pad, h - pad, pad, h - pad - 70);
            g2.drawLine(w - pad, h - pad, w - pad - len, h - pad);
            g2.drawLine(w - pad, h - pad, w - pad, h - pad - 70);

            g2.setColor(new Color(239, 35, 60, 55));
            for (int x = 0; x < w; x += 84) {
                g2.drawLine(x, h - 130, x + 42, h - 130);
            }
        }

        private void paintParticles(Graphics2D g2, int w, int h) {
            for (int i = 0; i < 36; i++) {
                int x = Math.floorMod(i * 137 + tick * (2 + i % 4), Math.max(w, 1));
                int y = Math.floorMod(i * 71 + tick * (1 + i % 3), Math.max(h, 1));
                int size = 2 + (i % 7 == 0 ? 3 : 0);
                g2.setColor(new Color(255, 32, 48, 70 + (i * 9) % 90));
                g2.fillOval(x, y, size, size);
            }
        }
    }

    private static class LoadingProgressBar extends JPanel {

        private int progress;
        private int tick;

        LoadingProgressBar() {
            setOpaque(false);
        }

        void setProgress(int progress, int tick) {
            this.progress = progress;
            this.tick = tick;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int pad = 4;
            int arc = h - 8;
            int barX = pad;
            int barY = pad;
            int barW = w - pad * 2;
            int barH = h - pad * 2;
            int fillW = Math.max(0, (int) Math.round(barW * (progress / 100.0)));

            g2.setColor(new Color(255, 42, 64, 55));
            g2.fillRoundRect(0, 0, w, h, h, h);

            g2.setColor(new Color(7, 8, 12, 220));
            g2.fillRoundRect(barX, barY, barW, barH, arc, arc);

            g2.setStroke(new BasicStroke(2.2f));
            g2.setColor(new Color(255, 88, 108, 230));
            g2.drawRoundRect(barX, barY, barW, barH, arc, arc);

            if (fillW > 0) {
                g2.setPaint(new LinearGradientPaint(0, 0, fillW, 0,
                        new float[]{0f, 0.55f, 1f},
                        new Color[]{new Color(202, 10, 24), RED, new Color(255, 104, 118)}));
                g2.fillRoundRect(barX, barY, fillW, barH, arc, arc);

                g2.setColor(new Color(255, 190, 190, 70));
                int stripeOffset = Math.floorMod(tick * 7, 34);
                for (int x = barX - 80 + stripeOffset; x < barX + fillW; x += 34) {
                    Polygon stripe = new Polygon();
                    stripe.addPoint(x, barY);
                    stripe.addPoint(x + 18, barY);
                    stripe.addPoint(x - 8, barY + barH);
                    stripe.addPoint(x - 26, barY + barH);
                    g2.fillPolygon(stripe);
                }

                int glowX = barX + fillW - 8;
                g2.setColor(new Color(255, 236, 236, 190));
                g2.fillOval(glowX - 8, barY - 7, 18, barH + 14);
            }

            g2.dispose();
        }
    }

    private static class LoadingFeature extends JPanel {

        private final String title;
        private final String subtitle;
        private final int iconType;

        LoadingFeature(String title, String subtitle, int iconType) {
            this.title = title;
            this.subtitle = subtitle;
            this.iconType = iconType;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            g2.setColor(new Color(0, 0, 0, 78));
            g2.fillRoundRect(0, 0, w - 1, getHeight() - 1, 20, 20);

            g2.setStroke(new BasicStroke(1.3f));
            g2.setColor(new Color(239, 35, 60, 98));
            g2.drawRoundRect(0, 0, w - 1, getHeight() - 1, 20, 20);

            drawIcon(g2, w / 2, 31, iconType);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g2.setColor(Color.WHITE);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(title, (w - fm.stringWidth(title)) / 2, 76);

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.setColor(new Color(205, 210, 220));
            fm = g2.getFontMetrics();
            g2.drawString(subtitle, (w - fm.stringWidth(subtitle)) / 2, 97);

            g2.dispose();
        }

        private void drawIcon(Graphics2D g2, int cx, int cy, int type) {
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(RED);

            switch (type) {
                case 0 -> {
                    g2.drawArc(cx - 29, cy - 7, 46, 22, 200, 135);
                    g2.drawLine(cx - 19, cy + 5, cx + 21, cy + 5);
                    g2.drawLine(cx - 10, cy + 5, cx - 2, cy - 10);
                    g2.drawLine(cx + 5, cy + 5, cx + 16, cy - 3);
                }
                case 1 -> {
                    g2.drawOval(cx - 20, cy - 22, 40, 40);
                    g2.drawLine(cx, cy - 22, cx, cy + 18);
                    g2.drawLine(cx - 18, cy - 2, cx + 18, cy - 2);
                    g2.drawLine(cx - 12, cy + 12, cx + 12, cy + 12);
                }
                case 2 -> {
                    g2.drawLine(cx - 9, cy + 20, cx + 5, cy - 3);
                    g2.drawLine(cx + 5, cy - 3, cx - 2, cy - 3);
                    g2.drawLine(cx + 5, cy - 3, cx + 15, cy - 21);
                    g2.drawLine(cx + 5, cy - 3, cx + 20, cy - 1);
                    g2.drawLine(cx - 9, cy + 20, cx + 12, cy + 20);
                }
                default -> {
                    Polygon shield = new Polygon();
                    shield.addPoint(cx, cy - 25);
                    shield.addPoint(cx + 24, cy - 13);
                    shield.addPoint(cx + 17, cy + 19);
                    shield.addPoint(cx, cy + 29);
                    shield.addPoint(cx - 17, cy + 19);
                    shield.addPoint(cx - 24, cy - 13);
                    g2.drawPolygon(shield);
                    g2.drawLine(cx - 9, cy, cx - 1, cy + 8);
                    g2.drawLine(cx - 1, cy + 8, cx + 13, cy - 10);
                }
            }
        }
    }

    private static class AnimatedLoginBackground extends JPanel {

        private int tick;
        private final Image fullBackground;

        AnimatedLoginBackground() {
            setLayout(new BorderLayout());
            setBackground(DARK);
            fullBackground = loadAsset("background_login_full.png");
            Timer timer = new Timer(45, e -> {
                tick++;
                repaint();
            });
            timer.start();
        }

        private Image loadAsset(String name) {
            java.net.URL resource = LoginFrame.class.getResource("/adrenasport/assets/" + name);
            if (resource != null) {
                return new ImageIcon(resource).getImage();
            }

            File file = new File("src/adrenasport/assets/" + name);
            if (file.exists()) {
                return new ImageIcon(file.getAbsolutePath()).getImage();
            }

            return null;
        }

@Override
protected void paintComponent(Graphics g) {

    super.paintComponent(g);

    Graphics2D g2 = (Graphics2D) g.create();

    g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
    );

    int w = getWidth();
    int h = getHeight();

    // الخلفية
    if (fullBackground != null) {

        paintCoverImage(g2, fullBackground, w, h);

    } else {

        g2.setColor(new Color(5, 5, 8));
        g2.fillRect(0, 0, w, h);
    }

    // طبقة تغميق
    g2.setPaint(new GradientPaint(
            0, 0,
            new Color(0,0,0,120),
            0, h,
            new Color(0,0,0,170)
    ));

    g2.fillRect(0, 0, w, h);

    g2.dispose();
}

        private void paintCoverImage(Graphics2D g2, Image image, int w, int h) {
            int iw = image.getWidth(this);
            int ih = image.getHeight(this);
            if (iw <= 0 || ih <= 0) {
                return;
            }

            double scale = Math.max(w / (double) iw, h / (double) ih);
            int drawW = (int) Math.ceil(iw * scale);
            int drawH = (int) Math.ceil(ih * scale);
            int x = (w - drawW) / 2;
            int y = (h - drawH) / 2;
            g2.drawImage(image, x, y, drawW, drawH, this);
        }

        private void paintImageAtmosphere(Graphics2D g2, int w, int h) {
            int scanX = Math.floorMod(tick * 5, Math.max(w + 260, 1)) - 130;
            g2.setPaint(new LinearGradientPaint(scanX, 0, scanX + 260, 0,
                    new float[]{0f, 0.5f, 1f},
                    new Color[]{new Color(255, 0, 0, 0), new Color(255, 32, 54, 42),
                            new Color(255, 0, 0, 0)}));
            g2.fillRect(Math.max(0, scanX), 0, Math.min(260, w), h);

            for (int i = 0; i < 30; i++) {
                int x = Math.floorMod(i * 143 + tick * (2 + i % 3), Math.max(w, 1));
                int y = Math.floorMod(i * 79 + tick * (1 + i % 2), Math.max(h, 1));
                int size = 2 + (i % 5 == 0 ? 2 : 0);
                int alpha = 55 + (i * 9) % 95;
                g2.setColor(new Color(255, 26, 46, alpha));
                g2.fillOval(x, y, size, size);
            }
        }

        private void paintCyberBase(Graphics2D g2, int w, int h) {
            g2.setPaint(new LinearGradientPaint(0, 0, w, h,
                    new float[]{0f, 0.35f, 0.72f, 1f},
                    new Color[]{
                            new Color(2, 3, 6),
                            new Color(8, 2, 5),
                            new Color(12, 4, 6),
                            new Color(2, 3, 6)
                    }));
            g2.fillRect(0, 0, w, h);

            for (int i = 0; i < 8; i++) {
                int alpha = 12 + i * 2;
                g2.setColor(new Color(255, 0, 18, alpha));
                g2.fillOval(-260 + i * 18, h / 3 - 160 + i * 12, 520 - i * 24, 420 - i * 20);
                g2.fillOval(w - 360 + i * 10, h - 350 + i * 8, 330 - i * 12, 300 - i * 12);
            }

            g2.setStroke(new BasicStroke(1.2f));
            g2.setColor(new Color(255, 38, 55, 64));
            int topDrift = Math.floorMod(tick * 2, 110);
            drawCircuitLine(g2, -80 + topDrift, 62, 360 + topDrift, 62);
            drawCircuitLine(g2, w - 520 - topDrift, 82, w - 110 - topDrift, 82);
            drawCircuitLine(g2, w - 320 + topDrift / 2, h - 78, w + 40, h - 78);

            g2.setPaint(new LinearGradientPaint(0, 0, w, 0,
                    new float[]{0f, 0.38f, 0.64f, 1f},
                    new Color[]{
                            new Color(120, 0, 14, 56),
                            new Color(0, 0, 0, 18),
                            new Color(0, 0, 0, 18),
                            new Color(140, 0, 18, 54)
                    }));
            g2.fillRect(0, 0, w, h);
        }

        private void drawCircuitLine(Graphics2D g2, int x1, int y, int x2, int endY) {
            int mid = (x1 + x2) / 2;
            int[] xs = {x1, x1 + 70, x1 + 86, mid - 28, mid - 8, mid + 18, x2 - 70, x2};
            int[] ys = {y, y, y - 12, y - 12, y, y, endY, endY};
            for (int i = 0; i < xs.length - 1; i++) {
                g2.drawLine(xs[i], ys[i], xs[i + 1], ys[i + 1]);
            }
            g2.fillOval(x1 + 68, y - 3, 6, 6);
            g2.fillOval(x2 - 72, endY - 3, 6, 6);
        }

        private void paintGrid(Graphics2D g2, int w, int h) {
            g2.setColor(new Color(255, 34, 52, 36));
            int offset = tick % 42;
            int horizon = Math.max(250, (int) (h * 0.55));
            for (int x = -offset; x < w; x += 42) {
                g2.drawLine(x, horizon, x + 120, h);
            }
            for (int y = horizon; y < h; y += 42) {
                g2.drawLine(0, y + offset / 3, w, y + offset / 3);
            }

            g2.setStroke(new BasicStroke(1.1f));
            g2.setColor(new Color(255, 38, 54, 55));
            int sweep = Math.floorMod(tick * 7, Math.max(w + 260, 1)) - 160;
            g2.drawLine(sweep, h - 210, sweep + 180, h - 210);
            g2.drawLine(w - sweep, 110, w - sweep - 180, 110);
        }

        private void paintGlow(Graphics2D g2, int w, int h) {
            for (int i = 260; i > 0; i -= 18) {
                int alpha = Math.max(4, 42 - i / 7);
                g2.setColor(new Color(255, 36, 54, alpha));
                g2.fillOval(w / 2 - i, h / 2 - i / 2, i * 2, i);
            }
            for (int i = 420; i > 0; i -= 30) {
                int alpha = Math.max(3, 26 - i / 22);
                g2.setColor(new Color(255, 74, 20, alpha));
                g2.fillOval(-120, h - 300, i, i / 2);
                g2.fillOval(w - i + 100, h - 310, i, i / 2);
            }

            int scanX = Math.floorMod(tick * 5, Math.max(w + 220, 1)) - 110;
            g2.setPaint(new LinearGradientPaint(scanX, 0, scanX + 180, 0,
                    new float[]{0f, 0.5f, 1f},
                    new Color[]{new Color(255, 0, 0, 0), new Color(255, 40, 55, 90), new Color(255, 0, 0, 0)}));
            g2.fillRect(scanX, 0, 180, h);
        }

        private void paintCyberDetails(Graphics2D g2, int w, int h) {
            g2.setStroke(new BasicStroke(2f));
            paintRunnerSilhouette(g2, 105, h / 2 + 18, 1.05f);
            paintDumbbell(g2, w - 215, 190);
            paintKettlebell(g2, w - 180, h - 210, 104);
            paintFloorNodes(g2, w, h);
        }

        private void paintRunnerSilhouette(Graphics2D g2, int x, int y, float scale) {
            Graphics2D c = (Graphics2D) g2.create();
            c.translate(x, y);
            c.scale(scale, scale);
            c.setStroke(new BasicStroke(11f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            c.setColor(new Color(255, 32, 52, 34));
            c.drawLine(-76, 28, -12, -18);
            c.drawLine(-12, -18, 32, 4);
            c.drawLine(-12, -18, -42, 58);
            c.drawLine(-42, 58, -108, 92);
            c.drawLine(4, 0, 58, -42);
            c.drawLine(32, 4, 82, 18);

            c.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            c.setColor(new Color(255, 45, 62, 122));
            c.drawOval(-19, -55, 28, 28);
            c.drawLine(-76, 28, -12, -18);
            c.drawLine(-12, -18, 32, 4);
            c.drawLine(-12, -18, -42, 58);
            c.drawLine(-42, 58, -108, 92);
            c.drawLine(4, 0, 58, -42);
            c.drawLine(32, 4, 82, 18);
            c.drawLine(-90, 68, -130, 70);
            c.drawLine(68, 12, 106, 0);
            c.dispose();
        }

        private void paintFloorNodes(Graphics2D g2, int w, int h) {
            g2.setStroke(new BasicStroke(1.5f));
            g2.setColor(new Color(255, 40, 60, 58));
            for (int i = 0; i < 10; i++) {
                int x = 80 + i * Math.max(90, w / 12);
                int y = h - 98 - (i % 3) * 28;
                int size = 5 + (i % 2) * 2;
                g2.fillOval(x, y, size, size);
                if (i < 9) {
                    g2.drawLine(x + size, y + size / 2, x + 62, y + 8);
                }
            }
        }

        private void paintKettlebell(Graphics2D g2, int x, int y, int size) {
            g2.setStroke(new BasicStroke(2f));
            for (int i = 18; i > 0; i -= 6) {
                g2.setColor(new Color(255, 38, 54, 10));
                g2.drawOval(x - i, y - i, size + i * 2, size + i * 2);
            }
            g2.setColor(new Color(255, 38, 54, 80));
            g2.drawArc(x + size / 4, y - 26, size / 2, 48, 180, -180);
            g2.drawRoundRect(x + size / 4, y - 18, size / 2, 30, 18, 18);
            g2.drawOval(x, y, size, size);
            g2.drawArc(x + 18, y + 16, size - 36, size - 38, 0, 180);
        }

        private void paintEnergyLine(Graphics2D g2, int w, int h) {
            int y = h - 88;
            g2.setStroke(new BasicStroke(2f));
            g2.setColor(new Color(180, 20, 34, 95));
            int center = w / 2;
            int[] xs = {center - 170, center - 90, center - 74, center - 62, center - 50, center - 42, center - 12, center, center + 10, center + 48, center + 170};
            int[] ys = {y, y, y - 10, y + 20, y - 18, y + 2, y + 2, y - 4, y + 2, y + 2, y + 2};
            for (int i = 0; i < xs.length - 1; i++) {
                g2.drawLine(xs[i], ys[i], xs[i + 1], ys[i + 1]);
            }
        }

        private void paintDumbbell(Graphics2D g2, int x, int y) {
            g2.setColor(new Color(255, 255, 255, 58));
            g2.setStroke(new BasicStroke(5f));
            g2.drawLine(x + 34, y + 28, x + 122, y + 28);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(x, y, 24, 56, 7, 7);
            g2.drawRoundRect(x + 25, y + 8, 22, 40, 7, 7);
            g2.drawRoundRect(x + 118, y + 8, 22, 40, 7, 7);
            g2.drawRoundRect(x + 141, y, 24, 56, 7, 7);
        }

        private void paintParticles(Graphics2D g2, int w, int h) {
            for (int i = 0; i < 46; i++) {
                int x = Math.floorMod(i * 137 + tick * (2 + i % 4), Math.max(w, 1));
                int y = 78 + Math.floorMod(i * 71 + tick * (1 + i % 3), Math.max(h - 90, 1));
                int alpha = 50 + (i * 11) % 125;
                g2.setColor(new Color(i % 3 == 0 ? 255 : 239, i % 3 == 0 ? 112 : 35, 42, alpha));
                int size = 2 + (i % 4 == 0 ? 2 : 0);
                g2.fillOval(x, y, size, size);
                if (i % 8 == 0) {
                    g2.setStroke(new BasicStroke(1f));
                    g2.drawLine(x - 22, y, x + 24, y);
                }
            }
        }

        private void paintScanlines(Graphics2D g2, int w, int h) {
            int offset = tick % 6;
            g2.setColor(new Color(0, 0, 0, 26));
            for (int y = -offset; y < h; y += 6) {
                g2.drawLine(0, y, w, y);
            }

            g2.setColor(new Color(255, 255, 255, 10));
            for (int i = 0; i < 80; i++) {
                int x = Math.floorMod(i * 97 + tick * 3, Math.max(w, 1));
                int y = Math.floorMod(i * 61 + tick, Math.max(h, 1));
                g2.fillRect(x, y, 1, 1);
            }
        }

        private void paintVignette(Graphics2D g2, int w, int h) {
            for (int i = 0; i < 10; i++) {
                int alpha = 8 + i * 3;
                g2.setColor(new Color(0, 0, 0, alpha));
                g2.drawRect(i, i, w - 1 - i * 2, h - 1 - i * 2);
            }
            g2.setPaint(new LinearGradientPaint(0, 0, 0, h,
                    new float[]{0f, 0.5f, 1f},
                    new Color[]{new Color(0, 0, 0, 150), new Color(0, 0, 0, 0), new Color(0, 0, 0, 130)}));
            g2.fillRect(0, 0, w, h);
        }
    }

    private static class SportsLogoPanel extends JPanel {

        SportsLogoPanel() {
            setOpaque(false);
            
            setPreferredSize(new Dimension(190, 96));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int cx = w / 2;
            Polygon badge = new Polygon();
            badge.addPoint(cx, 4);
            badge.addPoint(cx + 54, 26);
            badge.addPoint(cx + 46, 72);
            badge.addPoint(cx, 92);
            badge.addPoint(cx - 46, 72);
            badge.addPoint(cx - 54, 26);

            for (int i = 28; i > 0; i -= 7) {
                g2.setColor(new Color(255, 30, 45, 8));
                g2.fillOval(cx - 55 - i, 8 - i / 2, 110 + i * 2, 86 + i);
            }

            g2.setPaint(new LinearGradientPaint(0, 0, w, h,
                    new float[]{0f, 1f},
                    new Color[]{new Color(22, 23, 28, 235), new Color(9, 10, 13, 235)}));
            g2.fillPolygon(badge);

            g2.setStroke(new BasicStroke(2.4f));
            g2.setColor(RED);
            g2.drawPolygon(badge);

            g2.setStroke(new BasicStroke(2f));
            g2.setColor(new Color(255, 76, 42, 220));
            g2.drawLine(cx - 78, 68, cx - 28, 68);
            int[] xs = {cx - 28, cx - 18, cx - 10, cx - 2, cx + 8, cx + 16, cx + 26, cx + 78};
            int[] ys = {68, 68, 50, 80, 57, 68, 68, 68};
            for (int i = 0; i < xs.length - 1; i++) {
                g2.drawLine(xs[i], ys[i], xs[i + 1], ys[i + 1]);
            }

            g2.setFont(new Font("Segoe UI", Font.BOLD, 31));
            FontMetrics fm = g2.getFontMetrics();
            String text = "AS";
            int tx = cx - fm.stringWidth(text) / 2;
            g2.setColor(new Color(255, 255, 255, 70));
            g2.drawString(text, tx + 2, 54 + 2);
            g2.setColor(Color.WHITE);
            g2.drawString(text, tx, 54);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            g2.setColor(new Color(255, 119, 72));
            String sub = "SPORT";
            g2.drawString(sub, cx - g2.getFontMetrics().stringWidth(sub) / 2, 81);
            g2.dispose();
        }
    }

    private enum FieldIcon {
        MAIL,
        LOCK
    }

    private static class InputShell extends JPanel {

        private final JTextField field;
        private final FieldIcon icon;
        private boolean focused;

        InputShell(JTextField field, FieldIcon icon) {
            this.field = field;
            this.icon = icon;
            setOpaque(false);
           
            setLayout(new BorderLayout());
            setPreferredSize(new Dimension(470, 50));
            setBorder(new EmptyBorder(0, 48, 0, 14));
            add(field, BorderLayout.CENTER);

            field.addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    focused = true;
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    focused = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            g2.setColor(focused ? new Color(232, 0, 30, 18) : new Color(255, 255, 255, 10));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 8, 8);
            g2.setColor(focused ? new Color(255, 10, 46, 210) : new Color(255, 255, 255, 34));
            g2.setStroke(new BasicStroke(focused ? 1.35f : 1f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);

            if (focused) {
                g2.setPaint(new LinearGradientPaint(0, h - 2, w, h - 2,
                        new float[]{0f, 0.5f, 1f},
                        new Color[]{new Color(255, 10, 46, 0), HOT_RED, new Color(255, 10, 46, 0)}));
                g2.fillRect(1, h - 2, w - 2, 1);
            }

            g2.setColor(focused ? new Color(255, 50, 72, 225) : new Color(255, 255, 255, 96));
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            paintFieldIcon(g2, icon, 18, h / 2);
            g2.dispose();
            super.paintComponent(g);
        }

        private void paintFieldIcon(Graphics2D g2, FieldIcon kind, int x, int cy) {
            if (kind == FieldIcon.MAIL) {
                g2.drawRoundRect(x - 1, cy - 8, 22, 16, 3, 3);
                g2.drawLine(x, cy - 7, x + 10, cy + 2);
                g2.drawLine(x + 21, cy - 7, x + 11, cy + 2);
                return;
            }

            g2.drawRoundRect(x, cy - 3, 20, 14, 3, 3);
            g2.drawArc(x + 4, cy - 15, 12, 16, 0, 180);
            g2.fillOval(x + 9, cy + 3, 3, 3);
        }
    }

    private static class DividerPanel extends JPanel {

        private final String text;

        DividerPanel(String text) {
            this.text = text;
            setOpaque(false);
            setPreferredSize(new Dimension(470, 20));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            FontMetrics fm = g2.getFontMetrics();
            int textW = fm.stringWidth(text);
            int y = getHeight() / 2;
            int start = (getWidth() - textW) / 2;

            g2.setColor(new Color(255, 255, 255, 24));
            g2.drawLine(0, y, Math.max(0, start - 12), y);
            g2.drawLine(Math.min(getWidth(), start + textW + 12), y, getWidth(), y);
            g2.setColor(new Color(255, 255, 255, 72));
            g2.drawString(text, start, y + fm.getAscent() / 2 - 2);
            g2.dispose();
        }
    }

    private static class CyberCheckBox extends JCheckBox {

        CyberCheckBox(String text) {
            super(text);
            setIcon(null);
            setOpaque(false);
            setBorder(new EmptyBorder(0, 0, 0, 0));
            setContentAreaFilled(false);
            setForeground(MUTED);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        public Insets getInsets() {
            return new Insets(0, 24, 0, 0);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int boxY = (getHeight() - 16) / 2;
            g2.setColor(isSelected() ? RED : new Color(255, 255, 255, 18));
            g2.fillRoundRect(0, boxY, 16, 16, 3, 3);
            g2.setColor(isSelected() ? HOT_RED : new Color(255, 255, 255, 58));
            g2.drawRoundRect(0, boxY, 16, 16, 3, 3);

            if (isSelected()) {
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(Color.WHITE);
                g2.drawLine(4, boxY + 8, 7, boxY + 12);
                g2.drawLine(7, boxY + 12, 13, boxY + 4);
            }

            g2.setFont(getFont());
            g2.setColor(isRolloverEnabled() && getModel().isRollover() ? Color.WHITE : getForeground());
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(getText(), 24, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    private static class SplitWrapPanel extends JPanel {

        SplitWrapPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(0, 0, 0, 118));
            g2.fillRoundRect(
    10,
    10,
    getWidth() - 20,
    getHeight() - 20,
    28,
    28
);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class LoginSidePanel extends JPanel {

        private int phase;

        LoginSidePanel() {
            setOpaque(false);
            Timer timer = new Timer(45, e -> {
                phase++;
                repaint();
            });
            timer.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
g2.setComposite(
    java.awt.AlphaComposite.getInstance(
        java.awt.AlphaComposite.SRC_OVER,
        0.92f
    )
);
            g2.setPaint(new LinearGradientPaint(0, 0, w, h,
                    new float[]{0f, 0.52f, 1f},
                    new Color[]{new Color(5, 5, 8, 245), new Color(10, 10, 14, 238), new Color(22, 4, 8, 245)}));
            g2.fillRect(0, 0, w, h);

            int sweep = Math.floorMod(phase * 6, Math.max(w + 240, 1)) - 120;
            g2.setPaint(new LinearGradientPaint(sweep, 0, sweep + 240, 0,
                    new float[]{0f, 0.5f, 1f},
                    new Color[]{new Color(232, 0, 30, 0), HOT_RED, new Color(232, 0, 30, 0)}));
            g2.fillRect(Math.max(0, sweep), 0, Math.min(240, w), 3);

            g2.setColor(new Color(255, 255, 255, 22));
            g2.drawLine(0, 0, 0, h);
            g2.setColor(new Color(255, 35, 55, 56));
            g2.drawLine(1, 0, 1, h);

            int len = 22;
            int gap = 18;
            g2.setStroke(new BasicStroke(2f));
            g2.setColor(new Color(255, 35, 55, 150));
            g2.drawLine(gap, gap, gap + len, gap);
            g2.drawLine(gap, gap, gap, gap + len);
            g2.drawLine(w - gap, gap, w - gap - len, gap);
            g2.drawLine(w - gap, gap, w - gap, gap + len);
            g2.drawLine(gap, h - gap, gap + len, h - gap);
            g2.drawLine(gap, h - gap, gap, h - gap - len);
            g2.drawLine(w - gap, h - gap, w - gap - len, h - gap);
            g2.drawLine(w - gap, h - gap, w - gap, h - gap - len);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class HeroPanel extends JPanel {

        HeroPanel() {
            setOpaque(false);
            setLayout(new GridBagLayout());
            buildHeroContent();
        }

        private void buildHeroContent() {
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(0, 50, 0, 50);

            gbc.gridy = 0;
            gbc.insets = new Insets(0, 50, 30, 50);
            add(new RingLogoPanel(), gbc);

            JPanel brand = new AnimatedBrandTitle();
            gbc.gridy = 1;
            gbc.insets = new Insets(0, 50, 4, 50);
            add(brand, gbc);

            JLabel sub = new JLabel("FUEL YOUR PERFORMANCE", SwingConstants.CENTER);
            sub.setForeground(new Color(125, 132, 145));
            sub.setFont(new Font("Segoe UI", Font.BOLD, 13));
            gbc.gridy = 2;
            gbc.insets = new Insets(0, 50, 46, 50);
            add(sub, gbc);

            JPanel stats = new StatsPanel();
            stats.setPreferredSize(new Dimension(360, 88));
            gbc.gridy = 3;
            gbc.insets = new Insets(0, 50, 36, 50);
            add(stats, gbc);

            JPanel icons = new SportIconsPanel();
            icons.setPreferredSize(new Dimension(330, 54));
            gbc.gridy = 4;
            gbc.insets = new Insets(0, 50, 0, 50);
            add(icons, gbc);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setPaint(new LinearGradientPaint(0, 0, w, h,
                    new float[]{0f, 0.54f, 1f},
                    new Color[]{new Color(4, 4, 7, 210), new Color(12, 12, 16, 204), new Color(6, 6, 8, 218)}));
            g2.fillRect(0, 0, w, h);

            g2.setColor(new Color(220, 20, 40, 12));
            g2.rotate(Math.toRadians(35), w - 120, 85);
            g2.fillRoundRect(w - 260, -90, 320, 320, 8, 8);
            g2.rotate(Math.toRadians(-35), w - 120, 85);
            g2.rotate(Math.toRadians(35), 90, h - 90);
            g2.fillRoundRect(-110, h - 190, 245, 245, 8, 8);
            g2.rotate(Math.toRadians(-35), 90, h - 90);

            g2.setStroke(new BasicStroke(2f));
            g2.setColor(new Color(220, 20, 40, 42));
            int y = h - 46;
            int[] xs = {0, 62, 82, 94, 106, 118, 146, 240, 260, w};
            int[] ys = {y, y, y - 9, y + 15, y - 30, y + 16, y, y, y - 4, y - 4};
            for (int i = 0; i < xs.length - 1; i++) {
                g2.drawLine(xs[i], ys[i], xs[i + 1], ys[i + 1]);
            }

            g2.setPaint(new LinearGradientPaint(w - 2, 0, w - 2, h,
                    new float[]{0f, 0.30f, 0.70f, 1f},
                    new Color[]{new Color(232, 0, 30, 0), new Color(255, 20, 45, 190),
                            new Color(255, 20, 45, 190), new Color(232, 0, 30, 0)}));
            g2.fillRect(w - 2, 0, 2, h);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class RingLogoPanel extends JPanel {

        private int pulse;

        RingLogoPanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(160, 140));
            Timer timer = new Timer(55, e -> {
                pulse++;
                repaint();
            });
            timer.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int cx = getWidth() / 2;
            int cy = getHeight() / 2;

            g2.rotate(Math.toRadians(34), cx, cy);
            g2.setColor(new Color(239, 35, 60, 16));
            g2.fillRoundRect(cx - 118, cy - 76, 190, 76, 10, 10);
            g2.setColor(new Color(239, 35, 60, 9));
            g2.fillRoundRect(cx - 96, cy + 6, 170, 58, 10, 10);
            g2.rotate(Math.toRadians(-34), cx, cy);

            int wave = (int) (Math.sin(pulse * 0.09) * 5);
            for (int i = 0; i < 4; i++) {
                int radius = 48 + i * 11 + Math.max(0, wave);
                int alpha = Math.max(8, 38 - i * 8);
                g2.setColor(new Color(239, 35, 60, alpha));
                g2.setStroke(new BasicStroke(i == 0 ? 2.3f : 1.1f));
                g2.drawOval(cx - radius, cy - radius, radius * 2, radius * 2);
            }

            g2.setColor(new Color(8, 9, 11));
            g2.fillOval(cx - 54, cy - 54, 108, 108);

            g2.setPaint(new LinearGradientPaint(cx - 52, cy - 52, cx + 52, cy + 52,
                    new float[]{0f, 1f},
                    new Color[]{new Color(35, 36, 42), new Color(8, 9, 11)}));
            g2.fillOval(cx - 50, cy - 50, 100, 100);

            g2.setStroke(new BasicStroke(2.6f));
            g2.setColor(RED);
            g2.drawOval(cx - 54, cy - 54, 108, 108);
            g2.setColor(new Color(255, 70, 88, 85));
            g2.drawOval(cx - 47, cy - 47, 94, 94);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 45));
            String a = "A";
            String s = "S";
            FontMetrics fm = g2.getFontMetrics();
            int total = fm.stringWidth(a + s);
            int tx = cx - total / 2;
            int ty = cy + 16;
            g2.setColor(new Color(0, 0, 0, 90));
            g2.drawString(a, tx + 2, ty + 2);
            g2.drawString(s, tx + fm.stringWidth(a) + 2, ty + 2);
            g2.setColor(new Color(248, 250, 252));
            g2.drawString(a, tx, ty);
            g2.setColor(RED);
            g2.drawString(s, tx + fm.stringWidth(a), ty);
            g2.dispose();
        }
    }

    private static class AnimatedBrandTitle extends JPanel {

        private static final String BRAND = "ADRENASPORT";
        private int tick;

        AnimatedBrandTitle() {
            setOpaque(false);
            setPreferredSize(new Dimension(430, 62));
            Timer timer = new Timer(42, e -> {
                tick++;
                repaint();
            });
            timer.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Font font = new Font("Arial Black", Font.BOLD, 42);
            g2.setFont(font);
            FontMetrics fm = g2.getFontMetrics();

            int spacing = 3;
            int totalWidth = 0;
            for (int i = 0; i < BRAND.length(); i++) {
                totalWidth += fm.charWidth(BRAND.charAt(i));
                if (i < BRAND.length() - 1) {
                    totalWidth += spacing;
                }
            }

            int x = (getWidth() - totalWidth) / 2;
            int baseY = (getHeight() - fm.getHeight()) / 2 + fm.getAscent() + 2;
            int cycle = 172;
            int t = tick % cycle;

            for (int i = 0; i < BRAND.length(); i++) {
                char ch = BRAND.charAt(i);
                float reveal = revealAmount(t, i);
                if (reveal <= 0.02f) {
                    x += fm.charWidth(ch) + spacing;
                    continue;
                }

                boolean sport = i >= 6;
                int yOffset = Math.round((1f - reveal) * 16f);
                int alpha = Math.min(255, Math.max(0, Math.round(reveal * 255)));
                Color main = sport
                        ? new Color(255, 10, 46, alpha)
                        : new Color(255, 255, 255, alpha);

                g2.setColor(new Color(255, 10, 46, Math.min(120, alpha / 2)));
                g2.drawString(String.valueOf(ch), x + 2, baseY + yOffset + 2);
                g2.setColor(new Color(0, 0, 0, Math.min(140, alpha / 2)));
                g2.drawString(String.valueOf(ch), x + 3, baseY + yOffset + 3);
                g2.setColor(main);
                g2.drawString(String.valueOf(ch), x, baseY + yOffset);

                x += fm.charWidth(ch) + spacing;
            }

            if (t > 70 && t < 132) {
                float sweep = (t - 70) / 62f;
                int sweepX = (int) ((getWidth() + 90) * sweep) - 45;
                g2.setPaint(new LinearGradientPaint(sweepX - 45, 0, sweepX + 45, 0,
                        new float[]{0f, 0.5f, 1f},
                        new Color[]{new Color(255, 255, 255, 0), new Color(255, 255, 255, 72),
                                new Color(255, 255, 255, 0)}));
                g2.fillRect(sweepX - 45, 0, 90, getHeight());
            }

            g2.dispose();
        }

        private float revealAmount(int t, int index) {
            int start = index * 5;
            int duration = 14;
            if (t < start) {
                return 0f;
            }

            if (t > 140) {
                float fade = 1f - ((t - 140) / 32f);
                return Math.max(0f, fade);
            }

            float raw = Math.min(1f, (t - start) / (float) duration);
            return (float) (1.0 - Math.pow(1.0 - raw, 3.0));
        }
    }

    private static class TapePanel extends JPanel {

        TapePanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new LinearGradientPaint(0, 0, getWidth(), 0,
                    new float[]{0f, 0.5f, 1f},
                    new Color[]{new Color(220, 20, 40, 0), RED, new Color(255, 100, 0, 0)}));
            g2.fillRoundRect(0, 7, getWidth(), 4, 4, 4);
            g2.dispose();
        }
    }

    private static class SportIconsPanel extends JPanel {

        SportIconsPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int gap = 13;
            int size = 48;
            int start = (getWidth() - (size * 5 + gap * 4)) / 2;
            for (int i = 0; i < 5; i++) {
                int x = start + i * (size + gap);
                g2.setPaint(new LinearGradientPaint(x, 5, x + size, 5 + size,
                        new float[]{0f, 1f},
                        new Color[]{new Color(31, 32, 38, 230), new Color(12, 13, 16, 230)}));
                g2.fillRoundRect(x, 3, size, size, 11, 11);
                g2.setColor(i == 1 ? new Color(239, 35, 60, 145) : new Color(255, 255, 255, 28));
                g2.drawRoundRect(x, 3, size, size, 11, 11);
                g2.setColor(switch (i) {
                    case 0 -> new Color(255, 189, 64);
                    case 1 -> new Color(97, 156, 255);
                    case 2 -> new Color(255, 105, 55);
                    case 3 -> new Color(255, 78, 135);
                    default -> new Color(255, 130, 45);
                });
                g2.setStroke(new BasicStroke(2f));
                paintIcon(g2, i, x, 3, size);
            }
            g2.dispose();
        }

        private void paintIcon(Graphics2D g2, int type, int x, int y, int s) {
            int cx = x + s / 2;
            int cy = y + s / 2;
            switch (type) {
                case 0 -> {
                    g2.drawLine(cx - 13, cy + 8, cx + 13, cy - 8);
                    g2.drawRoundRect(cx - 17, cy + 4, 10, 14, 4, 4);
                    g2.drawRoundRect(cx + 7, cy - 18, 10, 14, 4, 4);
                }
                case 1 -> {
                    g2.drawOval(cx - 13, cy - 13, 26, 26);
                    g2.drawLine(cx - 10, cy, cx + 10, cy);
                    g2.drawArc(cx - 9, cy - 13, 18, 26, 90, 180);
                    g2.drawArc(cx - 9, cy - 13, 18, 26, -90, 180);
                }
                case 2 -> {
                    g2.drawOval(cx - 4, cy - 16, 8, 8);
                    g2.drawLine(cx, cy - 7, cx - 7, cy + 5);
                    g2.drawLine(cx, cy - 7, cx + 10, cy);
                    g2.drawLine(cx - 7, cy + 5, cx - 16, cy + 15);
                    g2.drawLine(cx - 7, cy + 5, cx + 8, cy + 15);
                }
                case 3 -> {
                    g2.drawOval(cx - 11, cy - 14, 22, 28);
                    g2.drawLine(cx - 6, cy - 3, cx + 6, cy + 3);
                    g2.drawLine(cx + 6, cy - 3, cx - 6, cy + 3);
                }
                default -> {
                    g2.drawOval(cx - 13, cy - 13, 26, 26);
                    g2.drawLine(cx, cy - 13, cx, cy + 13);
                    g2.drawArc(cx - 13, cy - 6, 26, 12, 0, 180);
                    g2.drawArc(cx - 13, cy - 6, 26, 12, 180, 180);
                }
            }
        }
    }

    private static class StatsPanel extends JPanel {

        private int tick;

        StatsPanel() {
            setOpaque(false);
            Timer timer = new Timer(45, e -> {
                tick++;
                repaint();
            });
            timer.start();
        }

        @Override
protected void paintComponent(Graphics g) {
    Graphics2D g2 = (Graphics2D) g.create();

    g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
    );

    double progress = Math.min(1.0, tick / 70.0);

    // حركة سلسة
    progress = 1 - Math.pow(1 - progress, 3);

    int products = (int) (5000 * progress);
    int customers = (int) (12000 * progress);
    int satisfaction = (int) (98 * progress);

    String[] nums = {
        "+" + (products / 1000) + "K",
        (customers / 1000) + "K",
        satisfaction + "%"
    };

    String[] labels = {
        "PRODUCTS",
        "CUSTOMERS",
        "SATISFIED"
    };

    int gap = 2;
    int cardW = (getWidth() - gap * 2) / 3;

    for (int i = 0; i < 3; i++) {

        int x = i * (cardW + gap);

        // خلفية الكارد
        g2.setPaint(new LinearGradientPaint(
                x,
                0,
                x,
                getHeight(),
                new float[]{0f, 1f},
                new Color[]{
                    new Color(232, 0, 30, 25),
                    new Color(255, 255, 255, 10)
                }
        ));

        g2.fillRoundRect(
                x,
                0,
                cardW,
                getHeight() - 1,
                14,
                14
        );

        // البوردر
        g2.setColor(new Color(255, 0, 40, 80));

        g2.drawRoundRect(
                x,
                0,
                cardW,
                getHeight() - 1,
                14,
                14
        );

        // لمعة متحركة
        int shine = (tick * 6 + i * 50) % (cardW + 100);

        g2.setPaint(new LinearGradientPaint(
                x + shine - 60,
                0,
                x + shine,
                0,
                new float[]{0f, 0.5f, 1f},
                new Color[]{
                    new Color(255,255,255,0),
                    new Color(255,255,255,70),
                    new Color(255,255,255,0)
                }
        ));

        g2.fillRoundRect(
                x,
                0,
                cardW,
                getHeight(),
                14,
                14
        );

        // الرقم
        g2.setFont(new Font("Segoe UI", Font.BOLD, 30));

        g2.setColor(i == 1 ? Color.WHITE : RED);

        FontMetrics fm = g2.getFontMetrics();

        g2.drawString(
                nums[i],
                x + (cardW - fm.stringWidth(nums[i])) / 2,
                38
        );

        // النص الصغير
        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));

        g2.setColor(new Color(140, 145, 155));

        fm = g2.getFontMetrics();

        g2.drawString(
                labels[i],
                x + (cardW - fm.stringWidth(labels[i])) / 2,
                66
        );
    }

    g2.dispose();
}
    }

    private static class RoundedPanel extends JPanel {

        RoundedPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            RoundRectangle2D shape = new RoundRectangle2D.Float(0, 0, w - 1, h - 1, 24, 24);

            g2.setColor(new Color(255, 30, 45, 42));
            g2.fillRoundRect(7, 7, w - 14, h - 10, 24, 24);

            g2.setColor(PANEL);
            g2.fill(shape);

            g2.setStroke(new BasicStroke(1.4f));
            g2.setColor(new Color(255, 45, 62, 160));
            g2.draw(shape);

            g2.setStroke(new BasicStroke(2f));
            g2.setColor(RED);
            int len = 26;
            int gap = 13;
            g2.drawLine(gap, gap, gap + len, gap);
            g2.drawLine(gap, gap, gap, gap + len);
            g2.drawLine(w - gap, gap, w - gap - len, gap);
            g2.drawLine(w - gap, gap, w - gap, gap + len);
            g2.drawLine(gap, h - gap, gap + len, h - gap);
            g2.drawLine(gap, h - gap, gap, h - gap - len);
            g2.drawLine(w - gap, h - gap, w - gap - len, h - gap);
            g2.drawLine(w - gap, h - gap, w - gap, h - gap - len);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class GlowBorder extends javax.swing.border.AbstractBorder {

        private final Color color;
        private final int arc;

        GlowBorder(Color color, int arc) {
            this.color = color;
            this.arc = arc;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.1f));
            g2.drawRoundRect(x, y, width - 1, height - 1, arc, arc);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(1, 1, 1, 1);
        }
    }

    private static class GradientButton extends JButton {

        private final boolean primary;

        GradientButton(String text, boolean primary) {
            super(text);
            this.primary = primary;
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, primary ? 15 : 12));
            setPreferredSize(primary ? new Dimension(470, 54) : new Dimension(220, 34));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            boolean hover = getModel().isRollover();
            boolean pressed = getModel().isPressed();

            if (primary) {
                g2.setPaint(new LinearGradientPaint(0, 0, w, 0,
                        new float[]{0f, 0.55f, 1f},
                        pressed
                                ? new Color[]{new Color(115, 0, 14), new Color(165, 8, 28), new Color(95, 0, 12)}
                                : hover
                                ? new Color[]{new Color(190, 7, 31), new Color(245, 32, 60), new Color(155, 0, 23)}
                                : new Color[]{new Color(145, 0, 20), new Color(218, 12, 42), new Color(120, 0, 18)}));
                g2.fillRoundRect(0, 0, w, h, 34, 34);

                g2.setColor(new Color(255, 255, 255, hover ? 36 : 22));
                g2.drawRoundRect(1, 1, w - 3, h - 3, 34, 34);
            } else {
                g2.setColor(hover ? new Color(75, 18, 25, 210) : new Color(12, 13, 17, 205));
                g2.fillRoundRect(0, 0, w, h, 24, 24);
                g2.setColor(hover ? new Color(255, 72, 92, 150) : new Color(255, 255, 255, 32));
                g2.drawRoundRect(1, 1, w - 3, h - 3, 24, 24);
            }

            super.paintComponent(g);
            g2.dispose();
        }
    }

    private static class PlaceholderTextField extends JTextField {

        private final String placeholder;

        PlaceholderTextField(String placeholder) {
            this.placeholder = placeholder;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            paintPlaceholder(g, getText(), placeholder);
        }
    }

    private static class PlaceholderPasswordField extends JPasswordField {

        private final String placeholder;

        PlaceholderPasswordField(String placeholder) {
            this.placeholder = placeholder;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            paintPlaceholder(g, new String(getPassword()), placeholder);
        }
    }
    private void startTypingAnimation() {

    String text = "LOGIN";

    Timer timer = new Timer(140, null);

    timer.addActionListener(new java.awt.event.ActionListener() {

        int index = 0;

        @Override
        public void actionPerformed(java.awt.event.ActionEvent e) {

            if (index <= text.length()) {

                String current = text.substring(0, index);

                if (current.endsWith("IN")) {

                    current = current.replace(
                        "IN",
                        "<span style='color:#ff0a2e'>IN</span>"
                    );
                }

                titleLabel.setText(
                    "<html>" + current + "</html>"
                );

                index++;

            } else {

                timer.stop();
            }
        }
    });

    timer.start();
}

    private static void paintPlaceholder(Graphics g, String value, String placeholder) {
        if (value != null && !value.isEmpty()) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(new Color(112, 118, 128));
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(placeholder, 16, (48 - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
