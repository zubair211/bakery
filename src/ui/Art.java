package ui;

import model.*;
import controller.*;
import java.awt.*;
import java.awt.geom.*;
import javax.swing.JComponent;

/** Draws the bakery pictures, so no image files are needed. */
public class Art extends JComponent {
    private static final Color OUTLINE = new Color(58, 34, 20);
    private static final Color CHERRY = new Color(201, 52, 79);

    private final String kind;
    private final boolean plate; // yellow round background

    public Art(String kind, boolean plate, int width, int height) {
        this.kind = kind;
        this.plate = plate;
        setPreferredSize(new Dimension(width, height));
    }

    /** Chooses a picture from the product's name and category. */
    public static String kindFor(Product p) {
        String text = (p.category + " " + p.name).toLowerCase();
        if (text.contains("cupcake")) return "cupcake";
        if (text.contains("donut") || text.contains("doughnut")) return "donut";
        if (text.contains("cookie") || text.contains("biscuit")) return "cookie";
        if (text.contains("cake")) return text.contains("choco") ? "chocolate" : "cream";
        if (text.contains("bread") || text.contains("loaf")) return "bread";
        return "roll";
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        double w = getWidth(), h = getHeight();
        if (plate) {
            double d = Math.min(w, h) - 14;
            double x = (w - d) / 2, y = (h - d) / 2;
            g.setColor(Theme.BUTTER);
            g.fill(new Ellipse2D.Double(x, y, d, d));
            g.setColor(Theme.BLUE);
            g.setStroke(new BasicStroke(4f));
            g.draw(new Ellipse2D.Double(x, y, d, d));
            g.draw(new Ellipse2D.Double(x + 10, y + 10, d - 20, d - 20));
            w = d * 0.78;
            h = d * 0.78;
            g.translate(x + (d - w) / 2, y + (d - h) / 2);
        }
        double scale = Math.min(w / 160, h / 130);
        g.translate((w - 160 * scale) / 2, (h - 130 * scale) / 2);
        g.scale(scale, scale);
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (kind) {
            case "bread": bread(g); break;
            case "chocolate": cake(g, new Color(107, 56, 34), new Color(138, 75, 44)); break;
            case "cream": cake(g, new Color(255, 241, 214), new Color(255, 250, 240)); break;
            case "cupcake": cupcake(g); break;
            case "donut": donut(g); break;
            case "cookie": cookie(g); break;
            default: roll(g);
        }
        g.dispose();
    }

    private static void shape(Graphics2D g, Shape s, Color fill) {
        g.setColor(fill);
        g.fill(s);
        g.setColor(OUTLINE);
        g.draw(s);
    }

    private static Ellipse2D circle(double x, double y, double r) {
        return new Ellipse2D.Double(x - r, y - r, r * 2, r * 2);
    }

    private static void bread(Graphics2D g) {
        Path2D p = new Path2D.Double();
        p.moveTo(18, 92);
        p.curveTo(18, 22, 142, 22, 142, 92);
        p.curveTo(142, 112, 18, 112, 18, 92);
        shape(g, p, new Color(196, 122, 53));
        g.draw(new QuadCurve2D.Double(52, 55, 68, 70, 64, 88));
        g.draw(new QuadCurve2D.Double(78, 48, 94, 68, 90, 92));
        g.draw(new QuadCurve2D.Double(105, 57, 119, 70, 115, 87));
    }

    private static void cake(Graphics2D g, Color side, Color top) {
        Path2D p = new Path2D.Double();
        p.moveTo(25, 52);
        p.lineTo(25, 90);
        p.curveTo(25, 108, 135, 108, 135, 90);
        p.lineTo(135, 52);
        shape(g, p, side);
        g.draw(new CubicCurve2D.Double(25, 70, 25, 88, 135, 88, 135, 70));
        shape(g, new Ellipse2D.Double(25, 36, 110, 32), top);
        shape(g, circle(62, 47, 7), CHERRY);
        shape(g, circle(94, 53, 7), CHERRY);
    }

    private static void cupcake(Graphics2D g) {
        Path2D base = new Path2D.Double();
        base.moveTo(48, 72);
        base.lineTo(112, 72);
        base.lineTo(102, 116);
        base.lineTo(58, 116);
        base.closePath();
        shape(g, base, new Color(125, 147, 224));
        g.draw(new Line2D.Double(68, 74, 71, 114));
        g.draw(new Line2D.Double(92, 74, 89, 114));
        Path2D icing = new Path2D.Double();
        icing.moveTo(42, 72);
        icing.curveTo(34, 52, 56, 44, 64, 48);
        icing.curveTo(62, 26, 98, 18, 100, 44);
        icing.curveTo(118, 40, 130, 58, 118, 72);
        icing.closePath();
        shape(g, icing, new Color(244, 169, 184));
        shape(g, circle(82, 26, 7), CHERRY);
    }

    private static void donut(Graphics2D g) {
        Area ring = new Area(circle(80, 65, 48));
        ring.subtract(new Area(circle(80, 65, 15)));
        shape(g, ring, new Color(91, 46, 28));
        g.setColor(Theme.BUTTER);
        g.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int[][] sprinkles = {{52, 43, 60, 47}, {95, 35, 99, 43}, {110, 69, 119, 69}, {60, 95, 67, 90}, {100, 92, 106, 98}, {42, 70, 50, 68}};
        for (int[] s : sprinkles) g.drawLine(s[0], s[1], s[2], s[3]);
    }

    private static void cookie(Graphics2D g) {
        shape(g, circle(80, 65, 48), new Color(217, 156, 88));
        g.setColor(new Color(74, 38, 22));
        int[][] chips = {{62, 45, 8}, {99, 52, 7}, {72, 78, 9}, {104, 85, 6}, {48, 70, 5}};
        for (int[] c : chips) g.fill(circle(c[0], c[1], c[2]));
    }

    private static void roll(Graphics2D g) {
        shape(g, circle(80, 65, 48), new Color(217, 148, 74));
        for (int r = 12; r <= 36; r += 12) g.draw(new Arc2D.Double(80 - r, 65 - r, r * 2, r * 2, r * 5, 290, Arc2D.OPEN));
    }
}
