package com.eventsphere.ui;

import com.eventsphere.model.User;
import com.eventsphere.service.AuthService;

import javax.swing.*;
import java.awt.*;

public final class LoginFrame extends JFrame {
    private final AuthService auth;
    private final java.util.function.Consumer<User> onLogin;
    private final JTextField email = new JTextField(22);
    private final JPasswordField password = new JPasswordField(22);

    public LoginFrame(AuthService auth, java.util.function.Consumer<User> onLogin) {
        super("EventSphere — Sign in");
        this.auth = auth;
        this.onLogin = onLogin;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 10, 24));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.LINE_START;
        addRow(form, c, 0, "Email", email);
        addRow(form, c, 1, "Password", password);
        JButton signIn = new JButton("Sign in");
        JButton register = new JButton("Create participant account");
        JPanel buttons = new JPanel();
        buttons.add(signIn);
        buttons.add(register);
        signIn.addActionListener(event -> signIn());
        register.addActionListener(event -> register());
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(signIn);
        pack();
        setLocationRelativeTo(null);
    }

    private void addRow(JPanel panel, GridBagConstraints c, int row, String label, JComponent field) {
        c.gridx = 0; c.gridy = row; panel.add(new JLabel(label), c);
        c.gridx = 1; panel.add(field, c);
    }

    private void signIn() {
        try {
            User user = auth.login(email.getText(), new String(password.getPassword()));
            dispose();
            onLogin.accept(user);
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void register() {
        JTextField name = new JTextField(22);
        JTextField newEmail = new JTextField(22);
        JPasswordField newPassword = new JPasswordField(22);
        JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
        panel.add(new JLabel("Full name")); panel.add(name);
        panel.add(new JLabel("Email")); panel.add(newEmail);
        panel.add(new JLabel("Password (at least 10 characters)")); panel.add(newPassword);
        if (JOptionPane.showConfirmDialog(this, panel, "Create participant account",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            User created = auth.register(name.getText(), newEmail.getText(), new String(newPassword.getPassword()));
            JOptionPane.showMessageDialog(this, "Account created. You can now sign in.");
            email.setText(created.email());
            password.requestFocusInWindow();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Unable to continue", JOptionPane.ERROR_MESSAGE);
    }
}
