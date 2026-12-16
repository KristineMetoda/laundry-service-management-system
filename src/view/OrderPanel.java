package view;

import manager.*;
import model.*;
import view.components.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.HierarchyEvent;
import java.util.ArrayList;
import java.util.List;

public class OrderPanel extends JPanel {
    private final CustomerManager Customers;
    private final ServiceManager Services;
    private final OrderManager Orders;
    private final JComboBox<Customer> CustomerBox = new JComboBox<>();
    private final JComboBox<LaundryService> ServiceBox = new JComboBox<>();
    private final JTextField Description = new JTextField();
    private final JTextField Quantity = new JTextField();
    private final JTextField Weight = new JTextField();
    private final List<LaundryItem> Items = new ArrayList<>();
    private final DefaultTableModel Rows = new DefaultTableModel(new String[]{"Description", "Service", "Quantity", "Weight (kg)", "Charge (PHP)"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable Table = new JTable(Rows);
    private final JLabel Total = new JLabel();

    // SAVED ORDER MANAGEMENT
    private final UITable SavedOrders = new UITable(new String[]{
            "Order ID", "Customer", "Date", "Status", "Total (PHP)",
            "Balance (PHP)", "Payment Status"});
    private final UISearchBar Search = new UISearchBar("Search order ID or customer");
    private final JComboBox<String> StatusFilter = new JComboBox<>();
    private final JButton Advance = new UIButton("Advance Status", UIButton.Type.PRIMARY);
    private final JLabel Selection = new JLabel("Select an order to manage its status.");
    private final HistoryManager HistoryController;
    private final ReceiptManager ReceiptController;

    public OrderPanel(CustomerManager Customers, ServiceManager Services, OrderManager Orders) {
        this(Customers, Services, Orders, new ReceiptManager(Orders));
    }

    public OrderPanel(CustomerManager Customers, ServiceManager Services, OrderManager Orders, ReceiptManager ReceiptController) {
        this.Customers = Customers; this.Services = Services; this.Orders = Orders;
        HistoryController = new HistoryManager(Orders);
        if (ReceiptController == null || !ReceiptController.usesOrderManager(Orders)) {
            throw new IllegalArgumentException("Receipt manager must use the same order manager.");
        }
        this.ReceiptController = ReceiptController;
        setLayout(new BorderLayout(12, 12));
        JPanel CreatePanel = new JPanel(new BorderLayout(12, 12));
        CreatePanel.setOpaque(false);
        setBackground(UITheme.BACKGROUND);
        setBorder(UITheme.createPadding(20));
        JPanel Top = new JPanel(new BorderLayout(8, 8));
        Top.setOpaque(false);
        JLabel Title = new JLabel("Orders — Laundry Item Recording");
        Title.setFont(UITheme.TITLE_FONT);
        Top.add(Title, BorderLayout.NORTH);
        JPanel Fields = new JPanel(new GridLayout(0, 2, 8, 8));
        Fields.setOpaque(false);
        field(Fields, "Customer", CustomerBox);
        field(Fields, "Service", ServiceBox);
        field(Fields, "Item description", Description);
        field(Fields, "Quantity (pieces)", Quantity);
        field(Fields, "Weight (kg)", Weight);
        Top.add(Fields, BorderLayout.CENTER);
        JPanel Actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        Actions.setOpaque(false);
        UIButton Add = new UIButton("Add Item", UIButton.Type.PRIMARY);
        UIButton Remove = new UIButton("Remove Item", UIButton.Type.SECONDARY);
        Actions.add(Add); Actions.add(Remove);
        Top.add(Actions, BorderLayout.SOUTH);
        CreatePanel.add(Top, BorderLayout.NORTH);
        Table.setRowHeight(UITheme.TABLE_ROW_HEIGHT);
        CreatePanel.add(new JScrollPane(Table), BorderLayout.CENTER);
        JPanel Bottom = new JPanel(new BorderLayout()); Bottom.setOpaque(false);
        UIButton Save = new UIButton("Save Order", UIButton.Type.PRIMARY);
        Bottom.add(Total, BorderLayout.CENTER); Bottom.add(Save, BorderLayout.EAST);
        CreatePanel.add(Bottom, BorderLayout.SOUTH);
        JTabbedPane Tabs = new JTabbedPane();
        Tabs.setFont(UITheme.LABEL_FONT);
        Tabs.addTab("Create Order", CreatePanel);
        Tabs.addTab("Manage Orders", createManagementPanel());
        add(Tabs, BorderLayout.CENTER);
        Tabs.addChangeListener(e -> { reloadChoices(); refreshSavedOrders(); });
        CustomerBox.setRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> l,Object v,int i,boolean s,boolean f) {
                return super.getListCellRendererComponent(l,v instanceof Customer ? ((Customer)v).getCustomerId()+" - "+((Customer)v).getName():v,i,s,f);
            }
        });
        ServiceBox.setRenderer(new DefaultListCellRenderer() {
            public Component getListCellRendererComponent(JList<?> l,Object v,int i,boolean s,boolean f) {
                if(v instanceof LaundryService) { LaundryService a=(LaundryService)v; v=a.getServiceName()+" - PHP "+a.getRate()+" / "+(a.getPricingType()==LaundryService.PricingType.PER_KILO?"kg":"item"); }
                return super.getListCellRendererComponent(l,v,i,s,f);
            }
        });
        Add.addActionListener(e -> attempt(() -> {
            LaundryService Service = (LaundryService) ServiceBox.getSelectedItem();
            if(Service==null) throw new IllegalArgumentException("Select a service.");
            int Qty = Quantity.getText().trim().isEmpty()?0:Integer.parseInt(Quantity.getText().trim());
            double Kg = Weight.getText().trim().isEmpty()?0:Double.parseDouble(Weight.getText().trim());
            Items.add(new LaundryItem(Description.getText(), Qty, Kg, Service));
            Description.setText(""); Quantity.setText(""); Weight.setText(""); refresh();
        }));
        Remove.addActionListener(e -> { int i=Table.getSelectedRow(); if(i>=0) { Items.remove(i); refresh(); } });
        Save.addActionListener(e -> attempt(() -> {
            Customer Customer = (Customer) CustomerBox.getSelectedItem();
            if(Customer==null) throw new IllegalArgumentException("Select a customer.");
            if (Customers.findCustomerById(Customer.getCustomerId()) != Customer)
                throw new IllegalArgumentException("Select an existing customer.");
            for (LaundryItem Item : Items) {
                LaundryService Service = Item.getService();
                if (Services.findServiceById(Service.getServiceId()) != Service || !Service.isActive())
                    throw new IllegalArgumentException("Remove items using unavailable services before saving.");
            }
            LaundryOrder Order = Orders.createOrder(Customer, Items);
            Items.clear(); refresh(); refreshSavedOrders();
            JOptionPane.showMessageDialog(this,"Order #"+Order.getOrderId()+" saved.");
        }));
        addHierarchyListener(e -> { if((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED)!=0 && isShowing()) { reloadChoices(); refreshSavedOrders(); } });
        reloadChoices(); refresh(); refreshSavedOrders();
    }
    // BUILD SAVED ORDER MANAGEMENT INTERFACE
    private JPanel createManagementPanel() {
        JPanel Panel = new JPanel(new BorderLayout(12, 12));
        Panel.setBackground(UITheme.BACKGROUND);
        Panel.setBorder(UITheme.createPadding(12));
        JPanel Filters = new JPanel(new BorderLayout(8, 8));
        Filters.setOpaque(false);
        StatusFilter.addItem("All Statuses");
        for (String Status : Orders.getSupportedStatuses()) StatusFilter.addItem(Status);
        Filters.add(Search, BorderLayout.CENTER);
        Filters.add(StatusFilter, BorderLayout.EAST);
        Panel.add(Filters, BorderLayout.NORTH);
        Panel.add(SavedOrders, BorderLayout.CENTER);

        JPanel Bottom = new JPanel(new BorderLayout(8, 8));
        Bottom.setOpaque(false);
        JPanel Actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        Actions.setOpaque(false);
        UIButton Refresh = new UIButton("Refresh", UIButton.Type.SECONDARY);
        UIButton Details = new UIButton("View Details", UIButton.Type.SECONDARY);
        Actions.add(Refresh);
        Actions.add(Details);
        Actions.add(Advance);
        Bottom.add(Selection, BorderLayout.NORTH);
        Bottom.add(Actions, BorderLayout.SOUTH);
        Panel.add(Bottom, BorderLayout.SOUTH);

        Search.addSearchListener(e -> refreshSavedOrders());
        Search.addClearListener(e -> refreshSavedOrders());
        StatusFilter.addActionListener(e -> refreshSavedOrders());
        Refresh.addActionListener(e -> refreshSavedOrders());
        SavedOrders.getTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateSelection();
        });
        Details.addActionListener(e -> attempt(() -> {
            LaundryOrder Order = getSelectedOrder();
            if (Order == null) throw new IllegalArgumentException("Select an order first.");
            OrderDetailsDialog.showOrderDetails(this, HistoryController, ReceiptController, Order.getOrderId());
            refreshSavedOrders();
        }));
        Advance.addActionListener(e -> attempt(this::advanceStatus));
        Advance.setEnabled(false);
        return Panel;
    }

    // RETRIEVE CURRENT RECORDS FROM SHARED ORDER MANAGER
    public void refreshSavedOrders() {
        LaundryOrder Selected = getSelectedOrder();
        int SelectedId = Selected == null ? -1 : Selected.getOrderId();
        SavedOrders.clearRows();
        String Filter = (String) StatusFilter.getSelectedItem();
        List<LaundryOrder> Records = Orders.searchOrders(Search.getSearchText());
        Records.sort((A, B) -> Integer.compare(B.getOrderId(), A.getOrderId()));
        for (LaundryOrder Order : Records) {
            if (Filter != null && !"All Statuses".equals(Filter) && !Filter.equals(Order.getStatus())) continue;
            int Id = Order.getOrderId();
            SavedOrders.addRow(new Object[]{Id, Order.getCustomer().getName(),
                    Order.getOrderDate(), Order.getStatus(), Order.getTotalAmount(),
                    Orders.getOutstandingBalance(Id), Orders.getPaymentStatus(Id)});
        }
        JTable SavedTable = SavedOrders.getTable();
        for (int Row = 0; Row < SavedTable.getRowCount(); Row++) {
            if (Integer.valueOf(SelectedId).equals(SavedTable.getValueAt(Row, 0))) {
                SavedTable.setRowSelectionInterval(Row, Row);
                break;
            }
        }
        updateSelection();
    }

    // FIND SELECTED ORDER USING ITS UNIQUE ID
    private LaundryOrder getSelectedOrder() {
        Object Id = SavedOrders.getSelectedValue(0);
        return Id instanceof Integer ? Orders.findOrderById((Integer) Id) : null;
    }

    // DETERMINE NEXT STATUS USING EXISTING BUSINESS LOGIC
    private String getNextStatus(LaundryOrder Order) {
        if (Order == null) return null;
        for (String Status : Orders.getSupportedStatuses()) {
            if (Orders.isValidTransition(Order.getStatus(), Status)) return Status;
        }
        return null;
    }

    private void updateSelection() {
        LaundryOrder Order = getSelectedOrder();
        String Next = getNextStatus(Order);
        Advance.setEnabled(Next != null);
        Advance.setText(Next == null ? "Advance Status" : "Mark " + Next);
        Selection.setText(Order == null ? "Select an order to manage its status."
                : "Order #" + Order.getOrderId() + " | " + Order.getStatus()
                + " | " + Orders.getPaymentStatus(Order.getOrderId()));
    }

    // ADVANCE ONE STATUS AT A TIME
    private void advanceStatus() {
        LaundryOrder Order = getSelectedOrder();
        String Next = getNextStatus(Order);
        if (Next == null) throw new IllegalStateException("No further status transition is available.");
        int Id = Order.getOrderId();
        if (OrderManager.RELEASED.equals(Next) && !OrderManager.PAID.equals(Orders.getPaymentStatus(Id))) {
            UIDialog.showWarning(this, "Full payment is required before releasing this order.");
            return;
        }
        if (!UIDialog.showConfirmation(this, "Update Order Status",
                "Change order #" + Id + " to " + Next + "?")) return;
        if (!Orders.updateOrderStatus(Id, Next))
            throw new IllegalStateException("The order status could not be updated.");
        refreshSavedOrders();
        UIDialog.showSuccess(this, "Order #" + Id + " updated to " + Next + ".");
    }

    private void field(JPanel Panel,String Name,JComponent Input) { Panel.add(new JLabel(Name)); Panel.add(Input); }
    private void attempt(Runnable Action) { try { Action.run(); } catch(IllegalArgumentException | IllegalStateException Error) { JOptionPane.showMessageDialog(this,Error.getMessage(),"Invalid input",JOptionPane.ERROR_MESSAGE); } }
    private void reloadChoices() {
        Customer C=(Customer)CustomerBox.getSelectedItem(); LaundryService S=(LaundryService)ServiceBox.getSelectedItem();
        CustomerBox.removeAllItems(); for(Customer a:Customers.getAllCustomers()) CustomerBox.addItem(a);
        ServiceBox.removeAllItems(); for(LaundryService a:Services.getAvailableServices()) ServiceBox.addItem(a);
        if(Customers.getAllCustomers().contains(C)) CustomerBox.setSelectedItem(C);
        if(Services.getAvailableServices().contains(S)) ServiceBox.setSelectedItem(S);
    }
    private void refresh() {
        Rows.setRowCount(0); double Charge=0, Kg=0; long Qty=0;
        for(LaundryItem a:Items) { Rows.addRow(new Object[]{a.getItemDescription(),a.getService().getServiceName(),a.getQuantity(),a.getWeight(),String.format("%.2f",a.calculateCharge())}); Charge+=a.calculateCharge(); Kg+=a.getWeight(); Qty+=a.getQuantity(); }
        Total.setText(String.format("%d pieces | %.2f kg | Total: PHP %.2f",Qty,Kg,Charge));
    }
}