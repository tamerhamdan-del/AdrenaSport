package adrenasport.view;

import adrenasport.dao.AnalyticsDAO;
import adrenasport.dao.AnalyticsDAO.Activity;
import adrenasport.dao.AnalyticsDAO.BestPerson;
import adrenasport.dao.AnalyticsDAO.DashboardStats;
import adrenasport.dao.AnalyticsDAO.NameValue;
import adrenasport.dao.AnalyticsDAO.TrendPoint;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.LinearGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

public class AnalyticsDashboardPanel extends JPanel {

    private static final Color RED = new Color(232, 32, 32);
    private static final Color RED_HOT = new Color(255, 54, 72);
    private static final Color DARK = new Color(8, 9, 12);
    private static final Color CARD = new Color(16, 17, 20, 232);
    private static final Color TEXT = new Color(242, 244, 248);
    private static final Color MUTED = new Color(170, 174, 184);
    private static final Color LINE = new Color(232, 32, 32, 100);
    private static final Color GREEN = new Color(31, 211, 94);
    private static final Color ORANGE = new Color(247, 153, 23);
    private static final Color BLUE = new Color(37, 149, 255);
    private static final DecimalFormat MONEY = new DecimalFormat("$#,##0.00");
    private static final DecimalFormat NUMBER = new DecimalFormat("#,##0");
    private static final DecimalFormat CHANGE = new DecimalFormat("0.0");
    private static final int ANIMATION_MS = 950;

    private final AnalyticsDAO analyticsDAO = new AnalyticsDAO();
    private final Runnable backAction;
    private final Timer autoRefreshTimer;
    private final Timer animationTimer;
    private DashboardStats stats;
    private long animationStartedAt;
    private double animationProgress = 1.0;

    public AnalyticsDashboardPanel(Runnable backAction) {
        this.backAction = backAction;
        setOpaque(false);
        setLayout(new BorderLayout(0, 12));
        setBorder(new EmptyBorder(18, 22, 18, 26));
        animationTimer = new Timer(16, e -> advanceAnimation());
        autoRefreshTimer = new Timer(8000, e -> {
            if (isShowing()) {
                loadData(false);
            }
        });
        autoRefreshTimer.setInitialDelay(8000);
        autoRefreshTimer.start();
        refreshData();
    }

    public final void refreshData() {
        loadData(true);
    }

    private void loadData(boolean animate) {
        stats = analyticsDAO.loadStats();
        animationProgress = animate ? 0 : 1;
        rebuild();
        if (animate) {
            startAnimation();
        }
    }

    @Override
    public void addNotify() {
        super.addNotify();
        if (!autoRefreshTimer.isRunning()) {
            autoRefreshTimer.start();
        }
    }

    @Override
    public void removeNotify() {
        autoRefreshTimer.stop();
        animationTimer.stop();
        super.removeNotify();
    }

    private void startAnimation() {
        animationStartedAt = System.currentTimeMillis();
        animationTimer.restart();
    }

