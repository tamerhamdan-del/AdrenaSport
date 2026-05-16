package adrenasport.view;

import adrenasport.model.User;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;

public class EmployeeDashboard extends JFrame {

    public EmployeeDashboard(User user) {
        setTitle("AdrenaSport - Employee Dashboard");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                SessionExitScreen.showExit(EmployeeDashboard.this);
            }
        });
        setSize(900, 560);
        setLocationRelativeTo(null);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JButton backButton = new JButton("Back to Login");
        backButton.addActionListener(e -> backToLogin());

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftPanel.add(backButton);

        JLabel welcomeLabel = new JLabel("Welcome Employee, " + user.getFirstName(), SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));

        headerPanel.add(leftPanel, BorderLayout.WEST);
        headerPanel.add(welcomeLabel, BorderLayout.CENTER);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Inventory", createPlaceholder("Monitor inventory levels"));
        tabs.addTab("Stock Requests", createPlaceholder("Submit stock requests"));

        add(headerPanel, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    private void backToLogin() {
        if (LogoutConfirmDialog.confirm(this)) {
            SessionExitScreen.showLogout(this);
        }
    }

    private JPanel createPlaceholder(String text) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel(text, SwingConstants.CENTER), BorderLayout.CENTER);
        return panel;
    }
}
