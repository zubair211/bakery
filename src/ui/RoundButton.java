package ui;

import model.*;
import controller.*;
import java.awt.*;
import javax.swing.*;

/** A pill shaped button. */
public class RoundButton extends JButton {
    private final Color fill;
    private final Color edge;

    public RoundButton(String text, Color fill, Color textColor, Color edge) {
        super(text);
        this.fill = fill;
        this.edge = edge;
        setFont(Theme.bold());
        setForeground(textColor);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth() - 3, h = getHeight() - 3;
        Color color = fill;
        if (getModel().isPressed()) color = mix(fill, Color.BLACK, 0.18f);
        else if (getModel().isRollover()) color = mix(fill, fill.equals(Color.WHITE) ? Theme.BLUE : Color.WHITE, 0.14f);
        g2.setColor(color);
        g2.fillRoundRect(1, 1, w, h, h, h);
        g2.setStroke(new BasicStroke(isFocusOwner() ? 3f : 1.5f));
        g2.setColor(isFocusOwner() ? Theme.INK : edge);
        g2.drawRoundRect(1, 1, w, h, h, h);
        g2.dispose();
        super.paintComponent(g);
    }

    private static Color mix(Color a, Color b, float amount) {
        return new Color(
            Math.round(a.getRed() + (b.getRed() - a.getRed()) * amount),
            Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * amount),
            Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * amount));
    }
}
