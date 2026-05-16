package adrenasport.view;

import adrenasport.dao.UserDAO;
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
import java.awt.Shape;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.net.URL;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class SignUpDialog extends JDialog {

    private static final Color RED = new Color(238, 35, 45);
    private static final Color RED_HOT = new Color(255, 57, 72);
    private static final Color DARK = new Color(6, 7, 10);
    private static final Color CARD = new Color(14, 16, 21);
    private static final Color FIELD = new Color(18, 21, 27);
    private static final Color FIELD_LINE = new Color(55, 61, 72);
    private static final Color TEXT = new Color(234, 237, 243);
    private static final Color MUTED = new Color(139, 145, 157);

    private final PlaceholderTextField firstNameField = new PlaceholderTextField("First Name");
    private final PlaceholderTextField lastNameField = new PlaceholderTextField("Last Name");
    private final PlaceholderTextField emailField = new PlaceholderTextField("Enter your email");
    private final PlaceholderTextField phoneField = new PlaceholderTextField("Enter your phone number");
    private final PlaceholderPasswordField passwordField = new PlaceholderPasswordField("Create a password");
    private final PlaceholderPasswordField confirmPasswordField = new PlaceholderPasswordField("Confirm your password");
    private final JComboBox<String> genderBox = new JComboBox<>();
    private final JComboBox<String> joinAsBox = new JComboBox<>();
    private final SportCheckBox termsBox = new SportCheckBox();
    private final UserDAO userDAO = new UserDAO();

    public SignUpDialog(JFrame parent) {
        super(parent, "Sign Up", true);
        setSize(900, 800);
        setMinimumSize(new Dimension(840, 740));
        setLocationRelativeTo(parent);
        setResizable(true);
        setContentPane(buildRoot());
    }

    private JPanel buildRoot() {
        BackgroundPanel root = new BackgroundPanel();
        root.setLayout(new BorderLayout());

        LeftPanel leftPanel = new LeftPanel();
        leftPanel.setPreferredSize(new Dimension(260, 760));
        root.add(leftPanel, BorderLayout.WEST);

        JPanel formArea = new JPanel(new GridBagLayout());
        formArea.setOpaque(false);
        formArea.setBorder(new EmptyBorder(26, 26, 24, 30));

        FormCard card = new FormCard();
        card.setPreferredSize(new Dimension(610, 670));
        formArea.add(card);
        root.add(formArea, BorderLayout.CENTER);

        return root;
    }

    private class FormCard extends JPanel {
        FormCard() {
            setOpaque(false);
            setLayout(new GridBagLayout());
            setBorder(new EmptyBorder(30, 30, 28, 30));
            buildForm();
        }

        private void buildForm() {
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.gridwidth = 2;
            gbc.weightx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;

            JLabel eyebrow = new JLabel("CREATE ACCOUNT", SwingConstants.CENTER);
            eyebrow.setForeground(RED);
            eyebrow.setFont(new Font("Segoe UI", Font.BOLD, 13));
            gbc.insets = new Insets(0, 0, 4, 0);
            add(eyebrow, gbc);

            JLabel title = new JLabel("<html><span style='color:white'>JOIN </span><span style='color:#ee232d'>ADRENASPORT</span></html>", SwingConstants.CENTER);
            title.setFont(new Font("Impact", Font.PLAIN, 36));
            title.setForeground(Color.WHITE);
            gbc.gridy++;
            gbc.insets = new Insets(0, 0, 16, 0);
            add(title, gbc);

            JLabel subtitle = new JLabel("Fill in your details below to get started.", SwingConstants.CENTER);
            subtitle.setForeground(MUTED);
            subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            gbc.gridy++;
            gbc.insets = new Insets(0, 0, 18, 0);
            add(subtitle, gbc);

            addLabel(gbc, "FULL NAME", 0, 18);
            gbc.gridy++;
            gbc.gridwidth = 1;
            gbc.insets = new Insets(0, 0, 15, 10);
            add(new FieldShell(firstNameField, IconKind.USER, null), gbc);

            gbc.gridx = 1;
            gbc.insets = new Insets(0, 10, 15, 0);
            add(new FieldShell(lastNameField, IconKind.USER, null), gbc);

            gbc.gridx = 0;
            gbc.gridwidth = 2;
            addLabel(gbc, "EMAIL ADDRESS", 0, 0);
            gbc.gridy++;
            gbc.insets = new Insets(0, 0, 15, 0);
            add(new FieldShell(emailField, IconKind.MAIL, null), gbc);

            addLabel(gbc, "PHONE NUMBER", 0, 0);
            gbc.gridy++;
            gbc.insets = new Insets(0, 0, 15, 0);
            add(new FieldShell(phoneField, IconKind.PHONE, null), gbc);

            gbc.gridwidth = 1;
            addLabel(gbc, "PASSWORD", 0, 0);
            addLabel(gbc, "CONFIRM PASSWORD", 1, 0);

            JButton passwordEye = new EyeButton();
            passwordEye.addActionListener(e -> togglePassword(passwordField));
            JButton confirmEye = new EyeButton();
            confirmEye.addActionListener(e -> togglePassword(confirmPasswordField));

            gbc.gridy++;
            gbc.gridx = 0;
            gbc.insets = new Insets(0, 0, 15, 10);
            add(new FieldShell(passwordField, IconKind.LOCK, passwordEye), gbc);
            gbc.gridx = 1;
            gbc.insets = new Insets(0, 10, 15, 0);
            add(new FieldShell(confirmPasswordField, IconKind.LOCK, confirmEye), gbc);

            genderBox.setModel(new DefaultComboBoxModel<>(new String[]{"Select gender", "Male", "Female"}));
            joinAsBox.setModel(new DefaultComboBoxModel<>(new String[]{"Select an option", "Customer", "Athlete", "Coach", "Gym Owner"}));
            styleCombo(genderBox);
            styleCombo(joinAsBox);

            addLabel(gbc, "GENDER", 0, 0);
            addLabel(gbc, "I WANT TO JOIN AS", 1, 0);

            gbc.gridy++;
            gbc.gridx = 0;
            gbc.insets = new Insets(0, 0, 15, 10);
            add(new FieldShell(genderBox, IconKind.USER, null), gbc);
            gbc.gridx = 1;
            gbc.insets = new Insets(0, 10, 15, 0);
            add(new FieldShell(joinAsBox, IconKind.BRIEFCASE, null), gbc);

            JPanel termsRow = new JPanel(new BorderLayout(8, 0));
            termsRow.setOpaque(false);
            JLabel termsText = new JLabel("<html>I agree to the <span style='color:#ee232d'>Terms & Conditions</span> and <span style='color:#ee232d'>Privacy Policy</span></html>");
            termsText.setForeground(MUTED);
            termsText.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            termsRow.add(termsBox, BorderLayout.WEST);
            termsRow.add(termsText, BorderLayout.CENTER);

            gbc.gridy++;
            gbc.gridx = 0;
            gbc.gridwidth = 2;
            gbc.insets = new Insets(2, 0, 17, 0);
            add(termsRow, gbc);

            JButton createButton = new CreateButton("CREATE ACCOUNT");
            createButton.addActionListener(e -> createAccount());
            gbc.gridy++;
            gbc.insets = new Insets(0, 0, 14, 0);
            add(createButton, gbc);

            JButton signIn = new TextButton("Already have an account? Sign In");
            signIn.addActionListener(e -> dispose());
            gbc.gridy++;
            gbc.insets = new Insets(0, 0, 0, 0);
            add(signIn, gbc);
        }

        private void addLabel(GridBagConstraints gbc, String text, int x, int topInset) {
            JLabel label = new JLabel(text);
            label.setForeground(new Color(218, 222, 230));
            label.setFont(new Font("Segoe UI", Font.BOLD, 12));
            gbc.gridx = x;
            gbc.gridy++;
            gbc.gridwidth = 1;
            gbc.insets = new Insets(topInset, x == 0 ? 0 : 10, 7, 0);
            add(label, gbc);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();

            g2.setColor(new Color(0, 0, 0, 92));
            g2.fillRoundRect(12, 14, w - 20, h - 20, 14, 14);

            Shape card = new RoundRectangle2D.Double(0, 0, w - 1, h - 1, 14, 14);
            g2.setPaint(new LinearGradientPaint(0, 0, w, h,
                    new float[]{0f, 0.65f, 1f},
                    new Color[]{new Color(17, 19, 24, 244), new Color(9, 11, 15, 248), new Color(14, 16, 21, 246)}));
            g2.fill(card);
            g2.setColor(new Color(238, 35, 45, 160));
            g2.draw(card);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private void togglePassword(JPasswordField field) {
        field.setEchoChar(field.getEchoChar() == 0 ? '\u2022' : (char) 0);
    }

    private void createAccount() {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String confirmPassword = new String(confirmPasswordField.getPassword()).trim();
        String gender = String.valueOf(genderBox.getSelectedItem());

        if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty()
                || phone.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all required fields.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "Password and confirm password do not match.");
            return;
        }

        if (!termsBox.isSelected()) {
            JOptionPane.showMessageDialog(this, "Please agree to the terms before creating an account.");
            return;
        }

        if ("Select gender".equals(gender)) {
            gender = "Other";
        }

        boolean created = userDAO.registerCustomer(
                firstName,
                lastName,
                email,
                password,
                phone,
                gender,
                "2000-01-01",
                0
        );

        if (created) {
            JOptionPane.showMessageDialog(this, "Account created successfully. You can login now.");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Email already exists or account could not be created.");
        }
    }

    private static Graphics2D quality(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g2;
    }

    static class AccountBackgroundPanel extends JPanel {
        AccountBackgroundPanel() {
            setLayout(new BorderLayout());
            setBackground(DARK);
        }
    }

    static class AccountCardPanel extends JPanel {
        AccountCardPanel() {
            setOpaque(false);
            setBorder(BorderFactory.createLineBorder(new Color(128, 25, 35), 1));
        }
    }

    static class AccentButton extends JButton {
        AccentButton(String text) {
            super(text);
            setBackground(RED);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setFocusPainted(false);
            setBorder(new EmptyBorder(12, 18, 12, 18));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
    }

    private static class BackgroundPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();
            g2.setPaint(new LinearGradientPaint(0, 0, w, h,
                    new float[]{0f, 0.52f, 1f},
                    new Color[]{new Color(3, 4, 7), new Color(14, 8, 11), new Color(5, 6, 9)}));
            g2.fillRect(0, 0, w, h);

            g2.setPaint(new GradientPaint(w, 0, new Color(238, 35, 45, 42),
                    w / 2, h / 2, new Color(238, 35, 45, 0)));
            g2.fillRect(0, 0, w, h);

            g2.setColor(new Color(238, 35, 45, 35));
            for (int y = 12; y < h; y += 12) {
                for (int x = 20; x < w; x += 18) {
                    g2.fillRect(x, y, 1, 1);
                }
            }
            g2.dispose();
        }
    }

    private static class LeftPanel extends JPanel {
        private final Image leftImage = loadImage("signup-left-runner.png");

        LeftPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();

            g2.setPaint(new LinearGradientPaint(0, 0, w, h,
                    new float[]{0f, 1f},
                    new Color[]{new Color(6, 8, 12), new Color(11, 4, 6)}));
            g2.fillRect(0, 0, w, h);

            if (leftImage != null) {
                drawImageFitWidth(g2, leftImage, 0, 0, w);
                g2.setPaint(new LinearGradientPaint(0, 0, 0, h,
                        new float[]{0f, 0.58f, 1f},
                        new Color[]{new Color(0, 0, 0, 0), new Color(0, 0, 0, 40), new Color(0, 0, 0, 235)}));
                g2.fillRect(0, 0, w, h);
            } else {
                drawLogo(g2, 36, 54);
                drawAthletePanel(g2, 8, 128, w - 24, 318);
            }

            drawDots(g2, w, h);
            drawHeroCopy(g2, 36, h - 205);
            drawRightAccent(g2, w, h);
            g2.dispose();
        }

        private void drawRightAccent(Graphics2D g2, int w, int h) {
            g2.setColor(new Color(238, 35, 45, 225));
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int midY = h / 2 - 25;
            g2.drawLine(w - 4, 0, w - 58, midY);
            g2.drawLine(w - 58, midY, w - 4, h);

            g2.setColor(new Color(238, 35, 45, 55));
            g2.fillPolygon(
                    new int[]{w - 4, w, w, w - 58},
                    new int[]{0, 0, h, midY},
                    4
            );
        }

        private void drawLogo(Graphics2D g2, int x, int y) {
            g2.setColor(RED);
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x + 6, y + 50, x + 24, y + 18);
            g2.drawLine(x + 24, y + 18, x + 42, y + 35);
            g2.drawLine(x + 22, y + 44, x + 9, y + 64);
            g2.drawLine(x + 35, y + 43, x + 55, y + 48);
            g2.fillOval(x + 35, y + 5, 9, 9);

            g2.setFont(new Font("Segoe UI", Font.BOLD | Font.ITALIC, 24));
            g2.setColor(Color.WHITE);
            g2.drawString("ADRENA", x + 62, y + 30);
            g2.setColor(RED);
            g2.drawString("SPORT", x + 62, y + 57);
        }

        private void drawAthletePanel(Graphics2D g2, int x, int y, int w, int h) {
            Path2D panel = new Path2D.Double();
            panel.moveTo(x + 22, y);
            panel.lineTo(x + w - 8, y + 20);
            panel.lineTo(x + w - 62, y + h - 28);
            panel.lineTo(x + 34, y + h);
            panel.closePath();

            g2.setPaint(new LinearGradientPaint(x, y, x + w, y + h,
                    new float[]{0f, 1f},
                    new Color[]{new Color(21, 25, 30), new Color(5, 6, 8)}));
            g2.fill(panel);
            g2.setColor(new Color(238, 35, 45, 175));
            g2.setStroke(new BasicStroke(2f));
            g2.draw(panel);

            g2.setClip(panel);
            g2.setColor(new Color(255, 255, 255, 18));
            for (int i = 0; i < 6; i++) {
                g2.fillOval(x + 20 + i * 34, y + 38 + i * 11, 88, 34);
            }

            g2.setColor(new Color(195, 200, 208, 58));
            g2.fillOval(x + 74, y + 104, 58, 58);
            g2.setStroke(new BasicStroke(13f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x + 105, y + 162, x + 143, y + 207);
            g2.drawLine(x + 102, y + 163, x + 56, y + 204);
            g2.drawLine(x + 140, y + 207, x + 181, y + 238);
            g2.drawLine(x + 134, y + 209, x + 96, y + 257);
            g2.drawLine(x + 115, y + 170, x + 177, y + 150);
            g2.drawLine(x + 88, y + 174, x + 50, y + 144);
            g2.setClip(null);
        }

        private void drawHeroCopy(Graphics2D g2, int x, int y) {
            g2.setFont(new Font("Impact", Font.PLAIN, 25));
            g2.setColor(Color.WHITE);
            g2.drawString("GEAR UP.", x, y);
            g2.drawString("PERFORM MORE.", x, y + 29);
            g2.setColor(RED);
            g2.drawString("LIVE YOUR SPORT.", x, y + 58);

            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x, y + 84, x + 58, y + 84);

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.setColor(MUTED);
            g2.drawString("Create your account and start", x, y + 111);
            g2.drawString("your journey with AdrenaSport.", x, y + 130);
        }

        private void drawDots(Graphics2D g2, int w, int h) {
            g2.setColor(new Color(238, 35, 45, 55));
            for (int yy = h - 330; yy < h - 20; yy += 10) {
                for (int xx = 24; xx < w - 35; xx += 12) {
                    g2.fillRect(xx, yy, 1, 1);
                }
            }
        }
    }

    private static class FieldShell extends JPanel {
        FieldShell(Component input, IconKind icon, Component end) {
            setLayout(new BorderLayout());
            setOpaque(false);
            setPreferredSize(new Dimension(232, 39));
            setMinimumSize(new Dimension(232, 39));

            IconBox iconBox = new IconBox(icon);
            iconBox.setPreferredSize(new Dimension(38, 39));
            add(iconBox, BorderLayout.WEST);

            JPanel inputWrap = new JPanel(new BorderLayout());
            inputWrap.setOpaque(false);
            inputWrap.setBorder(new EmptyBorder(0, 11, 0, 10));
            inputWrap.add(input, BorderLayout.CENTER);
            if (end != null) {
                inputWrap.add(end, BorderLayout.EAST);
            }
            add(inputWrap, BorderLayout.CENTER);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();
            g2.setPaint(new LinearGradientPaint(0, 0, 0, h,
                    new float[]{0f, 1f},
                    new Color[]{new Color(23, 26, 32), FIELD}));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 7, 7);
            g2.setColor(FIELD_LINE);
            g2.drawRoundRect(0, 0, w - 1, h - 1, 7, 7);
            g2.setColor(new Color(255, 255, 255, 16));
            g2.drawLine(38, 1, 38, h - 2);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class IconBox extends JPanel {
        private final IconKind kind;

        IconBox(IconKind kind) {
            this.kind = kind;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int cx = getWidth() / 2;
            int cy = getHeight() / 2;
            g2.setColor(RED);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            if (kind == IconKind.USER) {
                g2.drawOval(cx - 5, cy - 9, 10, 10);
                g2.drawArc(cx - 11, cy + 2, 22, 14, 25, 130);
            } else if (kind == IconKind.MAIL) {
                g2.drawRect(cx - 9, cy - 7, 18, 14);
                g2.drawLine(cx - 9, cy - 7, cx, cy + 2);
                g2.drawLine(cx + 9, cy - 7, cx, cy + 2);
            } else if (kind == IconKind.PHONE) {
                g2.drawArc(cx - 9, cy - 13, 18, 26, 105, 160);
                g2.drawLine(cx - 6, cy + 8, cx - 1, cy + 12);
            } else if (kind == IconKind.LOCK) {
                g2.drawRoundRect(cx - 9, cy - 3, 18, 15, 3, 3);
                g2.drawArc(cx - 6, cy - 14, 12, 14, 0, 180);
            } else {
                g2.drawRect(cx - 9, cy - 6, 18, 14);
                g2.drawLine(cx - 4, cy - 6, cx - 4, cy - 10);
                g2.drawLine(cx + 4, cy - 6, cx + 4, cy - 10);
                g2.drawLine(cx - 4, cy - 10, cx + 4, cy - 10);
            }

            g2.dispose();
        }
    }

    private enum IconKind {
        USER, MAIL, PHONE, LOCK, BRIEFCASE
    }

    private static class PlaceholderTextField extends JTextField {
        private final String placeholder;

        PlaceholderTextField(String placeholder) {
            this.placeholder = placeholder;
            setOpaque(false);
            setBorder(null);
            setForeground(TEXT);
            setCaretColor(RED_HOT);
            setFont(new Font("Segoe UI", Font.PLAIN, 12));
            setSelectionColor(new Color(238, 35, 45, 95));
            addFocusListener(new RepaintOnFocus());
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty() && !isFocusOwner()) {
                Graphics2D g2 = quality(g);
                g2.setFont(getFont());
                g2.setColor(new Color(130, 136, 148));
                g2.drawString(placeholder, 0, getHeight() / 2 + 5);
                g2.dispose();
            }
        }
    }

    private static class PlaceholderPasswordField extends JPasswordField {
        private final String placeholder;

        PlaceholderPasswordField(String placeholder) {
            this.placeholder = placeholder;
            setOpaque(false);
            setBorder(null);
            setForeground(TEXT);
            setCaretColor(RED_HOT);
            setFont(new Font("Segoe UI", Font.PLAIN, 12));
            setSelectionColor(new Color(238, 35, 45, 95));
            addFocusListener(new RepaintOnFocus());
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getPassword().length == 0 && !isFocusOwner()) {
                Graphics2D g2 = quality(g);
                g2.setFont(getFont());
                g2.setColor(new Color(130, 136, 148));
                g2.drawString(placeholder, 0, getHeight() / 2 + 5);
                g2.dispose();
            }
        }
    }

    private static class RepaintOnFocus extends FocusAdapter {
        @Override
        public void focusGained(FocusEvent e) {
            e.getComponent().repaint();
        }

        @Override
        public void focusLost(FocusEvent e) {
            e.getComponent().repaint();
        }
    }

    private static class EyeButton extends JButton {
        EyeButton() {
            setPreferredSize(new Dimension(24, 24));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int cx = getWidth() / 2;
            int cy = getHeight() / 2;
            g2.setColor(new Color(148, 153, 162));
            g2.setStroke(new BasicStroke(1.6f));
            g2.draw(new Ellipse2D.Double(cx - 8, cy - 5, 16, 10));
            g2.drawOval(cx - 3, cy - 3, 6, 6);
            g2.dispose();
        }
    }

    private static class SportCheckBox extends JCheckBox {
        SportCheckBox() {
            setOpaque(false);
            setPreferredSize(new Dimension(20, 20));
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            g2.setColor(new Color(20, 23, 29));
            g2.fillRoundRect(1, 1, 17, 17, 3, 3);
            g2.setColor(isSelected() ? RED : new Color(82, 89, 102));
            g2.drawRoundRect(1, 1, 17, 17, 3, 3);
            if (isSelected()) {
                g2.setColor(RED);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(5, 10, 8, 13);
                g2.drawLine(8, 13, 14, 6);
            }
            g2.dispose();
        }
    }

    private static class CreateButton extends JButton {
        CreateButton(String text) {
            super(text);
            setPreferredSize(new Dimension(492, 45));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 17));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            boolean hover = getModel().isRollover() || getModel().isArmed();
            Color left = hover ? new Color(255, 54, 68) : new Color(239, 25, 44);
            Color right = hover ? new Color(255, 32, 62) : new Color(219, 8, 35);
            g2.setPaint(new LinearGradientPaint(0, 0, getWidth(), 0,
                    new float[]{0f, 1f},
                    new Color[]{left, right}));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 7, 7);

            FontMetrics fm = g2.getFontMetrics(getFont());
            String text = getText();
            int textWidth = fm.stringWidth(text);
            int textX = (getWidth() - textWidth) / 2 + 16;
            int textY = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();

            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int iconX = textX - 29;
            int iconY = getHeight() / 2;
            g2.drawOval(iconX, iconY - 9, 8, 8);
            g2.drawArc(iconX - 4, iconY + 1, 16, 12, 25, 130);
            g2.drawLine(iconX + 13, iconY - 3, iconX + 24, iconY - 3);
            g2.drawLine(iconX + 18, iconY - 8, iconX + 18, iconY + 2);

            g2.setFont(getFont());
            g2.drawString(text, textX, textY);
            g2.dispose();
        }
    }

    private static class TextButton extends JButton {
        TextButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setForeground(MUTED);
            setFont(new Font("Segoe UI", Font.PLAIN, 12));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
    }

    private static Image loadImage(String name) {
        URL resource = SignUpDialog.class.getResource("/adrenasport/assets/" + name);
        if (resource != null) {
            return new ImageIcon(resource).getImage();
        }

        File file = new File("src/adrenasport/assets/" + name);
        return file.exists() ? new ImageIcon(file.getAbsolutePath()).getImage() : null;
    }

    private static void drawImageFitWidth(Graphics2D g2, Image image, int x, int y, int width) {
        int iw = image.getWidth(null);
        int ih = image.getHeight(null);
        if (iw <= 0 || ih <= 0 || width <= 0) {
            return;
        }

        int height = (int) Math.round((double) ih * width / iw);
        g2.drawImage(image, x, y, width, height, null);
    }

    private static void styleCombo(JComboBox<String> combo) {
        combo.setOpaque(false);
        combo.setBackground(FIELD);
        combo.setForeground(MUTED);
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        combo.setBorder(BorderFactory.createEmptyBorder());
        combo.setFocusable(false);
    }
}
