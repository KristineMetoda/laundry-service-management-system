package view.components;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import javax.swing.*;

public final class UIDialog {

    // PREVENT OBJECT INSTANTIATION
    private UIDialog() {
    }

    // DISPLAY SUCCESS MESSAGE
    public static void showSuccess(
            Component Parent, String Message) {

        showDialog(
                Parent,
                "Success",
                Message,
                "OptionPane.informationIcon",
                false
        );
    }

    // DISPLAY INFORMATION MESSAGE
    public static void showInformation(
            Component Parent, String Message) {

        showDialog(
                Parent,
                "Information",
                Message,
                "OptionPane.informationIcon",
                false
        );
    }

    // DISPLAY WARNING MESSAGE
    public static void showWarning(
            Component Parent, String Message) {

        showDialog(
                Parent,
                "Warning",
                Message,
                "OptionPane.warningIcon",
                false
        );
    }

    // DISPLAY ERROR MESSAGE
    public static void showError(
            Component Parent, String Message) {

        showDialog(
                Parent,
                "Error",
                Message,
                "OptionPane.errorIcon",
                false
        );
    }

    // DISPLAY CONFIRMATION MESSAGE
    public static boolean showConfirmation(
            Component Parent,
            String Title,
            String Message) {

        return showDialog(
                Parent,
                Title,
                Message,
                "OptionPane.questionIcon",
                true
        );
    }

    // CREATE REUSABLE DIALOG WINDOW
    private static boolean showDialog(
            Component Parent,
            String Title,
            String Message,
            String IconName,
            boolean IsConfirmation) {

        // GET PARENT WINDOW
        Window Owner = Parent == null
                ? null
                : Parent instanceof Window
                    ? (Window) Parent
                    : SwingUtilities.getWindowAncestor(Parent);

        // CREATE MODAL DIALOG
        JDialog DialogWindow = new JDialog(
                Owner,
                Title,
                Dialog.ModalityType.APPLICATION_MODAL
        );

        DialogWindow.setDefaultCloseOperation(
                JDialog.DISPOSE_ON_CLOSE
        );

        DialogWindow.setResizable(false);

        // STORE CONFIRMATION RESULT
        final boolean[] IsConfirmed = {false};

        // MAIN PANEL
        JPanel MainPanel = new JPanel(
                new BorderLayout(
                        0, UITheme.LARGE_GAP
                )
        );

        MainPanel.setBackground(UITheme.SURFACE);

        MainPanel.setBorder(
                UITheme.createPadding(UITheme.LARGE_GAP)
        );

        // MESSAGE PANEL
        JPanel MessagePanel = new JPanel(
                new BorderLayout(
                        UITheme.MEDIUM_GAP, 0
                )
        );

        MessagePanel.setBackground(UITheme.SURFACE);

        // DIALOG ICON
        JLabel IconLabel = new JLabel(
                UIManager.getIcon(IconName)
        );

        IconLabel.setVerticalAlignment(
                SwingConstants.TOP
        );

        // DIALOG MESSAGE
        JTextArea MessageArea = new JTextArea(Message);

        MessageArea.setFont(UITheme.BODY_FONT);
        MessageArea.setForeground(UITheme.TEXT);
        MessageArea.setBackground(UITheme.SURFACE);

        MessageArea.setEditable(false);
        MessageArea.setLineWrap(true);
        MessageArea.setWrapStyleWord(true);
        MessageArea.setColumns(28);

        JScrollPane MessageScrollPane =
                new JScrollPane(MessageArea);

        MessageScrollPane.setBorder(
                BorderFactory.createEmptyBorder()
        );

        MessageScrollPane.setPreferredSize(
                new Dimension(280, 85)
        );

        MessagePanel.add(
                IconLabel, BorderLayout.WEST
        );

        MessagePanel.add(
                MessageScrollPane, BorderLayout.CENTER
        );

        // ACTION BUTTONS PANEL
        JPanel ButtonsPanel = new JPanel(
                new FlowLayout(
                        FlowLayout.RIGHT,
                        UITheme.SMALL_GAP, 0
                )
        );

        ButtonsPanel.setBackground(UITheme.SURFACE);

        // CREATE CONFIRMATION BUTTONS
        if (IsConfirmation) {

            UIButton CancelButton = new UIButton(
                    "Cancel", UIButton.Type.NEUTRAL
            );

            UIButton ConfirmButton = new UIButton(
                    "Confirm", UIButton.Type.PRIMARY
            );

            CancelButton.addActionListener(e -> {

                DialogWindow.dispose();
            });

            ConfirmButton.addActionListener(e -> {

                IsConfirmed[0] = true;

                DialogWindow.dispose();
            });

            ButtonsPanel.add(CancelButton);
            ButtonsPanel.add(ConfirmButton);

            DialogWindow.getRootPane()
                    .setDefaultButton(CancelButton);

        } else {

            // CREATE NOTIFICATION BUTTON
            UIButton OKButton = new UIButton(
                    "OK", UIButton.Type.PRIMARY
            );

            OKButton.addActionListener(e -> {

                DialogWindow.dispose();
            });

            ButtonsPanel.add(OKButton);

            DialogWindow.getRootPane()
                    .setDefaultButton(OKButton);
        }

        // CLOSE DIALOG USING ESCAPE KEY
        DialogWindow.getRootPane().registerKeyboardAction(
                e -> DialogWindow.dispose(),
                KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        // ADD COMPONENTS
        MainPanel.add(
                MessagePanel, BorderLayout.CENTER
        );

        MainPanel.add(
                ButtonsPanel, BorderLayout.SOUTH
        );

        // DISPLAY DIALOG WINDOW
        DialogWindow.setContentPane(MainPanel);

        DialogWindow.pack();

        DialogWindow.setLocationRelativeTo(Parent);

        DialogWindow.setVisible(true);

        return IsConfirmed[0];
    }
}