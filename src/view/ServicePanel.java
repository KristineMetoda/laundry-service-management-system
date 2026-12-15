package view;

import java.awt.*;
import java.awt.event.HierarchyEvent;
import java.util.List;
import javax.swing.*;
import manager.ServiceManager;
import model.LaundryService;
import view.components.*;

public class ServicePanel extends JPanel {
    private final ServiceManager Services;
    private final UITable ServiceTable;
    private final UISearchBar SearchBar;
    private final JLabel RecordCount;
    private final JComboBox<String> StatusFilter;

    public ServicePanel(ServiceManager Services) {
        this.Services = java.util.Objects.requireNonNull(Services);
        setLayout(new BorderLayout(0, UITheme.LARGE_GAP));
        setBackground(UITheme.BACKGROUND);
        setBorder(UITheme.createPadding(UITheme.LARGE_GAP));

        JPanel Header = new JPanel(new BorderLayout(0, UITheme.SMALL_GAP));
        Header.setOpaque(false);
        JLabel Title = new JLabel("Laundry Service Management");
        Title.setFont(UITheme.TITLE_FONT);
        Title.setForeground(UITheme.TEXT);
        Header.add(Title, BorderLayout.NORTH);
        JLabel Subtitle = new JLabel("Manage available services, pricing and rates.");
        Subtitle.setFont(UITheme.BODY_FONT);
        Subtitle.setForeground(UITheme.MUTED);
        Header.add(Subtitle, BorderLayout.CENTER);
        add(Header, BorderLayout.NORTH);

        JPanel Content = new JPanel(new BorderLayout(0, UITheme.MEDIUM_GAP));
        Content.setBackground(UITheme.SURFACE);
        Content.setBorder(UITheme.createPadding(UITheme.MEDIUM_GAP));
        JPanel Filters = new JPanel(new BorderLayout(UITheme.SMALL_GAP, 0));
        Filters.setOpaque(false);
        SearchBar = new UISearchBar("Search by ID, name or category");
        StatusFilter = new JComboBox<>(new String[]{"All statuses", "Active", "Inactive"});
        StatusFilter.setFont(UITheme.BODY_FONT);
        Filters.add(SearchBar, BorderLayout.CENTER);
        Filters.add(StatusFilter, BorderLayout.EAST);
        Content.add(Filters, BorderLayout.NORTH);
        ServiceTable = new UITable(new String[]{"ID", "Service Name", "Category", "Pricing", "Rate (PHP)", "Description", "Status"});
        Content.add(ServiceTable, BorderLayout.CENTER);
        JPanel Footer = new JPanel(new BorderLayout());
        Footer.setOpaque(false);
        RecordCount = new JLabel();
        RecordCount.setFont(UITheme.BODY_FONT);
        RecordCount.setForeground(UITheme.MUTED);
        Footer.add(RecordCount, BorderLayout.WEST);
        JPanel Actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, UITheme.SMALL_GAP, 0));
        Actions.setOpaque(false);
        UIButton Add = new UIButton("Add Service", UIButton.Type.PRIMARY);
        UIButton Edit = new UIButton("Edit", UIButton.Type.SECONDARY);
        UIButton Toggle = new UIButton("Activate / Deactivate", UIButton.Type.SECONDARY);
        Actions.add(Add); Actions.add(Edit); Actions.add(Toggle);
        Footer.add(Actions, BorderLayout.EAST);
        Content.add(Footer, BorderLayout.SOUTH);
        add(Content, BorderLayout.CENTER);
        SearchBar.addSearchListener(e -> refreshRecords());
        SearchBar.addClearListener(e -> refreshRecords());
        StatusFilter.addActionListener(e -> refreshRecords());
        Add.addActionListener(e -> showServiceForm(null));
        Edit.addActionListener(e -> { LaundryService Selected = getSelectedService(); if (Selected != null) showServiceForm(Selected); });
        Toggle.addActionListener(e -> toggleService());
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
        List<LaundryService> Records = Services.searchServices(SearchBar.getSearchText());
        ServiceTable.clearRows();
        int Count = 0;
        for (LaundryService Record : Records) {
            int Filter = StatusFilter.getSelectedIndex();
            if (Filter == 1 && !Record.isActive() || Filter == 2 && Record.isActive()) continue;
            ServiceTable.addRow(new Object[]{Record.getServiceId(), Record.getServiceName(),
                Record.getCategory().name().replace('_', ' '), Record.getPricingType().name().replace('_', ' '),
                Record.getRate(), Record.getDescription(), Record.isActive() ? "Active" : "Inactive"});
            Count++;
        }
        RecordCount.setText(Count + " of " + Services.getAllServices().size() + " services");
    }

    private LaundryService getSelectedService() {
        Object ID = ServiceTable.getSelectedValue(0);
        if (ID == null) { UIDialog.showWarning(this, "Please select a service first."); return null; }
        LaundryService Selected = Services.findServiceById(((Number) ID).intValue());
        if (Selected == null) { refreshRecords(); UIDialog.showWarning(this, "Service no longer exists."); }
        return Selected;
    }

    private void showServiceForm(LaundryService Existing) {
        String Title = Existing == null ? "Add Service" : "Edit Service";
        JDialog Dialog = new JDialog(SwingUtilities.getWindowAncestor(this), Title, java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        UIForm Form = new UIForm(Title);
        JTextField Name = Form.addTextField("Service Name");
        JTextField Rate = Form.addTextField("Rate (PHP, greater than zero)");
        JTextArea Description = Form.addTextArea("Description", 3);
        JComboBox<String> Category = Form.addComboBox("Category", new String[]{"Washing", "Drying", "Ironing", "Folding", "Wash and Dry", "Other"});
        JComboBox<String> Pricing = Form.addComboBox("Pricing Type", new String[]{"Per Kilogram", "Per Item"});
        if (Existing != null) {
            Name.setText(Existing.getServiceName()); Rate.setText(Double.toString(Existing.getRate()));
            Description.setText(Existing.getDescription()); Category.setSelectedIndex(Existing.getCategory().ordinal());
            Pricing.setSelectedIndex(Existing.getPricingType().ordinal());
        }
        UIButton Cancel = new UIButton("Cancel", UIButton.Type.SECONDARY);
        UIButton Save = new UIButton("Save", UIButton.Type.PRIMARY);
        Form.addButton(Cancel); Form.addButton(Save);
        Cancel.addActionListener(e -> Dialog.dispose());
        Save.addActionListener(e -> {
            try {
                double Value = Double.parseDouble(Rate.getText().trim());
                LaundryService.Category SelectedCategory = LaundryService.Category.values()[Category.getSelectedIndex()];
                LaundryService.PricingType SelectedPricing = LaundryService.PricingType.values()[Pricing.getSelectedIndex()];
                if (Existing == null) Services.addService(Name.getText(), Value, Description.getText(), SelectedCategory, SelectedPricing);
                else if (!Services.updateService(Existing.getServiceId(), Name.getText(), Value, Description.getText(), SelectedCategory, SelectedPricing)) {
                    UIDialog.showError(Dialog, "Service no longer exists."); return;
                }
                Dialog.dispose(); SearchBar.clearSearch(); StatusFilter.setSelectedIndex(0); refreshRecords();
                UIDialog.showSuccess(this, "Service saved successfully.");
            } catch (NumberFormatException Error) { UIDialog.showError(Dialog, "Enter a valid numeric rate."); }
            catch (IllegalArgumentException Error) { UIDialog.showError(Dialog, Error.getMessage()); }
        });
        Dialog.setContentPane(Form); Dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        Dialog.getRootPane().setDefaultButton(Save); Dialog.pack();
        Dialog.setMinimumSize(new Dimension(420, Dialog.getHeight())); Dialog.setLocationRelativeTo(this); Dialog.setVisible(true);
    }

    private void toggleService() {
        LaundryService Selected = getSelectedService();
        if (Selected == null) return;
        boolean Active = Selected.isActive();
        String Action = Active ? "Deactivate" : "Activate";
        if (!UIDialog.showConfirmation(this, Action + " Service", Action + " " + Selected.getServiceName() + "?")) return;
        boolean Changed = Active ? Services.deactivateService(Selected.getServiceId()) : Services.activateService(Selected.getServiceId());
        refreshRecords();
        if (Changed) UIDialog.showSuccess(this, "Service status updated successfully.");
        else UIDialog.showWarning(this, "Service no longer exists.");
    }
}