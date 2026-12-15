package view.components;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.*;

public class UISearchBar extends JPanel {

    // SEARCH COMPONENTS
    private final JTextField SearchField;
    private final UIButton SearchButton;
    private final UIButton ClearButton;

    // PLACEHOLDER
    private final String Placeholder;
    private boolean IsPlaceholderVisible;

    // CONSTRUCTOR
    public UISearchBar(String Placeholder) {

        this.Placeholder = Placeholder;

        setLayout(new BorderLayout(
                UITheme.SMALL_GAP, 0
        ));

        setBackground(UITheme.SURFACE);

        // SEARCH INPUT FIELD
        SearchField = new JTextField();

        SearchField.setFont(UITheme.BODY_FONT);
        SearchField.setForeground(UITheme.TEXT);
        SearchField.setBackground(UITheme.SURFACE);
        SearchField.setBorder(UITheme.createFieldBorder());

        SearchField.setPreferredSize(new Dimension(
                250, UITheme.FIELD_HEIGHT
        ));

        SearchField.getAccessibleContext()
                .setAccessibleName(Placeholder);

        showPlaceholder();

        // PLACEHOLDER FOCUS BEHAVIOR
        SearchField.addFocusListener(new FocusAdapter() {

            @Override
            public void focusGained(FocusEvent e) {

                if (IsPlaceholderVisible) {

                    SearchField.setText("");
                    SearchField.setForeground(UITheme.TEXT);

                    IsPlaceholderVisible = false;
                }
            }

            @Override
            public void focusLost(FocusEvent e) {

                if (SearchField.getText().trim().isEmpty()) {

                    showPlaceholder();
                }
            }
        });

        // CREATE REUSABLE BUTTONS
        SearchButton = new UIButton(
                "Search", UIButton.Type.PRIMARY
        );

        ClearButton = new UIButton(
                "Clear", UIButton.Type.NEUTRAL
        );

        // BUTTONS PANEL
        JPanel ButtonsPanel = new JPanel(
                new FlowLayout(
                        FlowLayout.RIGHT,
                        UITheme.SMALL_GAP, 0
                )
        );

        ButtonsPanel.setBackground(UITheme.SURFACE);

        ButtonsPanel.add(SearchButton);
        ButtonsPanel.add(ClearButton);

        // SEARCH USING ENTER KEY
        SearchField.addActionListener(e -> {

            SearchButton.doClick();
        });

        // CLEAR SEARCH FIELD
        ClearButton.addActionListener(e -> {

            clearSearch();
        });

        // ADD COMPONENTS
        add(SearchField, BorderLayout.CENTER);
        add(ButtonsPanel, BorderLayout.EAST);
    }

    // DISPLAY PLACEHOLDER TEXT
    private void showPlaceholder() {

        SearchField.setText(Placeholder);
        SearchField.setForeground(UITheme.MUTED);

        IsPlaceholderVisible = true;
    }

    // GET ENTERED SEARCH TEXT
    public String getSearchText() {

        if (IsPlaceholderVisible) {

            return "";
        }

        return SearchField.getText().trim();
    }

    // CLEAR SEARCH INPUT
    public void clearSearch() {

        if (SearchField.hasFocus()) {

            SearchField.setText("");
            SearchField.setForeground(UITheme.TEXT);

            IsPlaceholderVisible = false;

        } else {

            showPlaceholder();
        }
    }

    // ASSIGN SEARCH ACTION
    public void addSearchListener(ActionListener Listener) {

        SearchButton.addActionListener(Listener);
    }

    // ASSIGN ADDITIONAL CLEAR ACTION
    public void addClearListener(ActionListener Listener) {

        ClearButton.addActionListener(e -> {

            clearSearch();

            Listener.actionPerformed(e);
        });
    }
}