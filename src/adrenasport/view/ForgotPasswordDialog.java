package adrenasport.view;

import adrenasport.dao.UserDAO;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

public class ForgotPasswordDialog extends JDialog {

    private final JTextField emailField =
            new JTextField(18);

    private final JTextField phoneField =
            new JTextField(18);

    private final JPasswordField newPasswordField =
            new JPasswordField(18);

    private final UserDAO userDAO =
            new UserDAO();

    public ForgotPasswordDialog(JFrame parent) {

        super(parent,
                "Reset Password",
                true);

        setSize(520, 420);

        setLocationRelativeTo(parent);

        JPanel background =
                new JPanel(new BorderLayout());

        background.setBackground(
                new Color(10,15,20)
        );

        setContentPane(background);

        buildUI();
    }

    private void buildUI() {

        JPanel root =
                new JPanel(
                        new BorderLayout(0,18)
                );

        root.setOpaque(false);

        root.setBorder(
                new EmptyBorder(
                        30,
                        34,
                        30,
                        34
                )
        );

        JLabel title =
                new JLabel(
                        "RESET PASSWORD",
                        SwingConstants.CENTER
                );

        title.setForeground(Color.WHITE);

        title.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        24
                )
        );

        root.add(title, BorderLayout.NORTH);

        JPanel card =
                new JPanel(new GridBagLayout());

        card.setBackground(
                new Color(20,22,28)
        );

        card.setBorder(
                new EmptyBorder(
                        26,
                        28,
                        24,
                        28
                )
        );

        styleField(emailField);

        styleField(phoneField);

        styleField(newPasswordField);

        GridBagConstraints gbc =
                new GridBagConstraints();

        gbc.gridx = 0;

        gbc.weightx = 1;

        gbc.fill =
                GridBagConstraints.HORIZONTAL;

        addField(
                card,
                gbc,
                0,
                "EMAIL",
                emailField
        );

        addField(
                card,
                gbc,
                2,
                "PHONE",
                phoneField
        );

        addField(
                card,
                gbc,
                4,
                "NEW PASSWORD",
                newPasswordField
        );

        JButton resetButton =
                new JButton("UPDATE PASSWORD");

        resetButton.setBackground(
                new Color(238,35,45)
        );

        resetButton.setForeground(Color.WHITE);

        resetButton.setFocusPainted(false);

        resetButton.setBorder(
                new EmptyBorder(
                        12,
                        20,
                        12,
                        20
                )
        );

        resetButton.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        14
                )
        );

        resetButton.addActionListener(
                e -> resetPassword()
        );

        gbc.gridy = 6;

        gbc.insets =
                new Insets(22,0,0,0);

        card.add(resetButton, gbc);

        root.add(card, BorderLayout.CENTER);

        add(root, BorderLayout.CENTER);
    }

    private void addField(
            JPanel panel,
            GridBagConstraints gbc,
            int row,
            String labelText,
            java.awt.Component component
    ) {

        JLabel label =
                new JLabel(labelText);

        label.setForeground(
                new Color(177,184,196)
        );

        label.setFont(
                new Font(
                        "Segoe UI",
                        Font.BOLD,
                        11
                )
        );

        gbc.gridy = row;

        gbc.insets =
                new Insets(
                        row == 0 ? 0 : 14,
                        0,
                        5,
                        0
                );

        panel.add(label, gbc);

        gbc.gridy = row + 1;

        gbc.insets =
                new Insets(0,0,0,0);

        panel.add(component, gbc);
    }

    private void styleField(JTextField field) {

        field.setPreferredSize(
                new Dimension(420,42)
        );

        field.setBackground(
                new Color(22,24,29)
        );

        field.setForeground(Color.WHITE);

        field.setCaretColor(
                new Color(255,72,48)
        );

        field.setFont(
                new Font(
                        "Segoe UI",
                        Font.PLAIN,
                        14
                )
        );

        field.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(99,32,42),
                                1
                        ),
                        new EmptyBorder(
                                0,
                                13,
                                0,
                                13
                        )
                )
        );
    }

    private void resetPassword() {

        String email =
                emailField.getText().trim();

        String phone =
                phoneField.getText().trim();

        String newPassword =
                new String(
                        newPasswordField.getPassword()
                );

        if(email.isEmpty()
                || phone.isEmpty()
                || newPassword.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please fill email, phone, and new password."
            );

            return;
        }

        if(userDAO.resetPassword(
                email,
                phone,
                newPassword
        )) {

            JOptionPane.showMessageDialog(
                    this,
                    "Password updated successfully."
            );

            dispose();

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "No matching account found for this email and phone."
            );
        }
    }
}