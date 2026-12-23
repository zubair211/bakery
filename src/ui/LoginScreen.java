package ui;

import model.*;
import controller.*;
import javax.swing.*;

/** Separate window where an existing user signs in. */
public class LoginScreen extends AuthWindow {
    private final MainFrame frame;
    private final JTextField username = new JTextField(22);
    private final JPasswordField password = new JPasswordField(22);

    public LoginScreen(MainFrame frame) {
        this(frame, "");
    }

    public LoginScreen(MainFrame frame, String savedUsername) {
        super("Sweet Crumbs - Login", "Login to your account", "cream", "Welcome back. Your treats are waiting.");
        this.frame = frame;

        addField("Username / Email", username);
        addField("Password", password);
        UI.addRow(form, showPasswordBox("Show password", password), 8);

        JButton login = Theme.button("Login");
        JButton signup = Theme.yellowButton("New user? Sign Up");
        JButton back = Theme.outlineButton("Back");
        UI.addRow(form, login, 16);
        UI.addRow(form, signup, 8);
        UI.addRow(form, back, 8);

        login.addActionListener(e -> doLogin());
        signup.addActionListener(e -> {
            new SignupScreen(frame).setVisible(true);
            dispose();
        });
        back.addActionListener(e -> {
            frame.openPage("welcome");
            dispose();
        });
        getRootPane().setDefaultButton(login); // pressing Enter logs in
        finish();

        username.setText(savedUsername);
        if (!savedUsername.isEmpty()) SwingUtilities.invokeLater(password::requestFocusInWindow);
    }

    private void doLogin() {
        String name = username.getText().trim();
        String pass = new String(password.getPassword());
        try {
            User user = AuthController.login(name, pass);
            frame.openPage(user.role); // opens the admin, supplier or customer dashboard
            dispose();
        } catch (RuntimeException ex) {
            UI.info(this, ex.getMessage());
            if (!pass.isEmpty()) {
                password.setText("");
                password.requestFocusInWindow();
            }
        }
    }
}
