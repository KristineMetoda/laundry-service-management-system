package view;

import java.awt.*;
import java.awt.event.HierarchyEvent;
import java.util.List;
import javax.swing.*;
import manager.CustomerManager;
import manager.OrderManager;
import model.Customer;
import view.components.*;

public class CustomerPanel extends JPanel {

    private final CustomerManager Customers;
    private final OrderManager Orders;
    private final UITable CustomerTable;
    private final UISearchBar SearchBar;
    private final JLabel RecordCount;

    public CustomerPanel(CustomerManager Customers, OrderManager Orders) {
        this.Customers = java.util.Objects.requireNonNull(Customers);
        this.Orders = java.util.Objects.requireNonNull(Orders);

        setLayout(new BorderLayout(0, UITheme.LARGE_GAP));
        setBackground(UITheme.BACKGROUND);
        setBorder(UITheme.createPadding(UITheme.LARGE_GAP));

        // PAGE HEADER
        JPanel Header = new JPanel(new BorderLayout(0, UITheme.SMALL_GAP));
        Header.setOpaque(false);
        JLabel Title = new JLabel("Customer Management");
        Title.setFont(UITheme.TITLE_FONT);
        Title.setForeground(UITheme.TEXT);
        Header.add(Title, BorderLayout.NORTH);
        JLabel Subtitle = new JLabel("Register, search and manage customer records.");
        Subtitle.setFont(UITheme.BODY_FONT);
        Subtitle.setForeground(UITheme.MUTED);
        Header.add(Subtitle, BorderLayout.CENTER);
        add(Header, BorderLayout.NORTH);

        // CUSTOMER RECORDS
        JPanel Content = new JPanel(new BorderLayout(0, UITheme.MEDIUM_GAP));
        Content.setBackground(UITheme.SURFACE);
        Content.setBorder(UITheme.createPadding(UITheme.MEDIUM_GAP));
        SearchBar = new UISearchBar("Search by ID or name");
        Content.add(SearchBar, BorderLayout.NORTH);
        CustomerTable = new UITable(new String[]{
            "Customer ID", "Full Name", "Contact Number", "Address"
        });
        CustomerTable.getTable().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        Content.add(CustomerTable, BorderLayout.CENTER);

        JPanel Footer = new JPanel(new BorderLayout());
        Footer.setOpaque(false);
        RecordCount = new JLabel();
        RecordCount.setFont(UITheme.BODY_FONT);
        RecordCount.setForeground(UITheme.MUTED);
        Footer.add(RecordCount, BorderLayout.WEST);
        JPanel Actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, UITheme.SMALL_GAP, 0));
        Actions.setOpaque(false);
        UIButton AddButton = new UIButton("Add Customer", UIButton.Type.PRIMARY);
        UIButton EditButton = new UIButton("Edit", UIButton.Type.SECONDARY);
        UIButton DeleteButton = new UIButton("Delete", UIButton.Type.DANGER);
        Actions.add(AddButton);
        Actions.add(EditButton);
        Actions.add(DeleteButton);
        Footer.add(Actions, BorderLayout.EAST);
        Content.add(Footer, BorderLayout.SOUTH);
        add(Content, BorderLayout.CENTER);

        // EVENT HANDLING
        SearchBar.addSearchListener(e -> refreshRecords());
        SearchBar.addClearListener(e -> refreshRecords());
        AddButton.addActionListener(e -> showCustomerForm(null));
        EditButton.addActionListener(e -> {
            Customer Selected = getSelectedCustomer();
            if (Selected != null) showCustomerForm(Selected);
        });
        DeleteButton.addActionListener(e -> deleteSelectedCustomer());
        // REFRESH RECORDS WHEN RETURNING TO THIS SCREEN
        addHierarchyListener(Event -> {
            if ((Event.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0
                    && isShowing()) {
                refreshRecords();
            }
        });
        refreshRecords();
    }

    public void refreshRecords() {
        List<Customer> Records = Customers.searchCustomers(SearchBar.getSearchText());
        CustomerTable.clearRows();
        for (Customer Record : Records) {
            CustomerTable.addRow(new Object[]{Record.getCustomerId(), Record.getName(),
                Record.getPhoneNumber(), Record.getAddress()});
        }
        RecordCount.setText(Records.size() + " of " + Customers.getAllCustomers().size() + " customers");
    }

    private Customer getSelectedCustomer() {
        Object ID = CustomerTable.getSelectedValue(0);
        if (ID == null) {
            UIDialog.showWarning(this, "Please select a customer first.");
            return null;
        }
        Customer Selected = Customers.findCustomerById(((Number) ID).intValue());
        if (Selected == null) {
            refreshRecords();
            UIDialog.showWarning(this, "Customer record no longer exists.");
        }
        return Selected;
    }

    // CUSTOMER REGISTRATION AND EDITING
    private void showCustomerForm(Customer Existing) {
        boolean IsEditing = Existing != null;
        String Title = IsEditing ? "Edit Customer" : "Register Customer";
        JDialog Dialog = new JDialog(SwingUtilities.getWindowAncestor(this), Title,
                java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        UIForm Form = new UIForm(Title);
        JTextField Name = Form.addTextField("Full Name");
        JTextField Phone = Form.addTextField("Contact Number");
        JTextArea Address = Form.addTextArea("Address", 3);
        if (IsEditing) {
            Name.setText(Existing.getName());
            Phone.setText(Existing.getPhoneNumber());
            Address.setText(Existing.getAddress());
        }
        UIButton Cancel = new UIButton("Cancel", UIButton.Type.SECONDARY);
        UIButton Save = new UIButton("Save", UIButton.Type.PRIMARY);
        Form.addButton(Cancel);
        Form.addButton(Save);
        Cancel.addActionListener(e -> Dialog.dispose());
        Save.addActionListener(e -> {
            try {
                if (IsEditing) {
                    if (!Customers.updateCustomer(Existing.getCustomerId(), Name.getText(),
                            Phone.getText(), Address.getText())) {
                        UIDialog.showError(Dialog, "Customer record no longer exists.");
                        return;
                    }
                } else {
                    Customers.createCustomer(Name.getText(), Phone.getText(), Address.getText());
                }
                Dialog.dispose();
                SearchBar.clearSearch();
                refreshRecords();
                UIDialog.showSuccess(this, IsEditing ? "Customer updated successfully." : "Customer registered successfully.");
            } catch (IllegalArgumentException Error) {
                UIDialog.showError(Dialog, Error.getMessage());
            }
        });
        Dialog.setContentPane(Form);
        Dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        Dialog.getRootPane().setDefaultButton(Save);
        Dialog.pack();
        Dialog.setMinimumSize(new Dimension(420, Dialog.getHeight()));
        Dialog.setLocationRelativeTo(this);
        Dialog.setVisible(true);
    }

    // PROTECTED CUSTOMER DELETION
    private void deleteSelectedCustomer() {
        Customer Selected = getSelectedCustomer();
        if (Selected == null) return;
        if (Orders.hasOrdersForCustomer(Selected.getCustomerId())) {
            UIDialog.showWarning(this, "This customer has existing laundry orders and cannot be deleted.");
            return;
        }
        if (!UIDialog.showConfirmation(this, "Delete Customer",
                "Delete " + Selected.getName() + "? This action cannot be undone.")) return;
        if (Customers.deleteCustomer(Selected.getCustomerId(), Orders)) {
            refreshRecords();
            UIDialog.showSuccess(this, "Customer deleted successfully.");
        } else {
            UIDialog.showWarning(this, "Customer could not be deleted. Check existing orders.");
        }
    }
}