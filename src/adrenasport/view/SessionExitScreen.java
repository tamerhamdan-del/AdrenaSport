package adrenasport.view;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.LinearGradientPaint;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.Timer;

public class SessionExitScreen extends JPanel {

    private static final Color RED = new Color(239, 35, 60);
    private static final Color HOT_RED = new Color(255, 72, 48);
    private static final Color TEXT = new Color(242, 244, 248);
    private static final Color MUTED = new Color(195, 200, 210);

    private final JFrame source;
    private final boolean returnToLogin;
    private final Image background;
    private int tick;
    private boolean finished;

    private SessionExitScreen(JFrame source, boolean returnToLogin) {
        this.source = source;
        this.returnToLogin = returnToLogin;
        this.background = loadImage("background_login_full.png", "dashboard_bg.png");
        setLayout(new BorderLayout());
        setBackground(new Color(5, 6, 9));
        startAnimation();
    }

    public static void showLogout(JFrame source) {
        show(source, true);
    }

    public static void showExit(JFrame source) {
        show(source, false);
    }

    private static void show(JFrame source, boolean returnToLogin) {
        if (source.getContentPane() instanceof SessionExitScreen) {
            return;
        }

        source.setTitle(returnToLogin ? "AdrenaSport - Logged Out" : "AdrenaSport - Exit");
        source.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        source.setContentPane(new SessionExitScreen(source, returnToLogin));
        source.revalidate();
        source.repaint();
    }

    private void startAnimation() {
        Timer paintTimer = new Timer(35, e -> {
            tick++;
            repaint();
        });
        paintTimer.start();

        Timer finishTimer = new Timer(returnToLogin ? 2300 : 2100, e -> {
            if (finished) {
                return;
            }
            finished = true;
            paintTimer.stop();

            if (returnToLogin) {
                LoginFrame login = new LoginFrame();
                login.setLocationRelativeTo(source);
                login.setVisible(true);
                source.dispose();
            } else {
                source.dispose();
                System.exit(0);
            }
        });
        finishTimer.setRepeats(false);
        finishTimer.start();
    }

    private static Image loadImage(String primary, String fallback) {
        Image image = loadOne(primary);
        return image == null ? loadOne(fallback) : image;
    }

    private static Image loadOne(String name) {
        java.net.URL resource = SessionExitScreen.class.getResource("/adrenasport/assets/" + name);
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
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        int w = getWidth();
        int h = getHeight();
        paintBackground(g2, w, h);
        paintHudFrame(g2, w, h);
        paintContent(g2, w, h);
        paintParticles(g2, w, h);

        g2.dispose();
    }

    private void paintBackground(Graphics2D g2, int w, int h) {
        if (background != null) {
            int iw = background.getWidth(this);
            int ih = background.getHeight(this);
            if (iw > 0 && ih > 0) {
                double scale = Math.max(w / (double) iw, h / (double) ih);
                int drawW = (int) Math.ceil(iw * scale);
                int drawH = (int) Math.ceil(ih * scale);
                int x = (w - drawW) / 2;
                int y = (h - drawH) / 2;
                g2.drawImage(background, x, y, drawW, drawH, this);
            }
        } else {
            g2.setPaint(new LinearGradientPaint(0, 0, w, h,
                    new float[]{0f, 0.55f, 1f},
                    new Color[]{new Color(4, 5, 8), new Color(22, 5, 8), new Color(5, 6, 9)}));
            g2.fillRect(0, 0, w, h);
        }

        g2.setPaint(new LinearGradientPaint(0, 0, 0, h,
                new float[]{0f, 0.45f, 1f},
                new Color[]{new Color(0, 0, 0, 130), new Color(0, 0, 0, 76), new Color(0, 0, 0, 202)}));
        g2.fillRect(0, 0, w, h);

        int sweep = Math.floorMod(tick * 7, Math.max(w + 360, 1)) - 180;
        g2.setPaint(new LinearGradientPaint(sweep, 0, sweep + 360, h,
                new float[]{0f, 0.5f, 1f},
                new Color[]{new Color(255, 0, 0, 0), new Color(255, 44, 66, 44),
                        new Color(255, 0, 0, 0)}));
        g2.fillRect(0, 0, w, h);
    }

