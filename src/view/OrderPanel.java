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

    public OrderPanel(CustomerManager Customers, ServiceManager Services, OrderManager Orders) {
        this.Customers = Customers; this.Services = Services; this.Orders = Orders;
        setLayout(new BorderLayout(12, 12));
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
        add(Top, BorderLayout.NORTH);
        Table.setRowHeight(UITheme.TABLE_ROW_HEIGHT);
        add(new JScrollPane(Table), BorderLayout.CENTER);
        JPanel Bottom = new JPanel(new BorderLayout()); Bottom.setOpaque(false);
        UIButton Save = new UIButton("Save Order", UIButton.Type.PRIMARY);
        Bottom.add(Total, BorderLayout.CENTER); Bottom.add(Save, BorderLayout.EAST);
        add(Bottom, BorderLayout.SOUTH);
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
            LaundryOrder Order = Orders.createOrder(Customer, Items);
            Items.clear(); refresh();
            JOptionPane.showMessageDialog(this,"Order #"+Order.getOrderId()+" saved.");
        }));
        addHierarchyListener(e -> { if((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED)!=0 && isShowing()) reloadChoices(); });
        reloadChoices(); refresh();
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