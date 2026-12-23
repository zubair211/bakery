package ui;

import model.*;
import controller.*;
import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import javax.swing.JButton;

/** Colours and fonts for the whole application. Change them here. */
public class Theme {
    public static final Color BLUE = new Color(36, 69, 184);
    public static final Color BUTTER = new Color(255, 211, 90);
    public static final Color BACKGROUND = new Color(245, 247, 255);
    public static final Color CARD = Color.WHITE;
    public static final Color TILE = new Color(223, 230, 255);
    public static final Color LINE = new Color(213, 218, 240);
    public static final Color INK = new Color(22, 28, 66);
    public static final Color MUTED = new Color(84, 89, 122);
    public static final Color GREEN = new Color(22, 104, 63);
    public static final Color RED = new Color(168, 24, 47);

    private static final String FAMILY = Arrays.asList(
        GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()).contains("Segoe UI")
        ? "Segoe UI" : Font.SANS_SERIF;

    public static Font font(int style, int size) { return new Font(FAMILY, style, size); }
    public static Font title() { return font(Font.BOLD, 40); }
    public static Font heading() { return font(Font.BOLD, 24); }
    public static Font bold() { return font(Font.BOLD, 14); }
    public static Font normal() { return font(Font.PLAIN, 14); }
    public static Font small() { return font(Font.PLAIN, 12); }

    /** Blue button. */
    public static JButton button(String text) { return new RoundButton(text, BLUE, Color.WHITE, BLUE); }
    /** Yellow button. */
    public static JButton yellowButton(String text) { return new RoundButton(text, BUTTER, INK, BUTTER); }
    /** White button with a border. */
    public static JButton outlineButton(String text) { return new RoundButton(text, CARD, INK, LINE); }
    /** Button for removing things. */
    public static JButton dangerButton(String text) { return new RoundButton(text, CARD, RED, RED); }
}
