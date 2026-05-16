package adrenasport.view;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.LinearGradientPaint;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class LogoutConfirmDialog extends JDialog {

    private static final Color RED = new Color(239, 35, 60);
    private static final Color HOT_RED = new Color(255, 72, 48);
    private boolean confirmed;

    private LogoutConfirmDialog(JFrame owner) {
        super(owner, "AdrenaSport - Confirm Logout", true);
        setUndecorated(true);
        setSize(440, 255);
        setResizable(false);
        setLocationRelativeTo(owner);
        setContentPane(buildContent());
    }

    public static boolean confirm(JFrame owner) {
        LogoutConfirmDialog dialog = new LogoutConfirmDialog(owner);
        dialog.setVisible(true);
        return dialog.confirmed;
    }

    private JPanel buildContent() {
        JPanel root = new DialogPanel();
        root.setLayout(new BorderLayout());
        root.setBorder(new EmptyBorder(28, 32, 28, 32));

        JLabel title = new JLabel("ARE YOU SURE?", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial Black", Font.BOLD, 27));

        JLabel message = new JLabel("<html><div style='text-align:center;'>"
                + "Do you want to logout from<br/>your AdrenaSport session?"
                + "</div></html>", SwingConstants.CENTER);
        message.setForeground(new Color(205, 210, 220));
        message.setFont(new Font("Segoe UI", Font.PLAIN, 15));

        JPanel text = new JPanel(new BorderLayout(0, 12));
        text.setOpaque(false);
        text.add(title, BorderLayout.NORTH);
        text.add(message, BorderLayout.CENTER);
        root.add(text, BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridBagLayout());
        actions.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;
        gbc.insets = new Insets(0, 0, 0, 10);
        JButton cancel = new DialogButton("CANCEL", false);
        cancel.addActionListener(e -> dispose());
        actions.add(cancel, gbc);

        gbc.gridx = 1;
        gbc.insets = new Insets(0, 10, 0, 0);
        JButton logout = new DialogButton("LOGOUT", true);
        logout.addActionListener(e -> {
            confirmed = true;
            dispose();
        });
        actions.add(logout, gbc);

        root.add(actions, BorderLayout.SOUTH);
        return root;
    }

    private static class DialogPanel extends JPanel {
        DialogPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(new Color(239, 35, 60, 70));
            g2.fillRoundRect(8, 8, w - 16, h - 16, 30, 30);
            RoundRectangle2D shape = new RoundRectangle2D.Double(0, 0, w - 10, h - 10, 28, 28);
            g2.setPaint(new LinearGradientPaint(0, 0, w, h,
                    new float[]{0f, 0.52f, 1f},
                    new Color[]{new Color(7, 8, 11, 246), new Color(25, 11, 16, 246),
                        new Color(8, 9, 12, 246)}));
            g2.fill(shape);
            g2.setStroke(new BasicStroke(1.5f));
            g2.setColor(new Color(255, 58, 78, 190));
            g2.draw(shape);

            g2.setColor(new Color(255, 50, 72, 150));
            g2.setStroke(new BasicStroke(2f));
            int gap = 16;
            int len = 28;
            g2.drawLine(gap, gap, gap + len, gap);
            g2.drawLine(gap, gap, gap, gap + len);
            g2.drawLine(w - gap - 10, gap, w - gap - len - 10, gap);
            g2.drawLine(w - gap - 10, gap, w - gap - 10, gap + len);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class DialogButton extends JButton {
        private final boolean primary;

        DialogButton(String text, boolean primary) {
            super(text);
            this.primary = primary;
            setPreferredSize(new Dimension(170, 44));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            if (primary) {
                g2.setPaint(new LinearGradientPaint(0, 0, w, 0,
                        new float[]{0f, 1f},
                        new Color[]{RED, HOT_RED}));
            } else {
                g2.setPaint(new LinearGradientPaint(0, 0, w, h,
                        new float[]{0f, 1f},
                        new Color[]{new Color(18, 19, 24, 230), new Color(10, 11, 15, 235)}));
            }
            g2.fillRoundRect(0, 0, w, h, 18, 18);
            g2.setColor(primary ? new Color(255, 160, 170, 160) : new Color(255, 255, 255, 56));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 18, 18);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(getForeground());
            g2.drawString(getText(), (w - fm.stringWidth(getText())) / 2,
                    (h - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}
