package adrenasport.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.RenderingHints;
import java.awt.Window;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JWindow;
import javax.swing.Timer;

public final class NeonToast {

    private NeonToast() {
    }

    public static void show(JFrame owner, String title, String subtitle) {
        if (owner == null || !owner.isShowing()) {
            return;
        }

        JWindow window = new JWindow(owner);
        ToastPanel panel = new ToastPanel(title, subtitle);
        window.setContentPane(panel);
        window.setSize(330, 88);
        position(owner, window);
        window.setAlwaysOnTop(true);
        window.setVisible(true);

        Timer timer = new Timer(35, null);
        timer.addActionListener(e -> {
            panel.tick++;
            if (panel.tick > 62) {
                timer.stop();
                window.dispose();
            } else {
                if (panel.tick > 46) {
                    try {
                        window.setOpacity(Math.max(0f, (62 - panel.tick) / 16f));
                    } catch (UnsupportedOperationException ignored) {
                        // Some desktops do not support per-window opacity.
                    }
                }
                panel.repaint();
            }
        });
        timer.start();
    }

    private static void position(JFrame owner, Window window) {
        int x = owner.getX() + owner.getWidth() - window.getWidth() - 32;
        int y = owner.getY() + 58;
        window.setLocation(x, y);
    }

    private static class ToastPanel extends JComponent {
        private final String title;
        private final String subtitle;
        private int tick;

        ToastPanel(String title, String subtitle) {
            this.title = title == null ? "Welcome" : title;
            this.subtitle = subtitle == null ? "" : subtitle;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            int slide = tick < 12 ? 26 - tick * 2 : 0;

            g2.translate(slide, 0);
            g2.setColor(new Color(239, 35, 60, 70));
            g2.fillRoundRect(5, 8, w - 12, h - 14, 22, 22);
            g2.setPaint(new LinearGradientPaint(0, 0, w, h,
                    new float[]{0f, 0.54f, 1f},
                    new Color[]{new Color(8, 9, 12, 238), new Color(24, 12, 17, 244),
                        new Color(10, 11, 14, 238)}));
            g2.fillRoundRect(0, 0, w - 10, h - 12, 20, 20);
            g2.setStroke(new BasicStroke(1.4f));
            g2.setColor(new Color(255, 50, 72, 190));
            g2.drawRoundRect(0, 0, w - 11, h - 13, 20, 20);

            int pulse = 54 + (int) (Math.sin(tick / 4.0) * 26);
            g2.setColor(new Color(239, 35, 60, 70 + pulse));
            g2.fillOval(18, 22, 38, 38);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
            FontMetrics fm = g2.getFontMetrics();
            String mark = "AS";
            g2.drawString(mark, 37 - fm.stringWidth(mark) / 2, 48);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
            g2.setColor(Color.WHITE);
            g2.drawString(title, 72, 32);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.setColor(new Color(185, 190, 202));
            g2.drawString(subtitle, 72, 55);

            g2.setColor(new Color(255, 50, 72, 190));
            g2.fillRoundRect(72, 65, Math.min(w - 104, tick * 5), 3, 4, 4);
            g2.dispose();
        }
    }
}
