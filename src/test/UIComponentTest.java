package test;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.Collections;
import java.util.Locale;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import javax.swing.table.TableRowSorter;
import view.components.*;

public class UIComponentTest extends JFrame {

    // MAIN METHOD
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            UIComponentTest TestWindow = new UIComponentTest();
            TestWindow.setVisible(true);
        });
    }

    // CONSTRUCTOR
    public UIComponentTest() {

        setTitle("Laundry Care - GUI Component Test");
        setSize(1200, 750);
        setMinimumSize(new Dimension(950, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // MAIN PANEL
        JPanel MainPanel = new JPanel(
                new BorderLayout(0, UITheme.MEDIUM_GAP)
        );

        MainPanel.setBackground(UITheme.BACKGROUND);

        // HEADER PANEL
        JPanel HeaderPanel = new JPanel(new BorderLayout());

        HeaderPanel.setBackground(UITheme.NAVY);
        HeaderPanel.setBorder(UITheme.createPadding(20));

        JLabel TitleLabel = new JLabel("Laundry Care");

        TitleLabel.setFont(UITheme.TITLE_FONT);
        TitleLabel.setForeground(UITheme.SURFACE);

        JLabel SubtitleLabel = new JLabel(
                "Reusable GUI Component Testing"
        );

        SubtitleLabel.setFont(UITheme.BODY_FONT);
        SubtitleLabel.setForeground(UITheme.TABLE_HEADER);

        HeaderPanel.add(TitleLabel, BorderLayout.NORTH);
        HeaderPanel.add(SubtitleLabel, BorderLayout.SOUTH);

        // MODULE TABS
        JTabbedPane ModuleTabs = new JTabbedPane();

        ModuleTabs.setFont(UITheme.LABEL_FONT);
        ModuleTabs.setBackground(UITheme.BACKGROUND);

        ModuleTabs.addTab("Customers", createCustomerPanel());
        ModuleTabs.addTab("Services", createServicePanel());
        ModuleTabs.addTab("Orders", createOrderPanel());
        ModuleTabs.addTab("Payments", createPaymentPanel());

        // ADD MAIN COMPONENTS
        MainPanel.add(HeaderPanel, BorderLayout.NORTH);
        MainPanel.add(ModuleTabs, BorderLayout.CENTER);
        MainPanel.add(createDialogPanel(), BorderLayout.SOUTH);

        setContentPane(MainPanel);
        setLocationRelativeTo(null);
    }

    // CREATE CUSTOMER TEST PANEL
    private JPanel createCustomerPanel() {

        JPanel CustomerPanel = new JPanel(
                new GridLayout(1, 2, UITheme.LARGE_GAP, 0)
        );

        CustomerPanel.setBackground(UITheme.BACKGROUND);
        CustomerPanel.setBorder(UITheme.createPadding(15));

        // CUSTOMER FORM
        UIForm CustomerForm = new UIForm(
                "Customer Information"
        );

        JTextField NameField =
                CustomerForm.addTextField("Customer Name");

        JTextField ContactField =
                CustomerForm.addTextField("Contact Number");

        JTextArea AddressField =
                CustomerForm.addTextArea("Address", 3);

        // CUSTOMER TABLE
        UITable CustomerTable = new UITable(new String[]{
                "ID", "Name", "Contact", "Address"
        });

        CustomerTable.setRows(new Object[][]{
                {"C001", "Maria Santos",
                    "09170000001", "Cebu City"},

                {"C002", "Juan Reyes",
                    "09170000002", "Mandaue City"},

                {"C003", "Angela Cruz",
                    "09170000003", "Lapu-Lapu City"}
        });

        configureSorting(CustomerTable);

        // TEMPORARY RECORD VARIABLES
        final int[] NextCustomerID = {4};
        final String[] EditingCustomerID = {null};

        // CUSTOMER SEARCH BAR
        UISearchBar CustomerSearch = new UISearchBar(
                "Search customers..."
        );

        connectSearch(CustomerSearch, CustomerTable);

        // FORM BUTTONS
        UIButton ClearButton = new UIButton(
                "Clear", UIButton.Type.NEUTRAL
        );

        UIButton SaveButton = new UIButton(
                "Save", UIButton.Type.PRIMARY
        );

        CustomerForm.addButton(ClearButton);
        CustomerForm.addButton(SaveButton);

        // RESET FORM ACTION
        Runnable ResetForm = () -> {

            CustomerForm.clearFields();
            CustomerTable.clearSelection();

            EditingCustomerID[0] = null;

            NameField.requestFocusInWindow();
        };

        ClearButton.addActionListener(e -> ResetForm.run());

        // SAVE CUSTOMER ACTION
        SaveButton.addActionListener(e -> {

            String Name = NameField.getText().trim();
            String Contact = ContactField.getText().trim();
            String Address = AddressField.getText().trim();

            // INPUT VALIDATION
            if (Name.isEmpty() ||
                    Contact.isEmpty() ||
                    Address.isEmpty()) {

                UIDialog.showError(
                        this,
                        "Please complete all required fields."
                );

                return;
            }

            DefaultTableModel Model = getModel(CustomerTable);

            // ADD NEW CUSTOMER
            if (EditingCustomerID[0] == null) {

                String CustomerID = String.format(
                        "C%03d", NextCustomerID[0]++
                );

                CustomerTable.addRow(new Object[]{
                        CustomerID,
                        Name,
                        Contact,
                        Address
                });

            } else {

                // UPDATE EXISTING CUSTOMER
                int Row = findRecord(
                        CustomerTable, EditingCustomerID[0]
                );

                if (Row == -1) {

                    UIDialog.showError(
                            this,
                            "The selected record no longer exists."
                    );

                    ResetForm.run();

                    return;
                }

                Model.setValueAt(Name, Row, 1);
                Model.setValueAt(Contact, Row, 2);
                Model.setValueAt(Address, Row, 3);
            }

            CustomerSearch.clearSearch();
            filterTable(CustomerTable, "");

            UIDialog.showSuccess(
                    this,
                    "Test customer saved successfully."
            );

            ResetForm.run();
        });

        // CUSTOMER ACTION BUTTONS
        UIButton AddButton = new UIButton(
                "Add", UIButton.Type.PRIMARY
        );

        UIButton EditButton = new UIButton(
                "Edit", UIButton.Type.SECONDARY
        );

        UIButton DeleteButton = new UIButton(
                "Delete", UIButton.Type.DANGER
        );

        UIButton SortButton = new UIButton(
                "Sort", UIButton.Type.NEUTRAL
        );

        // ADD CUSTOMER ACTION
        AddButton.addActionListener(e -> ResetForm.run());

        // EDIT CUSTOMER ACTION
        EditButton.addActionListener(e -> {

            if (CustomerTable.getSelectedRow() == -1) {

                UIDialog.showWarning(
                        this,
                        "Please select a customer record."
                );

                return;
            }

            EditingCustomerID[0] =
                    CustomerTable.getSelectedValue(0).toString();

            NameField.setText(
                    CustomerTable.getSelectedValue(1).toString()
            );

            ContactField.setText(
                    CustomerTable.getSelectedValue(2).toString()
            );

            AddressField.setText(
                    CustomerTable.getSelectedValue(3).toString()
            );

            NameField.requestFocusInWindow();
        });

        // DELETE CUSTOMER ACTION
        DeleteButton.addActionListener(e -> {

            if (deleteRecord(CustomerTable, "customer")) {

                ResetForm.run();
            }
        });

        // SORT CUSTOMER ACTION
        SortButton.addActionListener(e -> {

            showSortDialog(CustomerTable);
        });

        // CUSTOMER RECORDS PANEL
        JPanel RecordsPanel = createRecordsPanel(
                "Customer Records",
                CustomerSearch,
                CustomerTable,
                AddButton,
                EditButton,
                DeleteButton,
                SortButton
        );

        CustomerPanel.add(CustomerForm);
        CustomerPanel.add(RecordsPanel);

        return CustomerPanel;
    }

    // CREATE SERVICE TEST PANEL
    private JPanel createServicePanel() {

        JPanel ServicePanel = new JPanel(
                new GridLayout(1, 2, UITheme.LARGE_GAP, 0)
        );

        ServicePanel.setBackground(UITheme.BACKGROUND);
        ServicePanel.setBorder(UITheme.createPadding(15));

        // SERVICE FORM
        UIForm ServiceForm = new UIForm(
                "Service Information"
        );

        JTextField ServiceNameField =
                ServiceForm.addTextField("Service Name");

        JTextField RateField =
                ServiceForm.addTextField("Service Rate");

        JComboBox<String> UnitField =
                ServiceForm.addComboBox(
                        "Service Unit",
                        new String[]{
                            "Per Kilogram",
                            "Per Item"
                        }
                );

        // SERVICE TABLE
        UITable ServiceTable = new UITable(new String[]{
                "Service ID",
                "Service Name",
                "Rate",
                "Unit"
        });

        ServiceTable.setRows(new Object[][]{
                {"S001", "Wash and Fold",
                    30.00, "Per Kilogram"},

                {"S002", "Dry Cleaning",
                    150.00, "Per Item"},

                {"S003", "Ironing",
                    25.00, "Per Item"}
        });

        configureSorting(ServiceTable, 2);

        // TEMPORARY RECORD VARIABLES
        final int[] NextServiceID = {4};
        final String[] EditingServiceID = {null};

        // SERVICE SEARCH BAR
        UISearchBar ServiceSearch = new UISearchBar(
                "Search services..."
        );

        connectSearch(ServiceSearch, ServiceTable);

        // FORM BUTTONS
        UIButton ClearButton = new UIButton(
                "Clear", UIButton.Type.NEUTRAL
        );

        UIButton SaveButton = new UIButton(
                "Save", UIButton.Type.PRIMARY
        );

        ServiceForm.addButton(ClearButton);
        ServiceForm.addButton(SaveButton);

        // RESET SERVICE FORM
        Runnable ResetForm = () -> {

            ServiceForm.clearFields();
            ServiceTable.clearSelection();

            EditingServiceID[0] = null;

            ServiceNameField.requestFocusInWindow();
        };

        ClearButton.addActionListener(e -> ResetForm.run());

        // SAVE SERVICE ACTION
        SaveButton.addActionListener(e -> {

            String ServiceName =
                    ServiceNameField.getText().trim();

            String RateText =
                    RateField.getText().trim();

            String Unit =
                    (String) UnitField.getSelectedItem();

            // INPUT VALIDATION
            if (ServiceName.isEmpty() ||
                    RateText.isEmpty() ||
                    Unit == null) {

                UIDialog.showError(
                        this,
                        "Please complete all required fields."
                );

                return;
            }

            try {

                double Rate = Double.parseDouble(RateText);

                if (!Double.isFinite(Rate) || Rate <= 0) {

                    UIDialog.showError(
                            this,
                            "Please enter a valid positive rate."
                    );

                    return;
                }

                DefaultTableModel Model =
                        getModel(ServiceTable);

                // ADD NEW SERVICE
                if (EditingServiceID[0] == null) {

                    String ServiceID = String.format(
                            "S%03d", NextServiceID[0]++
                    );

                    ServiceTable.addRow(new Object[]{
                            ServiceID,
                            ServiceName,
                            Rate,
                            Unit
                    });

                } else {

                    // UPDATE EXISTING SERVICE
                    int Row = findRecord(
                            ServiceTable, EditingServiceID[0]
                    );

                    if (Row == -1) {

                        UIDialog.showError(
                                this,
                                "The selected record no longer exists."
                        );

                        ResetForm.run();

                        return;
                    }

                    Model.setValueAt(ServiceName, Row, 1);
                    Model.setValueAt(Rate, Row, 2);
                    Model.setValueAt(Unit, Row, 3);
                }

                ServiceSearch.clearSearch();
                filterTable(ServiceTable, "");

                UIDialog.showSuccess(
                        this,
                        "Test service saved successfully."
                );

                ResetForm.run();

            } catch (NumberFormatException Exception) {

                UIDialog.showError(
                        this,
                        "Please enter a valid numeric rate."
                );
            }
        });

        // SERVICE ACTION BUTTONS
        UIButton AddButton = new UIButton(
                "Add", UIButton.Type.PRIMARY
        );

        UIButton EditButton = new UIButton(
                "Edit", UIButton.Type.SECONDARY
        );

        UIButton DeleteButton = new UIButton(
                "Delete", UIButton.Type.DANGER
        );

        UIButton SortButton = new UIButton(
                "Sort", UIButton.Type.NEUTRAL
        );

        // ADD SERVICE ACTION
        AddButton.addActionListener(e -> ResetForm.run());

        // EDIT SERVICE ACTION
        EditButton.addActionListener(e -> {

            if (ServiceTable.getSelectedRow() == -1) {

                UIDialog.showWarning(
                        this,
                        "Please select a service record."
                );

                return;
            }

            EditingServiceID[0] =
                    ServiceTable.getSelectedValue(0).toString();

            ServiceNameField.setText(
                    ServiceTable.getSelectedValue(1).toString()
            );

            RateField.setText(
                    ServiceTable.getSelectedValue(2).toString()
            );

            UnitField.setSelectedItem(
                    ServiceTable.getSelectedValue(3)
            );

            ServiceNameField.requestFocusInWindow();
        });

        // DELETE SERVICE ACTION
        DeleteButton.addActionListener(e -> {

            if (deleteRecord(ServiceTable, "service")) {

                ResetForm.run();
            }
        });

        // SORT SERVICE ACTION
        SortButton.addActionListener(e -> {

            showSortDialog(ServiceTable);
        });

        // SERVICE RECORDS PANEL
        JPanel RecordsPanel = createRecordsPanel(
                "Service Records",
                ServiceSearch,
                ServiceTable,
                AddButton,
                EditButton,
                DeleteButton,
                SortButton
        );

        ServicePanel.add(ServiceForm);
        ServicePanel.add(RecordsPanel);

        return ServicePanel;
    }

    // CREATE ORDER TEST PANEL
    private JPanel createOrderPanel() {

        UITable OrderTable = new UITable(new String[]{
                "Order ID",
                "Customer",
                "Total Charge",
                "Status"
        });

        OrderTable.setRows(new Object[][]{
                {"O001", "Maria Santos",
                    150.00, "Received"},

                {"O002", "Juan Reyes",
                    250.00, "Washing"},

                {"O003", "Angela Cruz",
                    300.00, "Ready for Pickup"}
        });

        configureSorting(OrderTable, 2);

        // ORDER SEARCH BAR
        UISearchBar OrderSearch = new UISearchBar(
                "Search orders..."
        );

        connectSearch(OrderSearch, OrderTable);

        // SORT ORDER BUTTON
        UIButton SortButton = new UIButton(
                "Sort", UIButton.Type.NEUTRAL
        );

        SortButton.addActionListener(e -> {

            showSortDialog(OrderTable);
        });

        return createRecordsPanel(
                "Order Records",
                OrderSearch,
                OrderTable,
                SortButton
        );
    }

    // CREATE PAYMENT TEST PANEL
    private JPanel createPaymentPanel() {

        UITable PaymentTable = new UITable(new String[]{
                "Payment ID",
                "Order ID",
                "Amount Paid",
                "Payment Status"
        });

        PaymentTable.setRows(new Object[][]{
                {"P001", "O001",
                    150.00, "Paid"},

                {"P002", "O002",
                    100.00, "Partially Paid"},

                {"P003", "O003",
                    300.00, "Paid"}
        });

        configureSorting(PaymentTable, 2);

        // PAYMENT SEARCH BAR
        UISearchBar PaymentSearch = new UISearchBar(
                "Search payments..."
        );

        connectSearch(PaymentSearch, PaymentTable);

        // SORT PAYMENT BUTTON
        UIButton SortButton = new UIButton(
                "Sort", UIButton.Type.NEUTRAL
        );

        SortButton.addActionListener(e -> {

            showSortDialog(PaymentTable);
        });

        return createRecordsPanel(
                "Payment Records",
                PaymentSearch,
                PaymentTable,
                SortButton
        );
    }

    // CREATE REUSABLE RECORDS PANEL
    private JPanel createRecordsPanel(
            String Title,
            UISearchBar SearchBar,
            UITable RecordTable,
            UIButton... Buttons) {

        JPanel RecordsPanel = new JPanel(
                new BorderLayout(0, UITheme.MEDIUM_GAP)
        );

        RecordsPanel.setBackground(UITheme.SURFACE);
        RecordsPanel.setBorder(UITheme.createPadding(15));

        // RECORDS TITLE
        JLabel TitleLabel = new JLabel(Title);

        TitleLabel.setFont(UITheme.TITLE_FONT);
        TitleLabel.setForeground(UITheme.TEXT);

        // ACTION BUTTONS PANEL
        JPanel ActionsPanel = new JPanel(
                new BorderLayout()
        );

        ActionsPanel.setBackground(UITheme.SURFACE);

        JPanel ButtonGroup = new JPanel(
                new GridLayout(
                        1,
                        Math.max(1, Buttons.length),
                        UITheme.SMALL_GAP,
                        0
                )
        );

        ButtonGroup.setBackground(UITheme.SURFACE);

        for (UIButton Button : Buttons) {

            ButtonGroup.add(Button);
        }

        // KEEP BUTTONS COMPACT AND RESPONSIVE
        JPanel ButtonAlignmentPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 0, 0)
        );

        ButtonAlignmentPanel.setBackground(UITheme.SURFACE);

        ButtonAlignmentPanel.add(ButtonGroup);

        ActionsPanel.add(
                ButtonAlignmentPanel,
                BorderLayout.CENTER
        );

        // SEARCH AND ACTION CONTROLS
        JPanel ControlsPanel = new JPanel(
                new BorderLayout(0, UITheme.MEDIUM_GAP)
        );

        ControlsPanel.setBackground(UITheme.SURFACE);

        ControlsPanel.add(
                SearchBar, BorderLayout.NORTH
        );

        ControlsPanel.add(
                ActionsPanel, BorderLayout.SOUTH
        );

        // RECORDS TOOLBAR
        JPanel ToolbarPanel = new JPanel(
                new BorderLayout(0, UITheme.MEDIUM_GAP)
        );

        ToolbarPanel.setBackground(UITheme.SURFACE);

        ToolbarPanel.add(
                TitleLabel, BorderLayout.NORTH
        );

        ToolbarPanel.add(
                ControlsPanel, BorderLayout.CENTER
        );

        // ADD TOOLBAR AND TABLE
        RecordsPanel.add(
                ToolbarPanel, BorderLayout.NORTH
        );

        RecordsPanel.add(
                RecordTable, BorderLayout.CENTER
        );

        return RecordsPanel;
    }

    // GET TABLE MODEL
    private DefaultTableModel getModel(
            UITable RecordTable) {

        return (DefaultTableModel)
                RecordTable.getTable().getModel();
    }

    // FIND RECORD USING UNIQUE ID
    private int findRecord(
            UITable RecordTable, String RecordID) {

        DefaultTableModel Model = getModel(RecordTable);

        for (int i = 0; i < Model.getRowCount(); i++) {

            if (RecordID.equals(Model.getValueAt(i, 0))) {

                return i;
            }
        }

        return -1;
    }

    // DELETE SELECTED TEST RECORD
    private boolean deleteRecord(
            UITable RecordTable, String RecordType) {

        int SelectedRow = RecordTable.getSelectedRow();

        if (SelectedRow == -1) {

            UIDialog.showWarning(
                    this,
                    "Please select a " + RecordType + " record."
            );

            return false;
        }

        String RecordID =
                RecordTable.getSelectedValue(0).toString();

        boolean IsConfirmed = UIDialog.showConfirmation(
                this,
                "Confirm Deletion",
                "Are you sure you want to delete "
                        + RecordType + " " + RecordID + "?"
        );

        if (!IsConfirmed) {

            return false;
        }

        int Row = findRecord(RecordTable, RecordID);

        if (Row == -1) {

            UIDialog.showError(
                    this,
                    "The selected record no longer exists."
            );

            return false;
        }

        DefaultTableModel Model = getModel(RecordTable);

        Model.removeRow(Row);

        RecordTable.clearSelection();

        UIDialog.showSuccess(
                this,
                "Test " + RecordType
                        + " deleted successfully."
        );

        return true;
    }

    // CONFIGURE TABLE SORTING
    private void configureSorting(
            UITable RecordTable, int... NumericColumns) {

        JTable Table = RecordTable.getTable();

        TableRowSorter<TableModel> Sorter =
                new TableRowSorter<>(Table.getModel());

        Sorter.setSortsOnUpdates(true);

        // NUMERIC COLUMN SORTING
        for (int Column : NumericColumns) {

            Sorter.setComparator(Column, (First, Second) -> {

                double FirstValue =
                        Double.parseDouble(First.toString());

                double SecondValue =
                        Double.parseDouble(Second.toString());

                return Double.compare(
                        FirstValue, SecondValue
                );
            });
        }

        Table.setRowSorter(Sorter);
    }

    // GET EXISTING TABLE SORTER
    @SuppressWarnings("unchecked")
    private TableRowSorter<TableModel> getSorter(
            UITable RecordTable) {

        JTable Table = RecordTable.getTable();

        if (!(Table.getRowSorter()
                instanceof TableRowSorter<?>)) {

            configureSorting(RecordTable);
        }

        return (TableRowSorter<TableModel>)
                Table.getRowSorter();
    }

    // DISPLAY SORT OPTIONS
    private void showSortDialog(UITable RecordTable) {

        TableModel Model = RecordTable.getTable().getModel();

        String[] Columns = new String[
                Model.getColumnCount()
        ];

        for (int i = 0; i < Columns.length; i++) {

            Columns[i] = Model.getColumnName(i);
        }

        // SORT DIALOG
        JDialog SortDialog = new JDialog(
                this, "Sort Records", true
        );

        SortDialog.setDefaultCloseOperation(
                JDialog.DISPOSE_ON_CLOSE
        );

        SortDialog.setResizable(false);

        // REUSABLE SORT FORM
        UIForm SortForm = new UIForm("Sort Records");

        JComboBox<String> ColumnField =
                SortForm.addComboBox(
                        "Sort By", Columns
                );

        JComboBox<String> OrderField =
                SortForm.addComboBox(
                        "Sort Order",
                        new String[]{
                            "Ascending",
                            "Descending"
                        }
                );

        // RESTORE CURRENT SORT SETTINGS
        TableRowSorter<TableModel> CurrentSorter =
                getSorter(RecordTable);

        if (!CurrentSorter.getSortKeys().isEmpty()) {

            RowSorter.SortKey CurrentKey =
                    CurrentSorter.getSortKeys().get(0);

            ColumnField.setSelectedIndex(
                    CurrentKey.getColumn()
            );

            OrderField.setSelectedIndex(
                    CurrentKey.getSortOrder()
                            == SortOrder.DESCENDING ? 1 : 0
            );
        }

        // SORT BUTTONS
        UIButton CancelButton = new UIButton(
                "Cancel", UIButton.Type.NEUTRAL
        );

        UIButton ApplyButton = new UIButton(
                "Apply", UIButton.Type.PRIMARY
        );

        SortForm.addButton(CancelButton);
        SortForm.addButton(ApplyButton);

        // CANCEL SORTING
        CancelButton.addActionListener(e -> {

            SortDialog.dispose();
        });

        // APPLY SORTING
        ApplyButton.addActionListener(e -> {

            int SelectedColumn =
                    ColumnField.getSelectedIndex();

            SortOrder SelectedOrder =
                    OrderField.getSelectedIndex() == 0
                            ? SortOrder.ASCENDING
                            : SortOrder.DESCENDING;

            TableRowSorter<TableModel> Sorter =
                    getSorter(RecordTable);

            Sorter.setSortKeys(
                    Collections.singletonList(
                            new RowSorter.SortKey(
                                    SelectedColumn,
                                    SelectedOrder
                            )
                    )
            );

            Sorter.sort();

            SortDialog.dispose();
        });

        // DEFAULT BUTTON
        SortDialog.getRootPane()
                .setDefaultButton(ApplyButton);

        // ESCAPE KEY ACTION
        SortDialog.getRootPane().registerKeyboardAction(
                e -> SortDialog.dispose(),
                KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        // FINALIZE DIALOG SIZE
        SortDialog.setContentPane(SortForm);

        SortDialog.pack();

        Dimension DialogSize = SortDialog.getSize();

        SortDialog.setSize(
                Math.max(400, DialogSize.width),
                Math.max(340, DialogSize.height)
        );

        SortDialog.setLocationRelativeTo(this);
        SortDialog.setVisible(true);
    }

    // CONNECT SEARCH CONTROLS
    private void connectSearch(
            UISearchBar SearchBar,
            UITable RecordTable) {

        SearchBar.addSearchListener(e -> {

            filterTable(
                    RecordTable,
                    SearchBar.getSearchText()
            );
        });

        SearchBar.addClearListener(e -> {

            filterTable(RecordTable, "");
        });
    }

    // FILTER DISPLAYED RECORDS
    private void filterTable(
            UITable RecordTable, String Keyword) {

        TableRowSorter<TableModel> Sorter =
                getSorter(RecordTable);

        if (Keyword.trim().isEmpty()) {

            Sorter.setRowFilter(null);

            return;
        }

        String SearchKeyword =
                Keyword.trim().toLowerCase(Locale.ROOT);

        Sorter.setRowFilter(
                new RowFilter<TableModel, Integer>() {

            @Override
            public boolean include(
                    Entry<? extends TableModel,
                            ? extends Integer> Entry) {

                for (int i = 0;
                        i < Entry.getValueCount(); i++) {

                    String Value = Entry.getStringValue(i)
                            .toLowerCase(Locale.ROOT);

                    if (Value.contains(SearchKeyword)) {

                        return true;
                    }
                }

                return false;
            }
        });
    }

    // CREATE DIALOG TEST PANEL
    private JPanel createDialogPanel() {

        JPanel DialogPanel = new JPanel(
                new FlowLayout(
                        FlowLayout.CENTER,
                        UITheme.MEDIUM_GAP,
                        UITheme.SMALL_GAP
                )
        );

        DialogPanel.setBackground(UITheme.SURFACE);

        JLabel DialogLabel = new JLabel("Dialog Testing:");

        DialogLabel.setFont(UITheme.LABEL_FONT);
        DialogLabel.setForeground(UITheme.TEXT);

        // DIALOG BUTTONS
        UIButton SuccessButton = new UIButton(
                "Success", UIButton.Type.PRIMARY
        );

        UIButton InformationButton = new UIButton(
                "Information", UIButton.Type.SECONDARY
        );

        UIButton WarningButton = new UIButton(
                "Warning", UIButton.Type.SECONDARY
        );

        UIButton ErrorButton = new UIButton(
                "Error", UIButton.Type.DANGER
        );

        UIButton ConfirmButton = new UIButton(
                "Confirmation", UIButton.Type.NEUTRAL
        );

        // SUCCESS DIALOG
        SuccessButton.addActionListener(e -> {

            UIDialog.showSuccess(
                    this,
                    "The operation was successful."
            );
        });

        // INFORMATION DIALOG
        InformationButton.addActionListener(e -> {

            UIDialog.showInformation(
                    this,
                    "This is an information message."
            );
        });

        // WARNING DIALOG
        WarningButton.addActionListener(e -> {

            UIDialog.showWarning(
                    this,
                    "This is a warning message."
            );
        });

        // ERROR DIALOG
        ErrorButton.addActionListener(e -> {

            UIDialog.showError(
                    this,
                    "This is an error message."
            );
        });

        // CONFIRMATION DIALOG
        ConfirmButton.addActionListener(e -> {

            boolean IsConfirmed =
                    UIDialog.showConfirmation(
                            this,
                            "Confirmation Test",
                            "Do you want to continue?"
                    );

            UIDialog.showInformation(
                    this,
                    IsConfirmed
                            ? "Action confirmed."
                            : "Action cancelled."
            );
        });

        // ADD DIALOG COMPONENTS
        DialogPanel.add(DialogLabel);
        DialogPanel.add(SuccessButton);
        DialogPanel.add(InformationButton);
        DialogPanel.add(WarningButton);
        DialogPanel.add(ErrorButton);
        DialogPanel.add(ConfirmButton);

        return DialogPanel;
    }
}