package com.mycompany.footballbooking;

import java.awt.*;
import javax.swing.*;

/** Screen 1: Login */
public class LoginFrame extends JFrame {
    private final JTextField txtUsername = new JTextField(15);
    private final JPasswordField txtPassword = new JPasswordField(15);
    private final JCheckBox chkShow = new JCheckBox("Show password");
    private final JButton btnLogin = new JButton("Login");
    private final JButton btnClear = new JButton("Clear");

    public LoginFrame() {
        super("Football Pitch Booking System - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("System Login", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        title.setBorder(BorderFactory.createEmptyBorder(15, 0, 5, 0));
        add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0; c.gridy = 0; form.add(new JLabel("Username:"), c);
        c.gridx = 1; form.add(txtUsername, c);
        c.gridx = 0; c.gridy = 1; form.add(new JLabel("Password:"), c);
        c.gridx = 1; form.add(txtPassword, c);
        c.gridx = 1; c.gridy = 2; form.add(chkShow, c);
        add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttons.add(btnLogin);
        buttons.add(btnClear);
        JLabel hint = new JLabel("Demo: staff1 / 1234  or  owner / admin123", SwingConstants.CENTER);
        hint.setForeground(Color.GRAY);
        JPanel south = new JPanel(new BorderLayout());
        south.add(buttons, BorderLayout.CENTER);
        south.add(hint, BorderLayout.SOUTH);
        south.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        add(south, BorderLayout.SOUTH);

        btnLogin.addActionListener(e -> doLogin());
        btnClear.addActionListener(e -> { txtUsername.setText(""); txtPassword.setText(""); txtUsername.requestFocus(); });
        chkShow.addActionListener(e -> txtPassword.setEchoChar(chkShow.isSelected() ? (char) 0 : '\u2022'));
        getRootPane().setDefaultButton(btnLogin);

        pack();
        setSize(Math.max(getWidth(), 380), getHeight());
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void doLogin() {
        String u = txtUsername.getText().trim();
        String p = new String(txtPassword.getPassword());
        if (u.isEmpty() || p.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter username and password.", "Missing data", JOptionPane.WARNING_MESSAGE);
            return;
        }
        User user = DataStore.login(u, p);
        if (user == null) {
            JOptionPane.showMessageDialog(this, "Invalid username or password.", "Login failed", JOptionPane.ERROR_MESSAGE);
            return;
        }
        DataStore.currentUser = user;
        new DashboardFrame().setVisible(true);
        dispose();
    }
}