    private void advanceAnimation() {
        double raw = (System.currentTimeMillis() - animationStartedAt) / (double) ANIMATION_MS;
        if (raw >= 1.0) {
            animationProgress = 1.0;
            animationTimer.stop();
        } else {
            animationProgress = 1.0 - Math.pow(1.0 - raw, 3);
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = quality(g);
        int w = getWidth();
        int h = getHeight();

        g2.setPaint(new LinearGradientPaint(0, 0, w, h,
                new float[]{0f, 0.45f, 1f},
                new Color[]{new Color(4, 6, 10), new Color(8, 10, 15), new Color(15, 5, 8)}));
        g2.fillRect(0, 0, w, h);

        g2.setPaint(new LinearGradientPaint(0, 0, w, 0,
                new float[]{0f, 0.55f, 1f},
                new Color[]{new Color(255, 255, 255, 8), new Color(255, 255, 255, 0), new Color(232, 32, 32, 30)}));
        g2.fillRect(0, 0, w, h);

        g2.setColor(new Color(255, 255, 255, 8));
        for (int x = 0; x < w; x += 56) {
            g2.drawLine(x, 0, x + 80, h);
        }
        g2.setColor(new Color(232, 32, 32, 16));
        for (int y = 18; y < h; y += 28) {
            g2.drawLine(0, y, w, y);
        }
        g2.dispose();
    }

    private void rebuild() {
        removeAll();
        add(new TopHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1;
        gbc.weighty = 0;
        gbc.insets = new Insets(0, 0, 12, 0);
        body.add(createStatsRow(), gbc);

        gbc.gridy++;
        gbc.gridwidth = 1;
        gbc.weighty = 0.36;
        gbc.insets = new Insets(0, 0, 12, 12);
        gbc.weightx = 0.48;
        body.add(new ProfitOverviewCard(stats.trend), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.26;
        body.add(new DonutCard("PROFIT VS LOSS", createProfitSlices(), true, money(stats.revenue)), gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.26;
        gbc.insets = new Insets(0, 0, 12, 0);
        body.add(new DonutCard("ORDERS BY STATUS", orderStatusSlices(), false, NUMBER.format(stats.totalOrders)), gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 3;
        gbc.weightx = 1;
        gbc.weighty = 0.34;
        gbc.insets = new Insets(0, 0, 12, 0);
        body.add(createMiddleRow(), gbc);

        gbc.gridy++;
        gbc.weighty = 0.30;
        gbc.insets = new Insets(0, 0, 0, 0);
        body.add(createBottomRow(), gbc);

        add(body, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    private JPanel createStatsRow() {
        JPanel row = new JPanel(new GridLayout(1, 5, 12, 0));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(900, 106));
        row.add(new MetricCard("TOTAL REVENUE", stats.revenue, ValueStyle.MONEY, stats.revenueChange, Icon.REVENUE));
        row.add(new MetricCard("TOTAL ORDERS", stats.totalOrders, ValueStyle.NUMBER, stats.ordersChange, Icon.CART));
        row.add(new MetricCard("TOTAL CUSTOMERS", stats.totalCustomers, ValueStyle.NUMBER, stats.customersChange, Icon.USERS));
        row.add(new MetricCard("TOTAL EMPLOYEES", stats.totalEmployees, ValueStyle.NUMBER, stats.employeesChange, Icon.USER));
        row.add(new MetricCard("TOTAL PRODUCTS", stats.totalProducts, ValueStyle.NUMBER, stats.productsChange, Icon.BOX));
        return row;
    }

    private JPanel createMiddleRow() {
        JPanel row = new JPanel(new GridLayout(1, 4, 12, 0));
        row.setOpaque(false);
        row.add(new ProductsCard());
        row.add(new LowStockCard());
        row.add(new DonutCard("PAYMENT STATISTICS", paymentStatusSlices(), true, money(sumPaymentValues())));
        row.add(new ActivityCard());
        return row;
    }

    private JPanel createBottomRow() {
        JPanel row = new JPanel(new GridLayout(1, 4, 12, 0));
        row.setOpaque(false);
        row.add(new DiscountCard());
        row.add(new PersonCard("BEST CUSTOMER", stats.bestCustomer, Icon.USERS, GREEN));
        row.add(new PersonCard("LATEST EMPLOYEE", stats.bestEmployee, Icon.USER, ORANGE));
        row.add(new PerformanceCard());
        return row;
    }

    private List<Slice> createProfitSlices() {
        List<Slice> slices = new ArrayList<>();
        slices.add(new Slice("Profit", Math.max(0, stats.profit), GREEN));
        slices.add(new Slice("Loss", Math.max(0, stats.loss), RED));
        return slices;
    }

    private List<Slice> orderStatusSlices() {
        List<Slice> slices = new ArrayList<>();
        for (NameValue status : stats.orderStatuses) {
            slices.add(new Slice(status.name, status.value, colorForStatus(status.name)));
        }
        return slices;
    }

    private List<Slice> paymentStatusSlices() {
        List<Slice> slices = new ArrayList<>();
        for (NameValue status : stats.paymentStatuses) {
            slices.add(new Slice(status.name, status.value, colorForStatus(status.name)));
        }
        return slices;
    }

    private double sumPaymentValues() {
        double total = 0;
        for (NameValue status : stats.paymentStatuses) {
            total += status.value;
        }
        return total;
    }

    private double completionRate() {
        double completed = 0;
        double total = 0;
        for (NameValue status : stats.orderStatuses) {
            total += status.value;
            String lower = status.name.toLowerCase();
            if (lower.contains("complete") || lower.contains("paid") || lower.contains("approved")) {
                completed += status.value;
            }
        }
        return total <= 0 ? 0 : completed / total;
    }

    private int performanceScore() {
        if (stats.revenue <= 0) {
            return 0;
        }
        double margin = Math.max(0, stats.profit / stats.revenue);
        double stockHealth = stats.totalProducts <= 0 ? 0 : Math.max(0, 1.0 - (double) stats.lowStockCount / Math.max(1, stats.totalProducts));
        double orders = completionRate();
        return (int) Math.round(Math.min(100, (margin * 0.45 + stockHealth * 0.25 + orders * 0.30) * 100));
    }

    private String percentChange(double part, double total) {
        if (total <= 0) {
            return "0.0% margin";
        }
        return new DecimalFormat("0.0").format((part / total) * 100.0) + "% margin";
    }

    private String animatedMoney(double value) {
        return MONEY.format(value * animationProgress);
    }

    private String animatedNumber(double value) {
        return NUMBER.format(Math.round(value * animationProgress));
    }

    private Color trendColor(double change) {
        if (Double.isNaN(change)) {
            return MUTED;
        }
        if (change > 0.05) {
            return GREEN;
        }
        if (change < -0.05) {
            return RED_HOT;
        }
        return MUTED;
    }

    private String trendCaption(double change) {
        if (Double.isNaN(change)) {
            return "No previous data";
        }
        if (Math.abs(change) <= 0.05) {
            return "— No change";
        }
        String arrow = change > 0 ? "↑ " : "↓ ";
        return arrow + CHANGE.format(Math.abs(change) * animationProgress) + "% vs last 7 days";
    }

    private static Color colorForStatus(String status) {
        String lower = status == null ? "" : status.toLowerCase();
        if (lower.contains("complete") || lower.contains("approved") || lower.contains("paid") || lower.contains("active")) {
            return GREEN;
        }
        if (lower.contains("pending") || lower.contains("preparation")) {
            return ORANGE;
        }
        if (lower.contains("cancel") || lower.contains("fail") || lower.contains("reject")) {
            return RED;
        }
        return BLUE;
    }

    private static String money(double value) {
        return MONEY.format(value);
    }

    private static Graphics2D quality(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g2;
    }

    private static void drawTitle(Graphics2D g2, String title, int x, int y) {
        g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
        g2.setColor(TEXT);
        g2.drawString(title, x, y);
    }

    private static String clipped(Graphics2D g2, String text, int maxWidth) {
        if (text == null) {
            return "";
        }
        FontMetrics fm = g2.getFontMetrics();
        if (fm.stringWidth(text) <= maxWidth) {
            return text;
        }
        String dots = "...";
        int dotsWidth = fm.stringWidth(dots);
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            if (fm.stringWidth(result + text.substring(i, i + 1)) + dotsWidth > maxWidth) {
                break;
            }
            result.append(text.charAt(i));
        }
        return result + dots;
    }

    private class TopHeader extends JPanel {
        TopHeader() {
            setOpaque(false);
            setPreferredSize(new Dimension(900, 82));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            int w = getWidth();

            g2.setFont(new Font("Segoe UI", Font.BOLD, 28));
            FontMetrics fm = g2.getFontMetrics();
            String first = "ANALYTICS ";
            g2.setColor(TEXT);
            g2.drawString(first, 18, 34);
            g2.setColor(RED_HOT);
            g2.drawString("DASHBOARD", 18 + fm.stringWidth(first), 34);

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            g2.setColor(new Color(178, 182, 194));
            g2.drawString("Store performance, profit, loss, orders, stock and team overview.", 18, 64);

            LocalDate end = LocalDate.now();
            LocalDate start = end.minusDays(6);
            String range = start.format(DateTimeFormatter.ofPattern("MMM d"))
                    + " - " + end.format(DateTimeFormatter.ofPattern("MMM d, yyyy"));
            int pillW = 244;
            int pillH = 46;
            int pillX = Math.max(500, w - pillW - 86);
            int pillY = 14;
            g2.setColor(new Color(13, 15, 20, 224));
            g2.fillRoundRect(pillX, pillY, pillW, pillH, 12, 12);
            g2.setColor(new Color(255, 255, 255, 28));
            g2.drawRoundRect(pillX, pillY, pillW, pillH, 12, 12);
            drawIcon(g2, Icon.CALENDAR, pillX + 30, pillY + 23, new Color(220, 224, 232), 0.55);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2.setColor(new Color(234, 236, 242));
            g2.drawString(range, pillX + 58, pillY + 29);
            g2.setColor(MUTED);
            g2.drawLine(pillX + pillW - 34, pillY + 20, pillX + pillW - 27, pillY + 27);
            g2.drawLine(pillX + pillW - 20, pillY + 20, pillX + pillW - 27, pillY + 27);

            int bellX = w - 48;
            int bellY = pillY + 23;
            g2.setColor(new Color(13, 15, 20, 224));
            g2.fillRoundRect(bellX - 22, bellY - 22, 44, 44, 12, 12);
            g2.setColor(new Color(255, 255, 255, 24));
            g2.drawRoundRect(bellX - 22, bellY - 22, 44, 44, 12, 12);
            drawIcon(g2, Icon.BELL, bellX, bellY, new Color(220, 224, 232), 0.58);
            int alerts = Math.max(0, stats == null ? 0 : stats.lowStockCount + stats.pendingApplications);
            if (alerts > 0) {
                String alertText = String.valueOf(Math.min(alerts, 9));
                g2.setColor(RED_HOT);
                g2.fillOval(bellX + 8, bellY - 25, 20, 20);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                g2.setColor(Color.WHITE);
                FontMetrics afm = g2.getFontMetrics();
                g2.drawString(alertText, bellX + 18 - afm.stringWidth(alertText) / 2, bellY - 10);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private abstract static class CardPanel extends JPanel {
        CardPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = quality(g);
            paintCard(g2);
            g2.dispose();
            super.paintComponent(g);
        }

        protected void paintCard(Graphics2D g2) {
            int w = getWidth();
            int h = getHeight();
            g2.setColor(new Color(0, 0, 0, 70));
            g2.fillRoundRect(3, 5, w - 6, h - 5, 14, 14);
            g2.setPaint(new LinearGradientPaint(0, 0, w, h,
                    new float[]{0f, 0.58f, 1f},
                    new Color[]{new Color(24, 26, 32, 236), new Color(13, 15, 21, 238), new Color(7, 9, 13, 242)}));
            g2.fillRoundRect(0, 0, w - 1, h - 1, 12, 12);
            g2.setPaint(new LinearGradientPaint(0, 0, w, 0,
                    new float[]{0f, 0.60f, 1f},
                    new Color[]{new Color(255, 255, 255, 16), new Color(255, 255, 255, 2), new Color(232, 32, 32, 24)}));
            g2.fillRoundRect(1, 1, w - 2, h - 2, 12, 12);
            g2.setColor(new Color(255, 255, 255, 28));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);
            g2.setColor(new Color(232, 32, 32, 44));
            g2.drawLine(14, 1, Math.min(w - 18, 112), 1);
        }
    }

    private class MetricCard extends CardPanel {
        private final String title;
        private final double value;
        private final ValueStyle style;
        private final double change;
        private final Icon icon;

        MetricCard(String title, double value, ValueStyle style, double change, Icon icon) {
            this.title = title;
            this.value = value;
            this.style = style;
            this.change = change;
            this.icon = icon;
        }

        @Override
        protected void paintCard(Graphics2D g2) {
            super.paintCard(g2);
            Color accent = trendColor(change);
            String displayValue = style == ValueStyle.MONEY ? animatedMoney(value) : animatedNumber(value);
            String caption = trendCaption(change);

            g2.setPaint(new LinearGradientPaint(18, 18, 72, 72,
                    new float[]{0f, 1f},
                    new Color[]{new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 55),
                        new Color(20, 8, 11, 220)}));
            g2.fillOval(17, 20, 58, 58);
            g2.setStroke(new BasicStroke(2.4f));
            g2.setColor(accent);
            g2.drawOval(17, 20, 58, 58);
            g2.setStroke(new BasicStroke(1f));
            drawIcon(g2, icon, 46, 49, accent, 1.02);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g2.setColor(MUTED);
            g2.drawString(title, 88, 32);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 24));
            g2.setColor(TEXT);
            g2.drawString(clipped(g2, displayValue, getWidth() - 102), 88, 62);

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g2.setColor(accent);
            g2.drawString(clipped(g2, caption, getWidth() - 104), 88, 83);
        }
    }

    private class ProfitOverviewCard extends CardPanel {
        private final List<TrendPoint> trend;

        ProfitOverviewCard(List<TrendPoint> trend) {
            this.trend = trend;
        }

        @Override
        protected void paintCard(Graphics2D g2) {
            super.paintCard(g2);
            int w = getWidth();
            int h = getHeight();
            drawTitle(g2, "PROFIT OVERVIEW", 18, 28);

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g2.setColor(GREEN);
            g2.fillRect(150, 21, 8, 8);
            g2.drawString("Profit", 164, 29);
            g2.setColor(RED);
            g2.fillRect(222, 21, 8, 8);
            g2.drawString("Loss", 236, 29);

            int left = 46;
            int top = 52;
            int chartW = w - 76;
            int chartH = h - 88;
            double max = 1;
            for (TrendPoint p : trend) {
                max = Math.max(max, Math.max(p.profit, p.loss));
            }
            max *= 1.18;

            g2.setColor(new Color(255, 255, 255, 16));
            for (int i = 0; i <= 4; i++) {
                int y = top + chartH * i / 4;
                g2.drawLine(left, y, left + chartW, y);
            }
            for (int i = 0; i < trend.size(); i++) {
                int x = left + chartW * i / Math.max(1, trend.size() - 1);
                g2.drawLine(x, top, x, top + chartH);
            }

            Path2D profit = new Path2D.Double();
            Path2D loss = new Path2D.Double();
            Path2D fill = new Path2D.Double();
            Path2D lossFill = new Path2D.Double();
            for (int i = 0; i < trend.size(); i++) {
                TrendPoint p = trend.get(i);
                int x = left + chartW * i / Math.max(1, trend.size() - 1);
                int py = top + chartH - (int) Math.round(((p.profit * animationProgress) / max) * chartH);
                int ly = top + chartH - (int) Math.round(((p.loss * animationProgress) / max) * chartH);
                if (i == 0) {
                    profit.moveTo(x, py);
                    loss.moveTo(x, ly);
                    fill.moveTo(x, top + chartH);
                    fill.lineTo(x, py);
                    lossFill.moveTo(x, top + chartH);
                    lossFill.lineTo(x, ly);
                } else {
                    profit.lineTo(x, py);
                    loss.lineTo(x, ly);
                    fill.lineTo(x, py);
                    lossFill.lineTo(x, ly);
                }
                g2.setColor(GREEN);
                g2.fillOval(x - 3, py - 3, 6, 6);
            }
            fill.lineTo(left + chartW, top + chartH);
            fill.closePath();
            lossFill.lineTo(left + chartW, top + chartH);
            lossFill.closePath();

            g2.setPaint(new GradientPaint(0, top, new Color(31, 211, 94, 88), 0, top + chartH, new Color(31, 211, 94, 4)));
            g2.fill(fill);
            g2.setPaint(new GradientPaint(0, top, new Color(232, 32, 32, 76), 0, top + chartH, new Color(232, 32, 32, 5)));
            g2.fill(lossFill);
            g2.setStroke(new BasicStroke(2f));
            g2.setColor(GREEN);
            g2.draw(profit);
            g2.setColor(RED);
            g2.draw(loss);

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g2.setColor(MUTED);
            for (int i = 0; i < trend.size(); i += 2) {
                int x = left + chartW * i / Math.max(1, trend.size() - 1);
                g2.drawString(trend.get(i).month, x - 10, top + chartH + 22);
            }
        }
    }

    private class DonutCard extends CardPanel {
        private final String title;
        private final List<Slice> slices;
        private final boolean money;
        private final String centerText;

        DonutCard(String title, List<Slice> slices, boolean money, String centerText) {
            this.title = title;
            this.slices = slices;
            this.money = money;
            this.centerText = centerText;
        }

        @Override
        protected void paintCard(Graphics2D g2) {
            super.paintCard(g2);
            int w = getWidth();
            int h = getHeight();
            drawTitle(g2, title, 16, 28);

            double total = 0;
            for (Slice s : slices) {
                total += Math.max(0, s.value);
            }
            total = total <= 0 ? 1 : total;

            int size = Math.min(130, Math.min(w / 2, h - 70));
            int x = 24;
            int y = 58;
            double start = 90;
            for (Slice s : slices) {
                double extent = -360.0 * Math.max(0, s.value) / total * animationProgress;
                g2.setColor(s.color);
                g2.fill(new Arc2D.Double(x, y, size, size, start, extent, Arc2D.PIE));
                start += -360.0 * Math.max(0, s.value) / total;
            }

            int inner = (int) (size * 0.56);
            int ix = x + (size - inner) / 2;
            int iy = y + (size - inner) / 2;
            g2.setColor(new Color(7, 9, 13));
            g2.fill(new Ellipse2D.Double(ix, iy, inner, inner));
            g2.setColor(new Color(255, 255, 255, 18));
            g2.drawOval(ix, iy, inner, inner);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2.setColor(TEXT);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(centerText, x + size / 2 - fm.stringWidth(centerText) / 2, y + size / 2 + 4);

            int lx = x + size + 26;
            int ly = 70;
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            for (Slice s : slices) {
                if (ly > h - 20) {
                    break;
                }
                g2.setColor(s.color);
                g2.fillRoundRect(lx, ly - 10, 10, 10, 4, 4);
                g2.setColor(TEXT);
                g2.drawString(clipped(g2, s.name, Math.max(40, w - lx - 20)), lx + 18, ly);
                g2.setColor(MUTED);
                String val = money ? MONEY.format(s.value * animationProgress)
                        : NUMBER.format(Math.round(s.value * animationProgress));
                String pct = CHANGE.format((s.value / total) * 100.0 * animationProgress) + "%";
                g2.drawString(clipped(g2, val + " (" + pct + ")", Math.max(40, w - lx - 20)), lx + 18, ly + 18);
                ly += 42;
            }
        }
    }

    private class ProductsCard extends CardPanel {
        @Override
        protected void paintCard(Graphics2D g2) {
            super.paintCard(g2);
            drawTitle(g2, "TOP SELLING PRODUCTS", 16, 28);
            drawRowsHeader(g2, 18, 54, "Product", "Sold", "Revenue");
            int y = 78;
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            for (NameValue row : stats.topProducts) {
                if (y > getHeight() - 22) {
                    break;
                }
                drawDivider(g2, y + 12);
                g2.setColor(TEXT);
                g2.drawString(clipped(g2, row.name, getWidth() - 160), 18, y);
                g2.setColor(MUTED);
                g2.drawString(NUMBER.format(row.value), getWidth() - 116, y);
                g2.drawString(money(row.extra), getWidth() - 70, y);
                y += 30;
            }
            if (stats.topProducts.isEmpty()) {
                drawEmpty(g2, "No product sales yet");
            }
        }
    }

    private class LowStockCard extends CardPanel {
        @Override
        protected void paintCard(Graphics2D g2) {
            super.paintCard(g2);
            drawTitle(g2, "LOW STOCK ALERT", 16, 28);
            drawRowsHeader(g2, 18, 54, "Product", "Stock", "Status");
            int y = 78;
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            for (NameValue row : stats.lowStockItems) {
                if (y > getHeight() - 22) {
                    break;
                }
                drawDivider(g2, y + 12);
                g2.setColor(TEXT);
                g2.drawString(clipped(g2, row.name, getWidth() - 150), 18, y);
                g2.setColor(ORANGE);
                g2.drawString(NUMBER.format(row.value), getWidth() - 100, y);
                drawPill(g2, row.value <= 3 ? "Critical" : "Low", getWidth() - 68, y - 15,
                        row.value <= 3 ? RED : ORANGE);
                y += 30;
            }
            if (stats.lowStockItems.isEmpty()) {
                drawEmpty(g2, "Stock is healthy");
            }
        }
    }

    private class ActivityCard extends CardPanel {
        @Override
        protected void paintCard(Graphics2D g2) {
            super.paintCard(g2);
            drawTitle(g2, "RECENT ACTIVITY", 16, 28);
            int y = 62;
            for (Activity row : stats.recentActivity) {
                Color c = row.type.equals("Payment") ? ORANGE : row.type.equals("Application") ? BLUE : GREEN;
                g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 32));
                g2.fillOval(16, y - 18, 30, 30);
                drawIcon(g2, row.type.equals("Payment") ? Icon.CARD : row.type.equals("Application") ? Icon.BRIEFCASE : Icon.CART,
                        31, y - 3, c, 0.55);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                g2.setColor(TEXT);
                g2.drawString(clipped(g2, row.title, getWidth() - 74), 56, y - 7);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                g2.setColor(MUTED);
                g2.drawString(clipped(g2, row.subtitle, getWidth() - 74), 56, y + 10);
                g2.setColor(new Color(255, 255, 255, 16));
                g2.drawLine(16, y + 24, getWidth() - 16, y + 24);
                y += 48;
                if (y > getHeight() - 20) {
                    break;
                }
            }
            if (stats.recentActivity.isEmpty()) {
                drawEmpty(g2, "No recent activity");
            }
        }
    }

    private class DiscountCard extends CardPanel {
        @Override
        protected void paintCard(Graphics2D g2) {
            super.paintCard(g2);
            drawTitle(g2, "DISCOUNT IMPACT", 16, 28);
            drawIcon(g2, Icon.GIFT, getWidth() - 38, 28, RED, 0.75);

            int colW = (getWidth() - 44) / 3;
            String[] labels = {"Orders", "Discount", "Net Profit"};
            String[] values = {
                animatedNumber(stats.discountedPayments),
                animatedMoney(stats.discountLoss),
                animatedMoney(stats.profit)
            };
            Color[] colors = {TEXT, RED_HOT, GREEN};
            for (int i = 0; i < 3; i++) {
                int x = 18 + i * colW;
                g2.setColor(new Color(255, 255, 255, 14));
                if (i > 0) {
                    g2.drawLine(x - 10, 50, x - 10, getHeight() - 22);
                }
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                g2.setColor(MUTED);
                g2.drawString(labels[i], x, 70);
                g2.setFont(new Font("Segoe UI", Font.BOLD, i == 0 ? 24 : 17));
                g2.setColor(colors[i]);
                g2.drawString(values[i], x, 101);
            }

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g2.setColor(MUTED);
            g2.drawString("Loss = discounts + cancelled orders", 18, getHeight() - 18);
        }
    }

    private class PersonCard extends CardPanel {
        private final String title;
        private final BestPerson person;
        private final Icon icon;
        private final Color accent;

        PersonCard(String title, BestPerson person, Icon icon, Color accent) {
            this.title = title;
            this.person = person;
            this.icon = icon;
            this.accent = accent;
        }

        @Override
        protected void paintCard(Graphics2D g2) {
            super.paintCard(g2);
            drawTitle(g2, title, 16, 28);
            g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 28));
            g2.fillOval(22, 58, 58, 58);
            g2.setColor(accent);
            g2.drawOval(22, 58, 58, 58);
            drawIcon(g2, icon, 51, 86, accent, 0.9);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
            g2.setColor(TEXT);
            g2.drawString(clipped(g2, person.name, getWidth() - 110), 96, 76);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g2.setColor(MUTED);
            g2.drawString(person.label, 96, 96);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
            g2.setColor(Color.WHITE);
            String value = person.amount > 0 ? animatedMoney(person.amount) : animatedNumber(person.count);
            g2.drawString(value, 96, 124);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g2.setColor(MUTED);
            g2.drawString("Orders: " + animatedNumber(person.count), 96, 144);
        }
    }

    private class PerformanceCard extends CardPanel {
        @Override
        protected void paintCard(Graphics2D g2) {
            super.paintCard(g2);
            drawTitle(g2, "STORE PERFORMANCE", 16, 28);
            int score = performanceScore();
            int cx = 74;
            int cy = 92;
            int size = 72;
            g2.setStroke(new BasicStroke(9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(255, 255, 255, 22));
            g2.drawArc(cx - size / 2, cy - size / 2, size, size, 90, -360);
            g2.setColor(score >= 70 ? GREEN : score >= 45 ? ORANGE : RED);
            int animatedScore = (int) Math.round(score * animationProgress);
            g2.drawArc(cx - size / 2, cy - size / 2, size, size, 90, -(int) (360 * animatedScore / 100.0));
            g2.setStroke(new BasicStroke(1f));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 19));
            g2.setColor(TEXT);
            String label = animatedScore + "%";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(label, cx - fm.stringWidth(label) / 2, cy + 7);

            int x = 128;
            int y = 62;
            drawCheck(g2, x, y, "Profit margin", stats.revenue <= 0 ? "No sales yet" : percentChange(stats.profit, stats.revenue));
            drawCheck(g2, x, y + 34, "Order fulfillment", new DecimalFormat("0").format(completionRate() * 100) + "% complete");
            drawCheck(g2, x, y + 68, "Stock health", stats.lowStockCount + " alerts");
        }

        private void drawCheck(Graphics2D g2, int x, int y, String title, String value) {
            g2.setColor(GREEN);
            g2.drawOval(x, y - 10, 12, 12);
            g2.drawLine(x + 3, y - 4, x + 6, y - 1);
            g2.drawLine(x + 6, y - 1, x + 11, y - 8);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g2.setColor(TEXT);
            g2.drawString(title, x + 20, y);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g2.setColor(MUTED);
            g2.drawString(value, x + 20, y + 15);
        }
    }

    private void drawRowsHeader(Graphics2D g2, int x, int y, String c1, String c2, String c3) {
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        g2.setColor(MUTED);
        g2.drawString(c1, x, y);
        g2.drawString(c2, getWidth() - 118, y);
        g2.drawString(c3, getWidth() - 72, y);
        drawDivider(g2, y + 10);
    }

    private void drawDivider(Graphics2D g2, int y) {
        g2.setColor(new Color(255, 255, 255, 16));
        g2.drawLine(16, y, getWidth() - 16, y);
    }

    private void drawPill(Graphics2D g2, String text, int x, int y, Color color) {
        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
        int width = Math.max(44, g2.getFontMetrics().stringWidth(text) + 18);
        g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 38));
        g2.fillRoundRect(x, y, width, 20, 6, 6);
        g2.setColor(color);
        g2.drawRoundRect(x, y, width, 20, 6, 6);
        g2.drawString(text, x + 9, y + 14);
    }

    private void drawEmpty(Graphics2D g2, String text) {
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        g2.setColor(MUTED);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, getWidth() / 2 - fm.stringWidth(text) / 2, getHeight() / 2 + 4);
    }

    private static class Slice {
        final String name;
        final double value;
        final Color color;

        Slice(String name, double value, Color color) {
            this.name = name;
            this.value = value;
            this.color = color;
        }
    }

    private enum Icon {
        ANALYTICS, REVENUE, CART, USERS, USER, BOX, CARD, BRIEFCASE, GIFT, CALENDAR, BELL
    }

    private enum ValueStyle {
        MONEY, NUMBER
    }

    private static void drawIcon(Graphics2D g2, Icon icon, int cx, int cy, Color color, double scale) {
        Graphics2D copy = (Graphics2D) g2.create();
        copy.translate(cx, cy);
        copy.scale(scale, scale);
        copy.setColor(color);
        copy.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (icon) {
            case ANALYTICS -> {
                copy.drawLine(-18, 14, -18, -12);
                copy.drawLine(-18, 14, 20, 14);
                copy.drawLine(-10, 6, -10, 14);
                copy.drawLine(0, -2, 0, 14);
                copy.drawLine(10, -12, 10, 14);
                copy.drawLine(-12, -1, -2, -7);
                copy.drawLine(-2, -7, 9, -17);
                copy.drawLine(9, -17, 18, -8);
            }
            case REVENUE -> {
                copy.drawOval(-15, -15, 30, 30);
                copy.setFont(new Font("Segoe UI", Font.BOLD, 25));
                copy.drawString("$", -7, 9);
            }
            case CART -> {
                copy.drawLine(-18, -14, -10, -14);
                copy.drawLine(-10, -14, -4, 10);
                copy.drawLine(-4, 10, 18, 10);
                copy.drawLine(-7, -4, 22, -4);
                copy.drawLine(22, -4, 16, 10);
                copy.fillOval(-4, 17, 4, 4);
                copy.fillOval(14, 17, 4, 4);
            }
            case USERS -> {
                copy.drawOval(-18, -11, 17, 17);
                copy.drawArc(-26, 6, 32, 22, 25, 130);
                copy.drawOval(6, -11, 17, 17);
                copy.drawArc(-2, 6, 32, 22, 25, 130);
            }
            case USER -> {
                copy.drawOval(-10, -18, 20, 20);
                copy.drawArc(-22, 4, 44, 30, 25, 130);
            }
            case BOX -> {
                Path2D p = new Path2D.Double();
                p.moveTo(0, -20);
                p.lineTo(18, -10);
                p.lineTo(18, 12);
                p.lineTo(0, 22);
                p.lineTo(-18, 12);
                p.lineTo(-18, -10);
                p.closePath();
                copy.draw(p);
                copy.drawLine(-18, -10, 0, 0);
                copy.drawLine(18, -10, 0, 0);
                copy.drawLine(0, 0, 0, 22);
            }
            case CARD -> {
                copy.drawRoundRect(-22, -14, 44, 28, 3, 3);
                copy.drawLine(-22, -4, 22, -4);
                copy.drawLine(-14, 7, -5, 7);
                copy.drawLine(6, 7, 14, 7);
            }
            case BRIEFCASE -> {
                copy.drawRoundRect(-21, -10, 42, 26, 4, 4);
                copy.drawLine(-7, -10, -7, -18);
                copy.drawLine(7, -10, 7, -18);
                copy.drawLine(-7, -18, 7, -18);
                copy.drawLine(-21, 0, 21, 0);
            }
            case GIFT -> {
                copy.drawRoundRect(-18, -4, 36, 24, 4, 4);
                copy.drawRect(-20, -13, 40, 10);
                copy.drawLine(0, -13, 0, 20);
                copy.drawArc(-16, -22, 16, 12, 0, 190);
                copy.drawArc(0, -22, 16, 12, -10, 190);
            }
            case CALENDAR -> {
                copy.drawRoundRect(-17, -15, 34, 30, 4, 4);
                copy.drawLine(-17, -6, 17, -6);
                copy.drawLine(-8, -20, -8, -10);
                copy.drawLine(8, -20, 8, -10);
                copy.drawLine(-8, 1, -2, 1);
                copy.drawLine(5, 1, 11, 1);
                copy.drawLine(-8, 8, -2, 8);
                copy.drawLine(5, 8, 11, 8);
            }
            case BELL -> {
                copy.drawArc(-13, -17, 26, 26, 20, 140);
                copy.drawLine(-13, -2, -17, 12);
                copy.drawLine(13, -2, 17, 12);
                copy.drawLine(-17, 12, 17, 12);
                copy.drawArc(-5, 13, 10, 8, 200, 140);
            }
        }
        copy.dispose();
    }
}
