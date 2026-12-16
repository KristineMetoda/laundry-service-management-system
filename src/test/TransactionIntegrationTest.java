package test;

import manager.*;
import model.*;
import view.*;
import java.time.LocalDate;
import javax.swing.*;
import java.lang.reflect.Field;

/** End-to-end transaction regression checks using isolated, fictitious records. */
public class TransactionIntegrationTest {
    private static int Passed;
    private static int Failed;

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        testPayments();
        SwingUtilities.invokeAndWait(() -> {
            try {
                testSharedReceiptsAndHistory();
                testFinancialReports();
            } catch (Exception Error) {
                throw new IllegalStateException("Integration setup failed", Error);
            }
        });
        System.out.println("TOTAL: " + Passed + " passed, " + Failed + " failed");
        if (Failed > 0) throw new AssertionError("Transaction integration failed");
    }

    private static void check(boolean Condition, String Description) {
        if (Condition) { Passed++; System.out.println("PASS: " + Description); }
        else { Failed++; System.out.println("FAIL: " + Description); }
    }
    private static void check(String Description, boolean Condition) {
        check(Condition, Description);
    }
    private static void reject(Runnable Action, String Description) {
        try { Action.run(); }
        catch (IllegalArgumentException Expected) { check(true, Description); return; }
        check(false, Description);
    }
    private static ReceiptManager receipt(Object Panel) throws Exception {
        Field ManagerField = Panel.getClass().getDeclaredField("ReceiptController");
        ManagerField.setAccessible(true);
        return (ReceiptManager) ManagerField.get(Panel);
    }
    private static String label(Object Panel, String Name) throws Exception {
        Field LabelField = Panel.getClass().getDeclaredField(Name);
        LabelField.setAccessible(true);
        return ((JLabel) LabelField.get(Panel)).getText();
    }
    // PAYMENT VALIDATION AND PRECISION
    private static void testPayments() {

 OrderManager m=new OrderManager(); Customer c=new Customer(1,"Sample Customer","09171234567","Cebu"); LaundryService s=new LaundryService(1,"Wash",100,"Wash",LaundryService.Category.WASHING); int id=m.createOrder(c,s,1).getOrderId(); int other=m.createOrder(c,s,1).getOrderId();
 reject(()->m.recordPayment(id,.001,"Cash"), "Fractional centavo rejected");
        reject(()->m.recordPayment(id,100.001,"Cash"), "Fractional overpayment rejected");
        reject(()->m.recordPayment(id,Double.NaN,"Cash"), "NaN rejected");
        reject(()->m.recordPayment(id,0,"Cash"), "Zero rejected");
        reject(()->m.recordPayment(999,1,"Cash"), "Unknown order rejected");
        reject(()->m.recordPayment(id,1,"Unknown"), "Unknown method rejected");
        check(m.getAllPayments().isEmpty(), "Invalid payments leave ledger empty");
 Payment p=m.recordPayment(id,0.1,"Cash"); Payment q=m.recordPayment(id,0.1,"Cash");
        check(p.getPaymentId()!=q.getPaymentId(), "Equal installments have unique IDs");
        check(m.getTotalPaid(id)==0.2, "Exact paid total");
        check(m.getOutstandingBalance(id)==99.8, "Exact outstanding balance");
        check(m.getPaymentStatus(id).equals(OrderManager.PARTIALLY_PAID), "Partial status");
        reject(()->m.addPayment(p), "Duplicate payment ID rejected");
        reject(()->m.addPayment(new Payment(99,id,1,"Unknown")), "Invalid imported method rejected");
        reject(()->m.recordPayment(id,99.81,"Cash"), "Overpayment rejected");
        check(m.getAllPayments().size()==2, "Rejected payments leave ledger unchanged");
        check(m.getTotalPaid(other)==0, "Other order unaffected");
        m.recordPayment(id,99.8,"Cash");
        check(m.getOutstandingBalance(id)==0, "Final balance zero");
        check(m.getPaymentStatus(id).equals(OrderManager.PAID), "Paid status");
        check(m.getTotalCollectedRevenue()==100, "Total collected exact");
        reject(()->m.recordPayment(id,.01,"Cash"), "Payment after settlement rejected");
        check(m.getAllPayments().size()==3, "Exactly three successful payments"); 
    }
    // SHARED RECEIPTS AND TRANSACTION HISTORY
    private static void testSharedReceiptsAndHistory() throws Exception {
CustomerManager c=new CustomerManager(); ServiceManager s=new ServiceManager(); OrderManager o=new OrderManager(); ReceiptManager r=new ReceiptManager(o);
 PaymentsPanel p=new PaymentsPanel(o,r); HistoryPanel h=new HistoryPanel(o,r); OrderPanel v=new OrderPanel(c,s,o,r);
 check(receipt(p)==r,"Payments shares receipts");
        check(receipt(h)==r,"History shares receipts");
        check(receipt(v)==r,"Orders shares receipts");
 Customer customer=c.createCustomer("Sample Customer","09171234567","Cebu City"); LaundryService service=s.addService("Wash",50,"Wash",LaundryService.Category.WASHING,LaundryService.PricingType.PER_KILO); int id=o.createOrder(customer,service,4).getOrderId();
 o.recordPayment(id,50,"Cash"); Receipt first=receipt(p).generateReceipt(id);
        check(receipt(h).findReceiptById(first.getReceiptId())==first,"History retrieves payment receipt");
        check(receipt(v).getLatestReceipt(id)==first,"Orders retrieves latest receipt");
 o.recordPayment(id,150,"Cash"); Receipt second=receipt(h).generateReceipt(id);
        check(second.getAmountPaid()==200 && second.getRemainingBalance()==0,"Updated receipt accurate");
        check(first.getAmountPaid()==50 && first.getRemainingBalance()==150,"Original snapshot unchanged");
        check(receipt(p).getReceiptsByOrderId(id).size()==2,"Shared collection retains both snapshots");
        check(o.getPaymentsByOrderId(id).size()==2,"Receipt generation does not add payments");
        check(o.getTotalCollectedRevenue()==200,"Revenue unchanged by receipt generation");
 try{new PaymentsPanel(o,new ReceiptManager(new OrderManager()));throw new AssertionError();}catch(IllegalArgumentException e){check(true,"Mismatched payment manager rejected");}
 try{new HistoryPanel(o,null);throw new AssertionError();}catch(IllegalArgumentException e){check(true,"Missing receipt manager rejected");}
 try{new OrderPanel(c,s,o,new ReceiptManager(new OrderManager()));throw new AssertionError();}catch(IllegalArgumentException e){check(true,"Mismatched order manager rejected");}
 
 HistoryManager history = new HistoryManager(o);
 check(history.findOrderById(id).getCustomer() == customer, "History associates correct customer");
 check(history.getPaymentsByOrderId(id).size() == 2, "History includes both installments");
 check(history.getTotalPaid(id) == 200, "History paid total agrees with receipt");
 check(history.getOutstandingBalance(id) == 0, "History balance agrees with receipt");
 check(history.getPaymentStatus(id).equals(OrderManager.PAID), "History paid status agrees with receipt");
 check(history.getTotalCollected() == 200, "History revenue agrees with ledger");

    }
    // DATE-BASED REPORTING AND DASHBOARD REFRESH
    private static void testFinancialReports() throws Exception {
OrderManager m=new OrderManager(); DailySummaryManager d=new DailySummaryManager(m); SalesRevenueManager s=new SalesRevenueManager(m); ReceiptManager r=new ReceiptManager(m); LocalDate today=LocalDate.now(), yesterday=today.minusDays(1);
 Customer c=new Customer(1,"Sample Customer","09171234567","Cebu"); LaundryService svc=new LaundryService(1,"Wash",100,"Wash",LaundryService.Category.WASHING);
 LaundryOrder a=m.createOrder(c,svc,1); LaundryOrder b=new LaundryOrder(99,c,svc,1){public LocalDate getOrderDate(){return yesterday;}};m.addOrder(b);
 DashboardPanel dashboard=new DashboardPanel(m); DailySummaryPanel daily=new DailySummaryPanel(m); SalesRevenuePanel sales=new SalesRevenuePanel(m);sales.setDateRange(today,today);
 check("Unpaid sales excluded from revenue",d.getTotalCollected(today)==0 && s.getActualRevenue(today,today)==0);
 m.recordPayment(a.getOrderId(),.1,"Cash");
        m.recordPayment(a.getOrderId(),.2,"Cash");
        m.recordPayment(b.getOrderId(),25.01,"Cash");
 Receipt receipt=r.generateReceipt(a.getOrderId());
 check("Exact installment sum",m.getTotalPaid(a.getOrderId())==.3);
        check("Exact outstanding",m.getOutstandingBalance(a.getOrderId())==99.7);
 check("Daily revenue includes earlier order payment",d.generateTodaySummary().getTotalCollected()==25.31);
        check("Daily sales use order date",d.getTotalOrderValue(today)==100);
        check("Daily outstanding uses order date",d.getTotalOutstanding(today)==99.7);
        check("Daily count",d.getTotalPaymentTransactions(today)==3);
 check("Sales report revenue",s.generateReport(today,today).getActualRevenue()==25.31);
        check("Sales report total sales",s.getTotalSales(today,today)==100);
        check("Sales report outstanding",s.getOutstandingBalance(today,today)==99.7);
        check("Prior date has no collections",s.getActualRevenue(yesterday,yesterday)==0);
        check("Multi-day sales",s.generateReport(yesterday,today).getTotalSales()==200);
        check("Multi-day outstanding",s.generateReport(yesterday,today).getOutstandingBalance()==174.69);
 check("Receipt paid and balance",receipt.getAmountPaid()==.3 && receipt.getRemainingBalance()==99.7);
        check("Receipt does not add payment",m.getAllPayments().size()==3);
        check("All-time collections",m.getTotalCollectedRevenue()==25.31);
 dashboard.refreshDashboard();daily.refreshSummary();sales.refreshReport();
        check("Dashboard refreshed",label(dashboard,"DailyRevenueLabel").equals("₱25.31"));
        check("Daily panel refreshed",label(daily,"TotalCollectedLabel").equals("₱25.31"));
        check("Sales panel refreshed",label(sales,"ActualRevenueLabel").equals("₱25.31"));
 m.recordPayment(a.getOrderId(),99.7,"Cash");dashboard.refreshDashboard();daily.refreshSummary();sales.refreshReport();
        check("All three screens reflect final payment",label(dashboard,"DailyRevenueLabel").equals("₱125.01")&&label(daily,"TotalCollectedLabel").equals("₱125.01")&&label(sales,"ActualRevenueLabel").equals("₱125.01"));
        check("Paid order balance zero",d.getTotalOutstanding(today)==0 && s.getOutstandingBalance(today,today)==0);
        check("Old receipt unchanged",receipt.getRemainingBalance()==99.7);
    }
}