    private void paintHudFrame(Graphics2D g2, int w, int h) {
        int pad = Math.max(22, Math.min(w, h) / 28);
        int len = Math.max(85, Math.min(w, h) / 7);

        g2.setStroke(new BasicStroke(2f));
        g2.setColor(new Color(239, 35, 60, 175));
        g2.drawLine(pad, pad, pad + len, pad);
        g2.drawLine(pad, pad, pad, pad + 72);
        g2.drawLine(w - pad, pad, w - pad - len, pad);
        g2.drawLine(w - pad, pad, w - pad, pad + 72);
        g2.drawLine(pad, h - pad, pad + len, h - pad);
        g2.drawLine(pad, h - pad, pad, h - pad - 72);
        g2.drawLine(w - pad, h - pad, w - pad - len, h - pad);
        g2.drawLine(w - pad, h - pad, w - pad, h - pad - 72);

        g2.setStroke(new BasicStroke(1f));
        g2.setColor(new Color(239, 35, 60, 44));
        for (int x = 0; x < w; x += 58) {
            g2.drawLine(x, h - 118, x + 28, h - 118);
        }
    }

    private void paintContent(Graphics2D g2, int w, int h) {
        int cx = w / 2;
        int top = Math.max(56, h / 11);
        int fade = Math.min(255, tick * 18);

        drawAS(g2, cx, top + 54, fade);
        drawBrand(g2, cx, top + 132, fade);

        g2.setFont(new Font("Segoe UI", Font.ITALIC, 18));
        drawCentered(g2, "FUEL YOUR PERFORMANCE", cx, top + 168, new Color(224, 228, 236, fade));

        int pulse = 36 + (int) (Math.sin(tick / 5.0) * 20);
        g2.setColor(new Color(239, 35, 60, 90 + pulse));
        g2.fillOval(cx - 7, top + 216, 14, 14);
        g2.setColor(new Color(239, 35, 60, 160));
        g2.drawLine(cx - 132, top + 223, cx - 26, top + 223);
        g2.drawLine(cx + 26, top + 223, cx + 132, top + 223);

        g2.setFont(new Font("Arial Black", Font.BOLD, Math.max(42, Math.min(70, w / 19))));
        drawCentered(g2, "THANK YOU!", cx, top + 306, new Color(246, 248, 252, fade));

        g2.setFont(new Font("Segoe UI", Font.BOLD, Math.max(20, Math.min(30, w / 48))));
        drawCentered(g2, "FOR BEING PART OF ADRENASPORT", cx, top + 354, new Color(RED.getRed(), RED.getGreen(), RED.getBlue(), fade));

        g2.setFont(new Font("Segoe UI", Font.PLAIN, Math.max(17, Math.min(24, w / 62))));
        drawCentered(g2, "You pushed your limits today.", cx, top + 430, new Color(234, 237, 244, fade));
        drawCentered(g2, "We'll be here when you're ready to do it again.", cx, top + 462, new Color(234, 237, 244, fade));

        paintStatusButton(g2, cx, top + 548, w, fade);

        g2.setFont(new Font("Segoe UI", Font.PLAIN, Math.max(16, Math.min(24, w / 68))));
        String footerA = "STAY STRONG.  STAY FOCUSED.  ";
        String footerB = "SEE YOU SOON!";
        FontMetrics fm = g2.getFontMetrics();
        int totalW = fm.stringWidth(footerA + footerB);
        int x = cx - totalW / 2;
        int y = Math.min(h - 72, top + 658);
        g2.setColor(new Color(230, 234, 242, fade));
        g2.drawString(footerA, x, y);
        g2.setColor(new Color(RED.getRed(), RED.getGreen(), RED.getBlue(), fade));
        g2.drawString(footerB, x + fm.stringWidth(footerA), y);
    }

    private void drawAS(Graphics2D g2, int cx, int y, int alpha) {
        g2.setFont(new Font("Arial Black", Font.BOLD, 86));
        FontMetrics fm = g2.getFontMetrics();
        String a = "A";
        String s = "S";
        int total = fm.stringWidth(a + s);
        int x = cx - total / 2;

        g2.setColor(new Color(239, 35, 60, Math.min(150, alpha)));
        g2.fillOval(cx - 96, y - 86, 192, 122);
        g2.setColor(new Color(255, 255, 255, alpha));
        g2.drawString(a, x, y);
        g2.setColor(new Color(RED.getRed(), RED.getGreen(), RED.getBlue(), alpha));
        g2.drawString(s, x + fm.stringWidth(a), y);
    }

