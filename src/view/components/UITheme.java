package view.components;

import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.border.Border;

public final class UITheme {

    // APPLICATION COLORS
    public static final Color NAVY = new Color(25, 45, 75);
    public static final Color PRIMARY = new Color(48, 105, 170);
    public static final Color BACKGROUND = new Color(245, 247, 250);
    public static final Color SURFACE = Color.WHITE;

    // TEXT COLORS
    public static final Color TEXT = new Color(35, 50, 75);
    public static final Color MUTED = new Color(120, 130, 145);

    // STATUS COLORS
    public static final Color SUCCESS = new Color(55, 165, 120);
    public static final Color WARNING = new Color(235, 165, 55);
    public static final Color ERROR = new Color(199, 70, 70);

    // COMPONENT COLORS
    public static final Color BORDER = new Color(230, 233, 238);
    public static final Color TABLE_HEADER = new Color(237, 241, 247);

    // FONTS
    public static final Font TITLE_FONT =
            new Font("SansSerif", Font.BOLD, 24);

    public static final Font LABEL_FONT =
            new Font("SansSerif", Font.BOLD, 13);

    public static final Font BODY_FONT =
            new Font("SansSerif", Font.PLAIN, 13);

    public static final Font BUTTON_FONT =
            new Font("SansSerif", Font.BOLD, 13);

    // COMPONENT DIMENSIONS
    public static final int FIELD_HEIGHT = 36;
    public static final int BUTTON_HEIGHT = 36;
    public static final int TABLE_ROW_HEIGHT = 38;

    // COMPONENT SPACING
    public static final int SMALL_GAP = 8;
    public static final int MEDIUM_GAP = 12;
    public static final int LARGE_GAP = 20;

    // PREVENT OBJECT INSTANTIATION
    private UITheme() {
    }

    // REUSABLE COMPONENT BORDER
    public static Border createFieldBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        );
    }

    // REUSABLE PANEL PADDING
    public static Border createPadding(int padding) {
        return BorderFactory.createEmptyBorder(
                padding, padding, padding, padding
        );
    }
}