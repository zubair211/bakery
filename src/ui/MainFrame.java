package ui;

import model.*;
import controller.*;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private JPanel categoriesReturnPanel;
    private String categoriesReturnPage;

    public MainFrame() {
        setTitle("Sweet Crumbs - Bakery Order and Delivery System");
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1120, screen.width), Math.min(740, screen.height));
        setMinimumSize(new Dimension(Math.min(940, screen.width), Math.min(580, screen.height)));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        showPage("welcome");
    }

    /** Shows this main window again, on the given page. Used by the login and sign up screens. */
    public void openPage(String page) {
        showPage(page);
        setVisible(true);
    }

    public void showPage(String page) {
        // Dashboards need the matching role; the welcome page always ends the session.
        if (!AuthController.canAccess(page)) page = "welcome";
        if ("welcome".equals(page)) AuthController.logout();
        if ("categories".equals(page)) {
            if (categoriesReturnPanel == null) {
                categoriesReturnPage = AuthController.currentRole();
                categoriesReturnPanel = getContentPane() instanceof JPanel
                        ? (JPanel) getContentPane() : null;
            }
            setContentPane(new CategoryPanel(this, categoriesReturnPage == null ? "welcome" : categoriesReturnPage));
            revalidate();
            repaint();
            return;
        }
        if (categoriesReturnPanel != null && page.equals(categoriesReturnPage)) {
            setContentPane(categoriesReturnPanel);
            categoriesReturnPanel = null;
            categoriesReturnPage = null;
            revalidate();
            repaint();
            return;
        }
        categoriesReturnPanel = null;
        categoriesReturnPage = null;
        // Login and Sign Up are separate windows, so the main window is hidden while they are open.
        if ("login".equals(page) || "register".equals(page)) {
            setVisible(false);
            JFrame screen = "login".equals(page) ? new LoginScreen(this) : new SignupScreen(this);
            screen.setVisible(true);
            return;
        }
        JPanel next;
        switch (page) {
            case "guest": next = new GuestPanel(this); break;
            case "customer": next = new CustomerPanel(this); break;
            case "admin": next = new AdminPanel(this); break;
            case "supplier": next = new SupplierPanel(this); break;
            default: next = new WelcomePanel(this);
        }
        setContentPane(next);
        revalidate();
        repaint();
    }
}
