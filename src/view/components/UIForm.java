package view.components;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.*;

public class UIForm extends JPanel {

    // FORM COMPONENTS
    private final JPanel FieldsPanel;
    private final JPanel ButtonsPanel;

    // CONSTRUCTOR
    public UIForm(String Title) {

        setLayout(new BorderLayout(
                0, UITheme.LARGE_GAP
        ));

        setBackground(UITheme.SURFACE);
        setBorder(UITheme.createPadding(
                UITheme.LARGE_GAP
        ));

        // FORM TITLE
        JLabel TitleLabel = new JLabel(Title);

        TitleLabel.setFont(UITheme.TITLE_FONT);
        TitleLabel.setForeground(UITheme.TEXT);

        add(TitleLabel, BorderLayout.NORTH);

        // INPUT FIELDS PANEL
        FieldsPanel = new JPanel();

        FieldsPanel.setLayout(new BoxLayout(
                FieldsPanel, BoxLayout.Y_AXIS
        ));

        FieldsPanel.setBackground(UITheme.SURFACE);

        add(FieldsPanel, BorderLayout.CENTER);

        // ACTION BUTTONS PANEL
        ButtonsPanel = new JPanel(new FlowLayout(
                FlowLayout.RIGHT,
                UITheme.SMALL_GAP, 0
        ));

        ButtonsPanel.setBackground(UITheme.SURFACE);

        add(ButtonsPanel, BorderLayout.SOUTH);
    }

    // ADD LABELED INPUT COMPONENT
    private void addField(String Label, JComponent Input) {

        JPanel FieldPanel = new JPanel(
                new BorderLayout(0, UITheme.SMALL_GAP)
        );

        FieldPanel.setBackground(UITheme.SURFACE);
        FieldPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel FieldLabel = new JLabel(Label);

        FieldLabel.setFont(UITheme.LABEL_FONT);
        FieldLabel.setForeground(UITheme.TEXT);
        FieldLabel.setLabelFor(Input);

        FieldPanel.add(FieldLabel, BorderLayout.NORTH);
        FieldPanel.add(Input, BorderLayout.CENTER);

        FieldPanel.setMaximumSize(new Dimension(
                Integer.MAX_VALUE,
                FieldPanel.getPreferredSize().height
        ));

        FieldsPanel.add(FieldPanel);

        FieldsPanel.add(Box.createVerticalStrut(
                UITheme.MEDIUM_GAP
        ));

        revalidate();
        repaint();
    }

    // ADD TEXT FIELD
    public JTextField addTextField(String Label) {

        JTextField TextField = new JTextField();

        TextField.setFont(UITheme.BODY_FONT);
        TextField.setForeground(UITheme.TEXT);
        TextField.setBackground(UITheme.SURFACE);
        TextField.setBorder(UITheme.createFieldBorder());

        TextField.setPreferredSize(new Dimension(
                250, UITheme.FIELD_HEIGHT
        ));

        addField(Label, TextField);

        return TextField;
    }

    // ADD COMBO BOX
    public JComboBox<String> addComboBox(
            String Label, String[] Options) {

        JComboBox<String> ComboBox =
                new JComboBox<>(Options);

        ComboBox.setFont(UITheme.BODY_FONT);
        ComboBox.setForeground(UITheme.TEXT);
        ComboBox.setBackground(UITheme.SURFACE);

        ComboBox.setPreferredSize(new Dimension(
                250, UITheme.FIELD_HEIGHT
        ));

        addField(Label, ComboBox);

        return ComboBox;
    }

    // ADD TEXT AREA
    public JTextArea addTextArea(String Label, int Rows) {

        JTextArea TextArea = new JTextArea(Rows, 20);

        TextArea.setFont(UITheme.BODY_FONT);
        TextArea.setForeground(UITheme.TEXT);
        TextArea.setBackground(UITheme.SURFACE);

        TextArea.setLineWrap(true);
        TextArea.setWrapStyleWord(true);

        TextArea.setBorder(
                UITheme.createPadding(UITheme.SMALL_GAP)
        );

        JScrollPane ScrollPane = new JScrollPane(TextArea);

        ScrollPane.setBorder(
                BorderFactory.createLineBorder(UITheme.BORDER)
        );

        addField(Label, ScrollPane);

        return TextArea;
    }

    // ADD ACTION BUTTON
    public void addButton(UIButton Button) {

        ButtonsPanel.add(Button);

        revalidate();
        repaint();
    }

    // CLEAR ALL INPUT FIELDS
    public void clearFields() {

        clearComponents(FieldsPanel);
    }

    // CLEAR NESTED INPUT COMPONENTS
    private void clearComponents(java.awt.Container Container) {

        for (Component Current : Container.getComponents()) {

            if (Current instanceof JTextField) {

                ((JTextField) Current).setText("");

            } else if (Current instanceof JTextArea) {

                ((JTextArea) Current).setText("");

            } else if (Current instanceof JComboBox<?>) {

                JComboBox<?> ComboBox =
                        (JComboBox<?>) Current;

                if (ComboBox.getItemCount() > 0) {
                    ComboBox.setSelectedIndex(0);
                }

            } else if (Current instanceof java.awt.Container) {

                clearComponents(
                        (java.awt.Container) Current
                );
            }
        }
    }
}