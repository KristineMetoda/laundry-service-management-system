package view.components;

import java.awt.*;
import javax.swing.*;

public class UIButton extends JButton {

    // BUTTON TYPES
    public enum Type {
        PRIMARY,
        SECONDARY,
        DANGER,
        NEUTRAL
    }

    // BUTTON COLORS
    private final Color NormalColor;
    private final Color HoverColor;
    private final Color PressedColor;
    private final Color TextColor;

    // CONSTRUCTOR
    public UIButton(String Text, Type ButtonType) {

        super(Text);

        // ASSIGN BUTTON COLORS
        switch (ButtonType) {

            case PRIMARY:
                NormalColor = UITheme.PRIMARY;
                TextColor = Color.WHITE;
                break;

            case SECONDARY:
                NormalColor = UITheme.TABLE_HEADER;
                TextColor = UITheme.PRIMARY;
                break;

            case DANGER:
                NormalColor = UITheme.ERROR;
                TextColor = Color.WHITE;
                break;

            default:
                NormalColor = UITheme.BORDER;
                TextColor = UITheme.TEXT;
                break;
        }

        // INTERACTION COLORS
        HoverColor = NormalColor.darker();
        PressedColor = HoverColor.darker();

        // BUTTON APPEARANCE
        setFont(UITheme.BUTTON_FONT);
        setForeground(TextColor);
        setBackground(NormalColor);

        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setRolloverEnabled(true);

        setBorder(
                BorderFactory.createEmptyBorder(
                        8, 14, 8, 14
                )
        );

        setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        // BUTTON DIMENSIONS
        Dimension Size = getPreferredSize();

        setPreferredSize(
                new Dimension(
                        Math.max(90, Size.width),
                        UITheme.BUTTON_HEIGHT
                )
        );

        // UPDATE BUTTON STATE
        getModel().addChangeListener(e -> repaint());

        // ENABLED AND DISABLED APPEARANCE
        addPropertyChangeListener("enabled", e -> {

            setForeground(
                    isEnabled()
                            ? TextColor
                            : UITheme.MUTED
            );

            setCursor(
                    isEnabled()
                            ? Cursor.getPredefinedCursor(
                                    Cursor.HAND_CURSOR
                            )
                            : Cursor.getDefaultCursor()
            );

            repaint();
        });
    }

    // CUSTOM BUTTON RENDERING
    @Override
    protected void paintComponent(Graphics g) {

        Graphics2D Canvas = (Graphics2D) g.create();

        Canvas.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        // DETERMINE CURRENT BUTTON COLOR
        Color CurrentColor;

        if (!isEnabled()) {

            CurrentColor = UITheme.BORDER;

        } else if (getModel().isPressed()
                && getModel().isArmed()) {

            CurrentColor = PressedColor;

        } else if (getModel().isRollover()) {

            CurrentColor = HoverColor;

        } else {

            CurrentColor = NormalColor;
        }

        // DRAW ROUNDED BUTTON BACKGROUND
        Canvas.setColor(CurrentColor);

        Canvas.fillRoundRect(
                0,
                0,
                getWidth(),
                getHeight(),
                10,
                10
        );

        Canvas.dispose();

        // DRAW BUTTON TEXT
        super.paintComponent(g);

        // DRAW KEYBOARD FOCUS INDICATOR
        if (isFocusOwner() && isEnabled()) {

            Graphics2D Focus = (Graphics2D) g.create();

            Focus.setColor(TextColor);

            Focus.drawRoundRect(
                    3,
                    3,
                    Math.max(0, getWidth() - 7),
                    Math.max(0, getHeight() - 7),
                    8,
                    8
            );

            Focus.dispose();
        }
    }
}