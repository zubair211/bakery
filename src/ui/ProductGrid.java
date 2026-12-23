package ui;

import model.*;
import controller.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

/** Product cards in a grid. The number of columns follows the window width. Click a card to select it. */
public class ProductGrid extends JPanel implements Scrollable {
    private static final int CARD_WIDTH = 190, CARD_HEIGHT = 200, GAP = 14;
    private final boolean selectable;
    private int selected = -1;
    private Runnable onSelect = () -> { };

    public ProductGrid(boolean selectable) {
        this.selectable = selectable;
        setLayout(null);
        setBackground(Theme.BACKGROUND);
        refresh();
    }

    public int getSelectedIndex() { return selected; }
    public void setOnSelect(Runnable action) { onSelect = action; }

    /** Draws the cards again after products change. */
    public void refresh() {
        removeAll();
        selected = -1;
        try {
            java.util.List<Product> list = ProductController.getAll();
            for (int i = 0; i < list.size(); i++) add(card(list.get(i), i));
        } catch (RuntimeException ex) {
            UI.info(this, ex.getMessage());
        }
        revalidate();
        repaint();
    }

    public void select(int index) {
        selected = index;
        for (int i = 0; i < getComponentCount(); i++)
            ((RoundPanel) getComponent(i)).setEdge(i == index ? Theme.BLUE : Theme.LINE, i == index ? 4f : 1f);
        onSelect.run();
    }

    private JComponent card(Product p, int index) {
        final RoundPanel card = new RoundPanel(new BorderLayout(0, 6), Theme.CARD);
        card.setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));
        RoundPanel picture = new RoundPanel(new BorderLayout(), Theme.TILE);
        picture.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        picture.setEdge(Theme.TILE, 1f);
        picture.add(new Art(Art.kindFor(p), false, 120, 90));
        card.add(picture, BorderLayout.CENTER);
        JPanel words = new JPanel(new GridLayout(0, 1));
        words.setOpaque(false);
        words.add(UI.label(p.name, Theme.font(Font.BOLD, 15), Theme.INK));
        words.add(UI.label(p.category, Theme.small(), Theme.MUTED));
        words.add(UI.label("Rs. " + p.price, Theme.font(Font.BOLD, 17), Theme.BLUE));
        card.add(words, BorderLayout.SOUTH);
        card.setToolTipText(p.toString());
        if (selectable) {
            card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            card.setFocusable(true);
            card.addMouseListener(new MouseAdapter() {
                @Override public void mousePressed(MouseEvent e) { card.requestFocusInWindow(); select(index); }
            });
            card.addKeyListener(new KeyAdapter() {
                @Override public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_SPACE || e.getKeyCode() == KeyEvent.VK_ENTER) select(index);
                }
            });
        }
        return card;
    }

    private int columns(int width) { return Math.max(1, (width + GAP) / (CARD_WIDTH + GAP)); }

    @Override
    public void doLayout() {
        int cols = columns(getWidth());
        int w = (getWidth() - GAP * (cols - 1) - 2) / cols;
        for (int i = 0; i < getComponentCount(); i++)
            getComponent(i).setBounds((i % cols) * (w + GAP), (i / cols) * (CARD_HEIGHT + GAP), w, CARD_HEIGHT);
    }

    @Override
    public Dimension getPreferredSize() {
        int width = getWidth() > 0 ? getWidth() : 3 * (CARD_WIDTH + GAP);
        int rows = (getComponentCount() + columns(width) - 1) / columns(width);
        return new Dimension(CARD_WIDTH, rows * (CARD_HEIGHT + GAP));
    }

    @Override
    public void setBounds(int x, int y, int width, int height) {
        boolean changed = width != getWidth();
        super.setBounds(x, y, width, height);
        if (changed) revalidate(); // a new width may need a different height
    }

    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 16; }
    @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return r.height; }
    @Override public boolean getScrollableTracksViewportWidth() { return true; }
    @Override public boolean getScrollableTracksViewportHeight() { return false; }
}
