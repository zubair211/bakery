import controller.AppController;
import ui.MainFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Sweet Crumbs - Bakery Order and Delivery System (3-tier).
 *
 *   ui          PRESENTATION TIER  windows, panels, buttons (only calls controllers)
 *   controller  BUSINESS TIER      rules, checks, permissions (only calls DAOs)
 *   dao         DATA TIER          SQL and the MySQL connection (only talks to the database)
 *   model       plain data classes passed between the tiers
 */
public class Main {
    public static void main(String[] args) {
        try {
            AppController.startup();
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(null,
                    "Could not start the database.\n\n" + e.getMessage()
                    + "\n\nCheck that MySQL is running and the login in dao/DB.java is correct.",
                    "Sweet Crumbs", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
            System.exit(1);
        }
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
