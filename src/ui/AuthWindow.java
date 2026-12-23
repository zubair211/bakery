package ui;

import model.*;
import controller.*;
import javax.swing.*;
import java.awt.*;

/** The shared design of the Login and Sign Up windows: a blue picture side and a form side. */
public abstract class AuthWindow extends JFrame {
    protected final JPanel form = new JPanel(new GridBagLayout());

    protected AuthWindow(String windowTitle, String heading, String picture, String message) {
        setTitle(windowTitle);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(Theme.BLUE);
        side.setPreferredSize(new Dimension(340, 560));
        JPanel words = new JPanel(new GridLayout(0, 1, 0, 4));
        words.setOpaque(false);
        words.setBorder(BorderFactory.createEmptyBorder(34, 30, 0, 20));
        words.add(UI.label("Sweet Crumbs", Theme.font(Font.BOLD, 28), Color.WHITE));
        words.add(UI.label(message, Theme.normal(), Color.WHITE));
        side.add(words, BorderLayout.NORTH);
        side.add(new Art(picture, true, 280, 280), BorderLayout.CENTER);
        side.add(Box.createVerticalStrut(40), BorderLayout.SOUTH);

        form.setOpaque(false);
        UI.addRow(form, UI.label(heading, Theme.heading(), Theme.INK), 0);
        JPanel holder = new JPanel(new GridBagLayout());
        holder.setBackground(Theme.BACKGROUND);
        holder.setBorder(BorderFactory.createEmptyBorder(14, 44, 18, 44));
        holder.add(form);
        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Theme.BACKGROUND);
        right.add(UI.awning(), BorderLayout.NORTH);
        right.add(holder, BorderLayout.CENTER);

        JPanel page = new JPanel(new BorderLayout());
        page.add(side, BorderLayout.WEST);
        page.add(right, BorderLayout.CENTER);
        setContentPane(page);
    }

    /** Adds a label and the box under it. */
    protected void addField(String name, JTextField field) {
        UI.addRow(form, UI.label(name, Theme.bold(), Theme.INK), 10);
        UI.addRow(form, UI.style(field), 4);
    }

    protected JCheckBox showPasswordBox(String text, JPasswordField... fields) {
        JCheckBox box = new JCheckBox(text);
        box.setFont(Theme.normal());
        box.setForeground(Theme.INK);
        box.setOpaque(false);
        char dots = fields[0].getEchoChar();
        box.addActionListener(e -> {
            for (JPasswordField f : fields) f.setEchoChar(box.isSelected() ? (char) 0 : dots);
        });
        return box;
    }

    protected void finish() {
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }
}
