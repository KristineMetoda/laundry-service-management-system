package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.*;
import view.components.*;

public class PlaceholderPanel extends JPanel {

    // SCREEN INFORMATION
    private final String ScreenName;

    // CONSTRUCTOR
    public PlaceholderPanel(
            String ScreenName,
            String Description,
            Runnable ReturnAction) {

        this.ScreenName = ScreenName;

        setLayout(new BorderLayout(
                0, UITheme.LARGE_GAP
        ));

        setBackground(UITheme.BACKGROUND);
        setBorder(UITheme.createPadding(25));

        // ADD SCREEN COMPONENTS
        add(
                createHeader(Description, ReturnAction),
                BorderLayout.NORTH
        );

        add(
                createContent(),
                BorderLayout.CENTER
        );
    }

    // CREATE SCREEN HEADER
    private JPanel createHeader(
            String Description,
            Runnable ReturnAction) {

        JPanel HeaderPanel = new JPanel(
                new BorderLayout(UITheme.MEDIUM_GAP, 0)
        );

        HeaderPanel.setBackground(UITheme.BACKGROUND);

        // SCREEN INFORMATION PANEL
        JPanel InformationPanel = new JPanel(
                new GridLayout(2, 1, 0, UITheme.SMALL_GAP)
        );

        InformationPanel.setBackground(UITheme.BACKGROUND);

        JLabel TitleLabel = new JLabel(ScreenName);

        TitleLabel.setFont(UITheme.TITLE_FONT);
        TitleLabel.setForeground(UITheme.TEXT);

        JLabel DescriptionLabel = new JLabel(Description);

        DescriptionLabel.setFont(UITheme.BODY_FONT);
        DescriptionLabel.setForeground(UITheme.MUTED);

        InformationPanel.add(TitleLabel);
        InformationPanel.add(DescriptionLabel);

        // RETURN TO DASHBOARD BUTTON
        UIButton BackButton = new UIButton(
                "Back to Dashboard",
                UIButton.Type.SECONDARY
        );

        BackButton.addActionListener(e -> {

            ReturnAction.run();
        });

        JPanel ButtonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 0, 0)
        );

        ButtonPanel.setBackground(UITheme.BACKGROUND);
        ButtonPanel.add(BackButton);

        HeaderPanel.add(
                InformationPanel, BorderLayout.CENTER
        );

        HeaderPanel.add(
                ButtonPanel, BorderLayout.EAST
        );

        return HeaderPanel;
    }

    // CREATE SCREEN CONTENT
    private JPanel createContent() {

        JPanel ContentPanel = new JPanel(
                new GridLayout(1, 2, UITheme.LARGE_GAP, 0)
        );

        ContentPanel.setBackground(UITheme.BACKGROUND);

        ContentPanel.add(createFormPanel());
        ContentPanel.add(createRecordsPanel());

        return ContentPanel;
    }

    // CREATE INTERACTIVE DEMONSTRATION FORM
    private JPanel createFormPanel() {

        UIForm Form = new UIForm("Module Preview");

        // TEMPORARY INPUT FIELDS
        JTextField ReferenceField =
                Form.addTextField("Reference");

        JTextArea DetailsField =
                Form.addTextArea("Details", 4);

        // FORM BUTTONS
        UIButton ClearButton = new UIButton(
                "Clear", UIButton.Type.NEUTRAL
        );

        UIButton SubmitButton = new UIButton(
                "Submit", UIButton.Type.PRIMARY
        );

        Form.addButton(ClearButton);
        Form.addButton(SubmitButton);

        // CLEAR FORM ACTION
        ClearButton.addActionListener(e -> {

            Form.clearFields();

            ReferenceField.requestFocusInWindow();
        });

        // SUBMIT FORM ACTION
        SubmitButton.addActionListener(e -> {

            String Reference =
                    ReferenceField.getText().trim();

            String Details =
                    DetailsField.getText().trim();

            // VALIDATE INPUT
            if (Reference.isEmpty() ||
                    Details.isEmpty()) {

                UIDialog.showError(
                        this,
                        "Please complete all required fields."
                );

                return;
            }

            // DISPLAY DEMONSTRATION FEEDBACK
            UIDialog.showSuccess(
                    this,
                    "Form interaction completed successfully. "
                    + "No actual records were saved because "
                    + "this module is still under development."
            );

            Form.clearFields();

            ReferenceField.requestFocusInWindow();
        });

        // SUBMIT USING ENTER KEY
        ReferenceField.addActionListener(e -> {

            SubmitButton.doClick();
        });

        return Form;
    }

    // CREATE INTERACTIVE RECORDS PANEL
    private JPanel createRecordsPanel() {

        JPanel RecordsPanel = new JPanel(
                new BorderLayout(0, UITheme.MEDIUM_GAP)
        );

        RecordsPanel.setBackground(UITheme.SURFACE);

        RecordsPanel.setBorder(
                UITheme.createPadding(UITheme.LARGE_GAP)
        );

        // RECORDS TITLE
        JLabel TitleLabel = new JLabel("Module Records");

        TitleLabel.setFont(UITheme.TITLE_FONT);
        TitleLabel.setForeground(UITheme.TEXT);

        // SEARCH COMPONENT
        UISearchBar SearchBar = new UISearchBar(
                "Search records..."
        );

        // RECORDS TABLE
        UITable RecordsTable = new UITable(
                getTableColumns()
        );

        // SEARCH ACTION
        SearchBar.addSearchListener(e -> {

            String Keyword = SearchBar.getSearchText();

            if (Keyword.isEmpty()) {

                UIDialog.showWarning(
                        this,
                        "Please enter a search keyword."
                );

                return;
            }

            UIDialog.showInformation(
                    this,
                    "Search interaction completed. "
                    + "Actual records will be available "
                    + "after module integration."
            );
        });

        // CLEAR SEARCH ACTION
        SearchBar.addClearListener(e -> {

            RecordsTable.clearSelection();
        });

        // RECORDS HEADER
        JPanel HeaderPanel = new JPanel(
                new BorderLayout(0, UITheme.MEDIUM_GAP)
        );

        HeaderPanel.setBackground(UITheme.SURFACE);

        HeaderPanel.add(
                TitleLabel, BorderLayout.NORTH
        );

        HeaderPanel.add(
                SearchBar, BorderLayout.CENTER
        );

        // MODULE STATUS
        JLabel StatusLabel = new JLabel(
                "Module under development - Preview only"
        );

        StatusLabel.setFont(UITheme.BODY_FONT);
        StatusLabel.setForeground(UITheme.MUTED);

        // ADD RECORDS COMPONENTS
        RecordsPanel.add(
                HeaderPanel, BorderLayout.NORTH
        );

        RecordsPanel.add(
                RecordsTable, BorderLayout.CENTER
        );

        RecordsPanel.add(
                StatusLabel, BorderLayout.SOUTH
        );

        return RecordsPanel;
    }

    // GET MODULE-SPECIFIC TABLE COLUMNS
    private String[] getTableColumns() {

        switch (ScreenName) {

            case "Customers":

                return new String[]{
                    "Customer ID",
                    "Name",
                    "Contact",
                    "Address"
                };

            case "Services":

                return new String[]{
                    "Service ID",
                    "Service Name",
                    "Rate",
                    "Unit"
                };

            case "Orders":

                return new String[]{
                    "Order ID",
                    "Customer",
                    "Total Charge",
                    "Status"
                };

            case "Payments":

                return new String[]{
                    "Payment ID",
                    "Order ID",
                    "Amount",
                    "Status"
                };

            case "Reports":

                return new String[]{
                    "Date",
                    "Total Orders",
                    "Revenue",
                    "Balance"
                };

            default:

                return new String[]{
                    "Reference",
                    "Details",
                    "Status"
                };
        }
    }
}