    private void drawBrand(Graphics2D g2, int cx, int y, int alpha) {
        g2.setFont(new Font("Segoe UI", Font.BOLD | Font.ITALIC, 38));
        FontMetrics fm = g2.getFontMetrics();
        String first = "ADRENA ";
        String second = "SPORT";
        int total = fm.stringWidth(first + second);
        int x = cx - total / 2;
        g2.setColor(new Color(236, 239, 246, alpha));
        g2.drawString(first, x, y);
        g2.setColor(new Color(RED.getRed(), RED.getGreen(), RED.getBlue(), alpha));
        g2.drawString(second, x + fm.stringWidth(first), y);
    }

    private void paintStatusButton(Graphics2D g2, int cx, int y, int w, int alpha) {
        int bw = Math.min(520, Math.max(360, w / 3));
        int bh = 64;
        int x = cx - bw / 2;
        RoundRectangle2D rect = new RoundRectangle2D.Float(x, y, bw, bh, 18, 18);

        g2.setColor(new Color(239, 35, 60, Math.min(70, alpha)));
        g2.fillRoundRect(x - 8, y - 8, bw + 16, bh + 16, 24, 24);
        g2.setPaint(new LinearGradientPaint(x, y, x + bw, y,
                new float[]{0f, 0.5f, 1f},
                new Color[]{new Color(12, 13, 17, 220), new Color(31, 13, 18, 235),
                        new Color(12, 13, 17, 220)}));
        g2.fill(rect);
        g2.setStroke(new BasicStroke(1.8f));
        g2.setColor(new Color(255, 62, 82, alpha));
        g2.draw(rect);

        int iconX = x + 48;
        int iconY = y + 21;
        g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(255, 62, 82, alpha));
        g2.drawRoundRect(iconX - 12, iconY - 7, 22, 28, 4, 4);
        g2.drawLine(iconX + 4, iconY + 7, iconX + 32, iconY + 7);
        g2.drawLine(iconX + 22, iconY - 3, iconX + 32, iconY + 7);
        g2.drawLine(iconX + 22, iconY + 17, iconX + 32, iconY + 7);

        String text = returnToLogin ? "LOGGED OUT SUCCESSFULLY" : "SESSION CLOSED SUCCESSFULLY";
        g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
        drawCentered(g2, text, cx + 26, y + 40, new Color(246, 248, 252, alpha));

        int shine = Math.floorMod(tick * 8, bw + 160) - 80;
        g2.setPaint(new LinearGradientPaint(x + shine, y, x + shine + 100, y,
                new float[]{0f, 0.5f, 1f},
                new Color[]{new Color(255, 255, 255, 0), new Color(255, 255, 255, 70),
                        new Color(255, 255, 255, 0)}));
        g2.fill(rect);
    }

    private void paintParticles(Graphics2D g2, int w, int h) {
        for (int i = 0; i < 34; i++) {
            int x = Math.floorMod(i * 131 + tick * (2 + i % 4), Math.max(w, 1));
            int y = Math.floorMod(i * 73 + tick * (1 + i % 3), Math.max(h, 1));
            int size = 2 + (i % 8 == 0 ? 3 : 0);
            g2.setColor(new Color(255, 42, 58, 65 + (i * 11) % 95));
            g2.fillOval(x, y, size, size);
        }

        g2.setStroke(new BasicStroke(1.3f));
        g2.setColor(new Color(255, 42, 58, 92));
        for (int i = 0; i < 5; i++) {
            int x = Math.floorMod(tick * 5 + i * 260, Math.max(w, 1));
            int y = 80 + i * 120;
            Polygon p = new Polygon();
            p.addPoint(x, y);
            p.addPoint(x + 18, y + 9);
            p.addPoint(x, y + 18);
            g2.drawPolygon(p);
        }
    }

    private void drawCentered(Graphics2D g2, String text, int cx, int y, Color color) {
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(new Color(0, 0, 0, Math.min(160, color.getAlpha())));
        g2.drawString(text, cx - fm.stringWidth(text) / 2 + 2, y + 2);
        g2.setColor(color);
        g2.drawString(text, cx - fm.stringWidth(text) / 2, y);
    }
}
