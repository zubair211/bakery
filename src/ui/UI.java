package ui;

import model.*;
import controller.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;

/** Shared screen parts: header, text fields, status labels and popups. */
public class UI {
    public static JLabel label(String value) { return label(value, Theme.normal(), Theme.INK); }

    public static JLabel label(String value, Font font, Color color) {
        JLabel l = new JLabel(value);
        l.putClientProperty("html.disable", Boolean.TRUE); // typed text is always shown as plain text
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    /** Blue top bar with the shop name, buttons on the right and a striped awning below. */
    public static JPanel header(String title, JButton... buttons) {
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setBackground(Theme.BLUE);
        bar.setBorder(new EmptyBorder(12, 24, 10, 20));
        bar.add(label(title, Theme.font(Font.BOLD, 22), Color.WHITE), BorderLayout.WEST);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        right.setOpaque(false);
        for (JButton b : buttons) right.add(b);
        bar.add(right, BorderLayout.EAST);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(bar, BorderLayout.CENTER);
        header.add(awning(), BorderLayout.SOUTH);
        return header;
    }

    public static JComponent awning() {
        JComponent awning = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                for (int x = 0, n = 0; x < getWidth(); x += 36, n++) {
                    g2.setColor(n % 2 == 0 ? Theme.BLUE : Theme.BUTTER);
                    g2.fillArc(x, -18, 36, 36, 180, 180);
                }
                g2.dispose();
            }
        };
        awning.setPreferredSize(new Dimension(10, 20));
        return awning;
    }

    /** Gives a text field the rounded look. */
    public static <T extends JTextField> T style(T field) {
        field.setFont(Theme.normal());
        field.setForeground(Theme.INK);
        field.setBorder(new FieldBorder());
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) { field.repaint(); }
            @Override public void focusLost(java.awt.event.FocusEvent e) { field.repaint(); }
        });
        return field;
    }

    private static class FieldBorder extends AbstractBorder {
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(c.isFocusOwner() ? Theme.BLUE : Theme.LINE);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(x + 1, y + 1, w - 3, h - 3, 12, 12);
            g2.dispose();
        }
        @Override public Insets getBorderInsets(Component c) { return new Insets(8, 10, 8, 10); }
        @Override public Insets getBorderInsets(Component c, Insets i) { i.set(8, 10, 8, 10); return i; }
    }

    /** A column where every part uses the full width. */
    public static void addRow(JPanel column, JComponent part, int spaceAbove) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(spaceAbove, 0, 0, 0);
        column.add(part, c);
    }

    public static JScrollPane scroll(Component content) {
        JScrollPane pane = new JScrollPane(content, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        pane.setBorder(BorderFactory.createEmptyBorder());
        pane.setOpaque(false);
        pane.getViewport().setBackground(Theme.BACKGROUND);
        pane.getVerticalScrollBar().setUnitIncrement(16);
        return pane;
    }

    /* ---------- popups ---------- */

    public static void info(Component parent, String message) {
        JButton ok = Theme.button("OK");
        popup(parent, "Sweet Crumbs", text(message), ok);
    }

    /** Asks for one line of text. Returns null if the person cancels. */
    public static String ask(Component parent, String question) {
        JTextField field = style(new JTextField(24));
        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setOpaque(false);
        body.add(text(question), BorderLayout.NORTH);
        body.add(field, BorderLayout.CENTER);
        return popup(parent, "Sweet Crumbs", body, Theme.button("OK"), Theme.outlineButton("Cancel")) ? field.getText() : null;
    }

    /** Shows a small form. Returns true if the person presses the first button. */
    public static boolean form(Component parent, String title, JComponent body, String okText) {
        return popup(parent, title, body, Theme.button(okText), Theme.outlineButton("Cancel"));
    }

    private static JComponent text(String message) {
        JTextArea area = new JTextArea(message);
        area.setEditable(false);
        area.setFocusable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(Theme.normal());
        area.setForeground(Theme.INK);
        area.setBackground(Theme.CARD);
        area.setColumns(34);
        area.setSize(new Dimension(360, Short.MAX_VALUE)); // lets the area work out its wrapped height
        if (area.getPreferredSize().height <= 260) return area;
        JScrollPane pane = scroll(area);
        pane.getViewport().setBackground(Theme.CARD);
        pane.setPreferredSize(new Dimension(400, 260));
        return pane;
    }

    private static boolean popup(Component parent, String title, JComponent body, JButton... buttons) {
        Window owner = parent instanceof Window ? (Window) parent : SwingUtilities.getWindowAncestor(parent);
        final JDialog dialog = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        final boolean[] accepted = {false};
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setBackground(Theme.CARD);
        page.setBorder(new EmptyBorder(0, 0, 14, 0));
        page.add(awning(), BorderLayout.NORTH);
        JPanel middle = new JPanel(new BorderLayout());
        middle.setOpaque(false);
        middle.setBorder(new EmptyBorder(0, 24, 0, 24));
        middle.add(body);
        page.add(middle, BorderLayout.CENTER);
        JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        row.setOpaque(false);
        for (int i = 0; i < buttons.length; i++) {
            final boolean first = i == 0;
            buttons[i].addActionListener(e -> { accepted[0] = first; dialog.dispose(); });
            row.add(buttons[i]);
        }
        page.add(row, BorderLayout.SOUTH);
        dialog.setContentPane(page);
        dialog.getRootPane().setDefaultButton(buttons[0]);
        dialog.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "close");
        dialog.getRootPane().getActionMap().put("close", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { dialog.dispose(); }
        });
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true); // waits here until the popup is closed
        return accepted[0];
    }
}
