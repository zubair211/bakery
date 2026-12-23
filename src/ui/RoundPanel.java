package ui;

import model.*;
import controller.*;
import java.awt.*;
import javax.swing.*;

/** A panel with rounded corners, used for cards and form boxes. */
public class RoundPanel extends JPanel {
    private Color fill;
    private Color edge = Theme.LINE;
    private float thickness = 1f;

    public RoundPanel(LayoutManager layout, Color fill) {
        super(layout);
        this.fill = fill;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
    }

    public void setEdge(Color color, float width) {
        edge = color;
        thickness = width;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int inset = (int) Math.ceil(thickness / 2);
        int w = getWidth() - 2 * inset - 1, h = getHeight() - 2 * inset - 1;
        g2.setColor(fill);
        g2.fillRoundRect(inset, inset, w, h, 22, 22);
        g2.setColor(edge);
        g2.setStroke(new BasicStroke(thickness));
        g2.drawRoundRect(inset, inset, w, h, 22, 22);
        g2.dispose();
        super.paintComponent(g);
    }
}
