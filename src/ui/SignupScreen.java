package ui;

import model.*;
import controller.*;
import javax.swing.*;

/** Separate window where a new customer creates an account. */
public class SignupScreen extends AuthWindow {
    private static final int MIN_PASSWORD = 6;

    private final MainFrame frame;
    private final JTextField name = new JTextField(22);
    private final JTextField email = new JTextField(22);
    private final JPasswordField password = new JPasswordField(22);
    private final JPasswordField confirm = new JPasswordField(22);

    public SignupScreen(MainFrame frame) {
        super("Sweet Crumbs - Sign Up", "Create Customer Account", "cupcake", "Join us and order in minutes.");
        this.frame = frame;

        addField("Full Name", name);
        addField("Email / Username", email);
        addField("Password (at least " + MIN_PASSWORD + " characters)", password);
        addField("Confirm Password", confirm);
        UI.addRow(form, showPasswordBox("Show passwords", password, confirm), 6);

        JButton signup = Theme.button("Sign Up");
        JButton login = Theme.yellowButton("Already have an account? Login");
        JButton back = Theme.outlineButton("Back");
        UI.addRow(form, signup, 10);
        UI.addRow(form, login, 6);
        UI.addRow(form, back, 6);

        signup.addActionListener(e -> createAccount());
        login.addActionListener(e -> {
            new LoginScreen(frame).setVisible(true);
            dispose();
        });
        back.addActionListener(e -> {
            frame.openPage("welcome");
            dispose();
        });
        getRootPane().setDefaultButton(signup); // pressing Enter signs up
        finish();
    }

    private void createAccount() {
        String fullName = name.getText().trim();
        String username = email.getText().trim();
        String pass = new String(password.getPassword());
        String again = new String(confirm.getPassword());

        try {
            AuthController.register(fullName, username, pass, again);
        } catch (RuntimeException ex) {
            UI.info(this, ex.getMessage());
            return;
        }
        UI.info(this, "Registration successful. You can now login.");
        new LoginScreen(frame, username).setVisible(true);
        dispose();
    }
}
