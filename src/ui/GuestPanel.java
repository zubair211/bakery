package ui;

import model.*;
import controller.*;
import javax.swing.*;
import java.awt.*;

public class GuestPanel extends JPanel {
    public GuestPanel(MainFrame frame) {
        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);
        JButton login = Theme.yellowButton("Login to Order");
        JButton back = Theme.outlineButton("Back");
        add(UI.header("Guest - Browse Bakery", login, back), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(8, 24, 18, 18));
        body.add(UI.label("Our menu", Theme.heading(), Theme.INK), BorderLayout.NORTH);
        body.add(UI.scroll(new ProductGrid(false)), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        login.addActionListener(e -> frame.showPage("login"));
        back.addActionListener(e -> frame.showPage("welcome"));
    }
}
