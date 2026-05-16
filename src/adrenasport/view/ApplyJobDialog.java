package adrenasport.view;

import adrenasport.dao.JobApplicationDAO;
import adrenasport.database.DBConnection;
import adrenasport.model.JobApplication;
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
import java.awt.Insets;
import java.awt.LinearGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class ApplyJobDialog extends JDialog {

    private static final Color RED = new Color(239, 35, 60);
    private static final Color RED_HOT = new Color(255, 57, 72);
    private static final Color DARK = new Color(7, 8, 11);
    private static final Color CARD = new Color(15, 17, 22);
    private static final Color FIELD = new Color(18, 21, 27);
    private static final Color LINE = new Color(61, 67, 78);
    private static final Color TEXT = new Color(235, 238, 244);
    private static final Color MUTED = new Color(150, 156, 168);

    private final PlaceholderTextField nameField = new PlaceholderTextField("Enter your full name");
    private final PlaceholderTextField emailField = new PlaceholderTextField("Enter your email address");
    private final PlaceholderTextField phoneField = new PlaceholderTextField("Enter your phone number");
    private final JComboBox<String> positionBox = new JComboBox<>();
    private final PlaceholderTextField experienceField = new PlaceholderTextField("Enter your experience (e.g. 2 years)");
    private final JobApplicationDAO jobApplicationDAO = new JobApplicationDAO();

    public ApplyJobDialog(JFrame parent) {
        super(parent, "Apply for a Job", true);
        setSize(760, 760);
        setMinimumSize(new Dimension(720, 700));
        setLocationRelativeTo(parent);
        setResizable(true);
        setContentPane(buildRoot());
    }

    private JPanel buildRoot() {
        BackgroundPanel root = new BackgroundPanel();
        root.setLayout(new GridBagLayout());
        root.setBorder(new EmptyBorder(28, 48, 38, 48));

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setOpaque(false);
        content.add(createHeader(), BorderLayout.NORTH);
        content.add(createFormCard(), BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        root.add(content, gbc);
        return root;
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new GridBagLayout());
        header.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel badge = new JLabel("AS CAREERS", SwingConstants.CENTER);
        badge.setForeground(RED);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 13));
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 8, 0);
        header.add(badge, gbc);

        JLabel title = new JLabel("JOIN THE ADRENASPORT TEAM", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Impact", Font.PLAIN, 38));
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 10, 0);
        header.add(title, gbc);

        JLabel subtitle = new JLabel("Tell us about yourself. Admin will review your application.", SwingConstants.CENTER);
        subtitle.setForeground(MUTED);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 8, 0);
        header.add(subtitle, gbc);

        DividerLine line = new DividerLine();
        line.setPreferredSize(new Dimension(120, 10));
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 0, 0);
        header.add(line, gbc);

        return header;
    }

    private JPanel createFormCard() {
        GlassCard card = new GlassCard();
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(34, 31, 32, 31));

        positionBox.setModel(new DefaultComboBoxModel<>(new String[]{
            "Employee",
            "Sales Assistant",
            "Inventory Assistant",
            "Cashier",
            "Customer Service"
        }));
        styleCombo(positionBox);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addField(card, gbc, "FULL NAME", new FieldShell(nameField, IconKind.USER));
        addField(card, gbc, "EMAIL", new FieldShell(emailField, IconKind.MAIL));
        addField(card, gbc, "PHONE", new FieldShell(phoneField, IconKind.PHONE));
        addField(card, gbc, "POSITION", new FieldShell(positionBox, IconKind.BRIEFCASE));
        addField(card, gbc, "EXPERIENCE", new FieldShell(experienceField, IconKind.BARS));

        JButton submitButton = new SubmitButton("SUBMIT APPLICATION");
        submitButton.addActionListener(e -> submitApplication());
        gbc.insets = new Insets(20, 0, 0, 0);
        gbc.gridy++;
        card.add(submitButton, gbc);

        return card;
    }

    private void addField(JPanel panel, GridBagConstraints gbc, String labelText, Component field) {
        JLabel label = new JLabel(labelText);
        label.setForeground(new Color(220, 224, 231));
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.insets = new Insets(gbc.gridy == 0 ? 0 : 17, 0, 7, 0);
        panel.add(label, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(0, 0, 0, 0);
        panel.add(field, gbc);
        gbc.gridy++;
    }

    private void submitApplication() {
        String fullName = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String position = String.valueOf(positionBox.getSelectedItem());
        String experience = experienceField.getText().trim();

        if (fullName.isEmpty() || email.isEmpty() || phone.isEmpty() || experience.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields before submitting.");
            return;
        }

        JobApplication application = new JobApplication();
        application.setFullName(fullName);
        application.setEmail(email);
        application.setPhone(phone);
        application.setPosition(position);
        application.setExperience(experience);

        if (jobApplicationDAO.submitApplication(application)) {
            JOptionPane.showMessageDialog(this, "Application submitted successfully. Admin will review it.");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, databaseFailureMessage());
        }
    }

    private String databaseFailureMessage() {
        String details = DBConnection.getLastErrorMessage();
        if (details == null || details.isBlank()) {
            return "Could not submit application. Check database connection.";
        }
        return "Could not submit application.\nDatabase error: " + details;
    }

    private static Graphics2D quality(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g2;
    }

    private static class BackgroundPanel extends JPanel {

        BackgroundPanel() {
            setBackground(DARK);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();

            g2.setPaint(new LinearGradientPaint(0, 0, w, h,
                    new float[]{0f, 0.48f, 1f},
                    new Color[]{new Color(3, 4, 7), new Color(20, 10, 14), new Color(6, 7, 10)}));
            g2.fillRect(0, 0, w, h);

            g2.setPaint(new GradientPaint(w, 0, new Color(239, 35, 60, 55),
                    w / 2, h / 2, new Color(239, 35, 60, 0)));
            g2.fillRect(0, 0, w, h);

            g2.setColor(new Color(239, 35, 60, 34));
            g2.setStroke(new BasicStroke(1f));
            for (int x = -140; x < w + 160; x += 54) {
                g2.drawLine(x, 170, x + 160, h + 40);
            }

            g2.setColor(new Color(239, 35, 60, 18));
            for (int y = 0; y < h; y += 5) {
                for (int x = 0; x < w; x += 22) {
                    g2.fillRect(x, y, 1, 1);
                }
            }

            g2.dispose();
        }
    }

    private static class DividerLine extends JPanel {

        DividerLine() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int y = getHeight() / 2;
            g2.setPaint(new LinearGradientPaint(0, y, getWidth(), y,
                    new float[]{0f, 0.5f, 1f},
                    new Color[]{new Color(239, 35, 60, 0), RED, new Color(239, 35, 60, 0)}));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawLine(0, y, getWidth(), y);
            g2.dispose();
        }
    }

    private static class GlassCard extends JPanel {

        GlassCard() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();

            g2.setColor(new Color(0, 0, 0, 75));
            g2.fillRoundRect(12, 16, w - 24, h - 20, 18, 18);

            Shape card = new RoundRectangle2D.Double(0, 0, w - 1, h - 1, 18, 18);
            g2.setPaint(new LinearGradientPaint(0, 0, w, h,
                    new float[]{0f, 1f},
                    new Color[]{new Color(19, 21, 27, 242), new Color(9, 11, 15, 246)}));
            g2.fill(card);

            g2.setColor(new Color(239, 35, 60, 145));
            g2.draw(card);

            g2.setPaint(new LinearGradientPaint(0, 0, w, 0,
                    new float[]{0f, 0.5f, 1f},
                    new Color[]{new Color(239, 35, 60, 0), RED_HOT, new Color(239, 35, 60, 0)}));
            g2.fillRoundRect(24, 0, w - 48, 3, 4, 4);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class FieldShell extends JPanel {
        private final IconKind iconKind;

        FieldShell(Component input, IconKind iconKind) {
            this.iconKind = iconKind;
            setLayout(new BorderLayout());
            setOpaque(false);
            setPreferredSize(new Dimension(492, 42));
            setMinimumSize(new Dimension(492, 42));

            IconBox icon = new IconBox(iconKind);
            icon.setPreferredSize(new Dimension(42, 42));
            add(icon, BorderLayout.WEST);

            JPanel inputWrap = new JPanel(new BorderLayout());
            inputWrap.setOpaque(false);
            inputWrap.setBorder(new EmptyBorder(0, 14, 0, 12));
            inputWrap.add(input, BorderLayout.CENTER);
            add(inputWrap, BorderLayout.CENTER);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth();
            int h = getHeight();
            g2.setPaint(new LinearGradientPaint(0, 0, 0, h,
                    new float[]{0f, 1f},
                    new Color[]{new Color(24, 27, 34), FIELD}));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 7, 7);
            g2.setColor(LINE);
            g2.drawRoundRect(0, 0, w - 1, h - 1, 7, 7);
            g2.setColor(new Color(255, 255, 255, 18));
            g2.drawLine(43, 1, 43, h - 2);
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
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            if (kind == IconKind.USER) {
                g2.drawOval(cx - 6, cy - 10, 12, 12);
                g2.drawArc(cx - 12, cy + 2, 24, 16, 25, 130);
            } else if (kind == IconKind.MAIL) {
                g2.drawRect(cx - 9, cy - 7, 18, 14);
                g2.drawLine(cx - 9, cy - 7, cx, cy + 2);
                g2.drawLine(cx + 9, cy - 7, cx, cy + 2);
            } else if (kind == IconKind.PHONE) {
                g2.drawArc(cx - 9, cy - 13, 18, 26, 105, 160);
                g2.drawLine(cx - 6, cy + 8, cx - 1, cy + 12);
                g2.drawLine(cx - 10, cy - 10, cx - 6, cy - 6);
            } else if (kind == IconKind.BRIEFCASE) {
                g2.drawRect(cx - 9, cy - 6, 18, 14);
                g2.drawLine(cx - 4, cy - 6, cx - 4, cy - 10);
                g2.drawLine(cx + 4, cy - 6, cx + 4, cy - 10);
                g2.drawLine(cx - 4, cy - 10, cx + 4, cy - 10);
            } else {
                g2.drawLine(cx - 8, cy + 8, cx - 8, cy + 3);
                g2.drawLine(cx - 2, cy + 8, cx - 2, cy - 2);
                g2.drawLine(cx + 4, cy + 8, cx + 4, cy - 8);
                g2.drawLine(cx + 10, cy + 8, cx + 10, cy - 14);
            }

            g2.dispose();
        }
    }

    private enum IconKind {
        USER, MAIL, PHONE, BRIEFCASE, BARS
    }

    private static class PlaceholderTextField extends JTextField {
        private final String placeholder;

        PlaceholderTextField(String placeholder) {
            this.placeholder = placeholder;
            setOpaque(false);
            setBorder(null);
            setForeground(TEXT);
            setCaretColor(RED_HOT);
            setFont(new Font("Segoe UI", Font.PLAIN, 13));
            setSelectionColor(new Color(239, 35, 60, 95));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty() && !isFocusOwner()) {
                Graphics2D g2 = quality(g);
                g2.setFont(getFont());
                g2.setColor(new Color(135, 140, 150));
                g2.drawString(placeholder, 0, getHeight() / 2 + 5);
                g2.dispose();
            }
        }
    }

    private static class SubmitButton extends JButton {

        SubmitButton(String text) {
            super(text);
            setPreferredSize(new Dimension(492, 45));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 15));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            boolean hover = getModel().isRollover() || getModel().isArmed();
            Color left = hover ? new Color(255, 56, 70) : new Color(239, 25, 44);
            Color right = hover ? new Color(255, 32, 62) : new Color(222, 8, 35);
            g2.setPaint(new LinearGradientPaint(0, 0, getWidth(), 0,
                    new float[]{0f, 1f}, new Color[]{left, right}));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

            FontMetrics fm = g2.getFontMetrics(getFont());
            int x = (getWidth() - fm.stringWidth(getText())) / 2;
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.setFont(getFont());
            g2.setColor(Color.WHITE);
            g2.drawString(getText(), x, y);
            g2.dispose();
        }
    }

    private static void styleCombo(JComboBox<String> combo) {
        combo.setOpaque(false);
        combo.setBackground(FIELD);
        combo.setForeground(TEXT);
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        combo.setBorder(BorderFactory.createEmptyBorder());
        combo.setFocusable(false);
    }
}
