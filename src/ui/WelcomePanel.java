package ui;

import model.*;
import controller.*;
import javax.swing.*;
import java.awt.*;

public class WelcomePanel extends JPanel {
    public WelcomePanel(MainFrame frame) {
        setLayout(new BorderLayout());
        setBackground(Theme.BACKGROUND);
        add(UI.header("Sweet Crumbs"), BorderLayout.NORTH);

        JPanel words = new JPanel(new GridBagLayout());
        words.setOpaque(false);
        UI.addRow(words, UI.label("Sweet Crumbs Bakery", Theme.title(), Theme.INK), 0);
        UI.addRow(words, UI.label("Freshly baked happiness, delivered to your door", Theme.font(Font.PLAIN, 18), Theme.MUTED), 8);

        JButton login = Theme.button("Login");
        JButton register = Theme.yellowButton("Create Account");
        JButton guest = Theme.outlineButton("Continue as Guest");
        JButton exit = Theme.outlineButton("Exit");
        JPanel first = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        first.setOpaque(false);
        first.add(login); first.add(Box.createHorizontalStrut(10)); first.add(register);
        JPanel second = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        second.setOpaque(false);
        second.add(guest); second.add(Box.createHorizontalStrut(10)); second.add(exit);
        UI.addRow(words, first, 28);
        UI.addRow(words, second, 10);

        JPanel hero = new JPanel(new GridBagLayout());
        hero.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(0, 24, 0, 24);
        hero.add(words, c);
        hero.add(new Art("cream", true, 360, 360), c);
        add(hero, BorderLayout.CENTER);

        login.addActionListener(e -> frame.showPage("login"));
        register.addActionListener(e -> frame.showPage("register"));
        guest.addActionListener(e -> frame.showPage("guest"));
        exit.addActionListener(e -> System.exit(0));
    }
}
