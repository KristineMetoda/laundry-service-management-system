package test;

import model.*;
import manager.*;
import view.MainFrame;
import java.time.LocalDate;
import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;

/** Regression checks for Issue #27. Run with a graphical display. */
public class SystemRegressionTest {
    private static int Passed, Failed;
    private static void check(boolean Condition, String Description) {
        if (Condition) { Passed++; System.out.println("PASS: " + Description); }
        else { Failed++; System.out.println("FAIL: " + Description); }
    }
    private static void reject(Runnable Action, String Description) {
        try { Action.run(); check(false, Description); }
        catch (IllegalArgumentException | IllegalStateException Error) { check(true, Description); }
    }
    private static void run(String Name, Runnable Action) {
        try { Action.run(); }
        catch (RuntimeException | AssertionError Error) { check(false, Name + ": " + Error); }
    }
    private static Customer customer() { return new Customer(1,"Regression Customer","09171234567","Cebu"); }
    private static LaundryService service() { return new LaundryService(1,"Wash",100,"Wash",LaundryService.Category.WASHING); }
    private static java.util.List<Component> components(Component Root) {
        java.util.List<Component> Result = new ArrayList<>();
        Result.add(Root);
        if (Root instanceof Container Parent) for (Component Child : Parent.getComponents()) Result.addAll(components(Child));
        return Result;
    }
    private static void gui() {
        MainFrame Frame = new MainFrame();
        try {
            Frame.setVisible(true);
            check(Frame.isShowing(), "Application window opens");
            check(Frame.getCurrentPage().equals("Dashboard"), "Default dashboard");
            OrderManager Manager = Frame.getOrderManager();
            LaundryOrder Order = Manager.createOrder(customer(),service(),5);
            Manager.recordPayment(Order.getOrderId(),200,"Cash");
            for (int[] Size : new int[][]{{1200,750},{950,600}}) {
                Frame.setSize(Size[0],Size[1]);
                String Dimensions = Size[0]+"x"+Size[1];
                for (String Page : new String[]{"Dashboard","Customers","Laundry Services","Orders","Payments","History","Reports"}) {
                    JButton Button = components(Frame).stream().filter(C -> C instanceof JButton B && B.isShowing() && B.getText().equals(Page)).map(C -> (JButton) C).findFirst().orElseThrow();
                    Button.doClick(0); Frame.validate();
                    check(Frame.getCurrentPage().equals(Page), Page+" navigation at "+Dimensions);
                    if (Page.equals("History")) {
                        for (String Column : new String[]{"Order ID","Payment ID"}) {
                            JTable Table = components(Frame).stream().filter(C -> C instanceof JTable T && T.isShowing() && T.getColumnName(0).equals(Column)).map(C -> (JTable) C).findFirst().orElseThrow();
                            JViewport Viewport = (JViewport) SwingUtilities.getAncestorOfClass(JViewport.class,Table);
                            check(Viewport != null && Viewport.getExtentSize().height >= Table.getRowHeight(), "BUG-27-00"+(Size[0]==1200?1:2)+" "+Column+" viewport at "+Dimensions);
                            if (Column.equals("Order ID")) { check(Table.getRowCount()>0,"History order populated"); if(Table.getRowCount()>0) Table.setRowSelectionInterval(0,0); }
                            else check(Table.getRowCount()>0,"History payment populated");
                        }
                    }
                    for (Component C : components(Frame)) if(C instanceof JTabbedPane Tabs && Tabs.isShowing()) {
                        for(int Index=0;Index<Tabs.getTabCount();Index++){Tabs.setSelectedIndex(Index);Frame.validate();check(Tabs.getSelectedComponent().isShowing(),Tabs.getTitleAt(Index)+" tab at "+Dimensions);}
                        Tabs.setSelectedIndex(0);
                    }
                }
            }
        } finally { Frame.dispose(); }
    }
    public static void main(String[] Args) throws Exception {
        run("Order restrictions", () -> {
            OrderManager Manager = new OrderManager(); LaundryOrder Order = Manager.createOrder(customer(),service(),5); int Id=Order.getOrderId();
            reject(()->Order.setStatus("Released"),"BUG-27-010 direct release blocked");
            check(Order.getStatus().equals("Received"),"Rejected status preserves order");
            check(Manager.updateOrderStatus(Id,"Washing"),"Normal washing transition");
            check(!Manager.deleteOrder(Id),"BUG-27-003 processing deletion blocked");
            check(Manager.updateOrderStatus(Id,"Ready for Pickup"),"Normal ready transition");
            check(!Manager.updateOrderStatus(Id,"Released"),"Unpaid release blocked");
            Manager.recordPayment(Id,500,"Cash");
            check(Manager.updateOrderStatus(Id,"Released"),"Normal paid release");
            check(!Manager.updateExpectedCompletionDate(Id,LocalDate.now().plusDays(5)),"BUG-27-004 released date blocked");
            reject(()->Order.setExpectedCompletionDate(LocalDate.now().plusDays(5)),"BUG-27-004 direct date blocked");
        });
        run("Charge validation",()->{
            reject(()->new LaundryService(2,"Tiny",0.001,"Tiny",LaundryService.Category.OTHER),"BUG-27-005 rate precision");
            reject(()->new OrderManager().createOrder(customer(),service(),0.000001),"BUG-27-005 zero rounded order");
            reject(()->new LaundryItem("Huge",1,1e20,service()).calculateCharge(),"BUG-27-006 huge charge rejected");
            check(new LaundryItem("Normal",1,2.5,service()).calculateCharge()==250,"Normal charge preserved");
        });
        run("Payment integrity",()->{
            OrderManager Manager=new OrderManager(); int Id=Manager.createOrder(customer(),service(),5).getOrderId();
            Payment First=Manager.recordPayment(Id,200.01,"Cash");
            check(Manager.getOutstandingBalance(Id)==299.99,"Accurate installment balance");
            Manager.recordPayment(Id,299.99,"GCash");
            reject(()->First.setPaymentStatus("Typo"),"BUG-27-007 invalid status");
            First.setPaymentStatus("Pending");
            reject(()->Manager.recordPayment(Id,200.01,"Cash"),"BUG-27-008 pending reservation blocks overpayment");
            First.setPaymentStatus("Completed");
            check(Manager.getTotalPaid(Id)==500,"BUG-27-008 restored total correct");
            check(Manager.getOutstandingBalance(Id)==0,"Paid balance zero");
            check(Manager.getAllPayments().size()==2,"No duplicate payment recorded");
            check(Manager.getTotalCollectedRevenue()==500,"Revenue remains accurate");
        });
        run("Payment identifiers",()->{
            OrderManager Manager=new OrderManager(); int Id=Manager.createOrder(customer(),service(),5).getOrderId();
            Manager.addPayment(new Payment(Integer.MAX_VALUE,Id,1,"Cash"));
            int Next=Manager.recordPayment(Id,1,"Cash").getPaymentId();
            check(Next>0 && Next!=Integer.MAX_VALUE,"BUG-27-009 safe payment ID");
        });
        run("Service identifiers",()->{
            ServiceManager Manager=new ServiceManager(); LaundryService First=Manager.addService("Wash",100,"Wash",LaundryService.Category.WASHING); LaundryService Second=Manager.addService("Dry",50,"Dry",LaundryService.Category.DRYING);
            reject(()->Second.setServiceId(First.getServiceId()),"BUG-27-011 service ID immutable");
            check(First.getServiceId()!=Second.getServiceId(),"Service IDs remain unique");
        });
        run("Customer identifiers",()->{
            CustomerManager Manager=new CustomerManager(); Manager.addCustomer(new Customer(Integer.MAX_VALUE,"Edge","09171234567","Cebu"));
            int Next=Manager.createCustomer("Next","09171234567","Cebu").getCustomerId();
            check(Next>0 && Next!=Integer.MAX_VALUE,"BUG-27-012 safe customer ID");
        });
        if(GraphicsEnvironment.isHeadless()) check(false,"GUI checks require a graphical display");
        else SwingUtilities.invokeAndWait(()->run("GUI regression",SystemRegressionTest::gui));
        System.out.println("TOTAL: "+Passed+" passed, "+Failed+" failed");
        System.exit(Failed==0?0:1);
    }
}
