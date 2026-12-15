package test;

import java.awt.Component;
import java.awt.Container;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import manager.*;
import model.*;
import view.DashboardPanel;

public class CoreIntegrationTest {
    private static int Passed;
    private static int Failed;

    public static void main(String[] args) throws Exception {
        CustomerManager Customers = new CustomerManager();
        ServiceManager Services = new ServiceManager();
        OrderManager Orders = new OrderManager();
        HistoryManager History = new HistoryManager(Orders);
        ReceiptManager Receipts = new ReceiptManager(Orders);
        DailySummaryManager Daily = new DailySummaryManager(Orders);
        SalesRevenueManager Revenue = new SalesRevenueManager(Orders);
        LocalDate Today = LocalDate.now();

        // CUSTOMER AND SERVICE REGISTRATION
        Customer CustomerRecord = Customers.createCustomer("Maria Santos", "09171234567", "Cebu City");
        int CustomerId = CustomerRecord.getCustomerId();
        check(Customers.findCustomerById(CustomerId) == CustomerRecord, "Registered customer retrieved");
        LaundryService Wash = Services.addService("Wash", 50, "Regular wash", LaundryService.Category.WASHING, LaundryService.PricingType.PER_KILO);
        LaundryService Iron = Services.addService("Iron", 30, "Ironing", LaundryService.Category.IRONING, LaundryService.PricingType.PER_ITEM);
        check(Services.getAvailableServices().size() == 2, "Both services available");
        check(Services.findServiceById(Wash.getServiceId()) == Wash, "Service lookup");

        // MIXED PRICING AND ORDER CREATION
        LaundryItem Clothes = new LaundryItem("Clothes", 0, 5, Wash);
        LaundryItem Shirts = new LaundryItem("Shirts", 3, 0, Iron);
        amount(250, Clothes.calculateCharge(), "Weight-based charge");
        amount(90, Shirts.calculateCharge(), "Quantity-based charge");
        LaundryOrder Order = Orders.createOrder(CustomerRecord, List.of(Clothes, Shirts));
        int Id = Order.getOrderId();
        check(Orders.findOrderById(Id) == Order, "Saved order retrieved");
        check(Order.getCustomer() == CustomerRecord, "Order linked to registered customer");
        check(Order.getItems().size() == 2, "Both laundry items saved");
        amount(5, Order.getWeight(), "Total weight");
        amount(340, Order.getTotalAmount(), "Combined order charge");
        check(OrderManager.RECEIVED.equals(Order.getStatus()), "Initial status Received");
        check(Orders.getStatusHistory(Id).size() == 1, "Initial status recorded");
        check(!Customers.deleteCustomer(CustomerId, Orders), "Referenced customer protected from deletion");
        rejects(() -> Clothes.setWeight(8), "Saved item cannot be edited");
        check(Services.updateService(Wash.getServiceId(), "Wash", 60, "Regular wash", LaundryService.Category.WASHING), "Service rate updated");
        amount(340, Order.getTotalAmount(), "Existing order retains saved rate");
        LaundryOrder Second = Orders.createOrder(CustomerRecord, Wash, 2);
        amount(120, Second.getTotalAmount(), "New order uses updated rate");
        check(Second.getOrderId() != Id, "Unique order IDs");
        check(Services.deactivateService(Iron.getServiceId()), "Service deactivated");
        check(!Services.getAvailableServices().contains(Iron), "Inactive service excluded from selection");
        rejects(() -> new LaundryItem("Invalid", 1, 0, Iron), "Inactive service rejected");
        rejects(() -> Orders.createOrder(CustomerRecord, List.of()), "Empty order rejected");
        rejects(() -> new LaundryItem("Invalid", 0, 0, Wash), "Zero weight rejected");
        check(Orders.getAllOrders().size() == 2, "Invalid orders did not add records");

        // STATUS AND PAYMENT WORKFLOW
        check(!Orders.updateOrderStatus(Id, OrderManager.READY_FOR_PICKUP), "Cannot skip status");
        check(Orders.updateOrderStatus(Id, OrderManager.WASHING), "Received to Washing");
        check(!Orders.updateOrderStatus(Id, OrderManager.RECEIVED), "Cannot reverse status");
        check(Orders.updateOrderStatus(Id, OrderManager.READY_FOR_PICKUP), "Washing to Ready for Pickup");
        check(!Orders.updateOrderStatus(Id, OrderManager.RELEASED), "Unpaid release rejected");
        check(Orders.getStatusHistory(Id).size() == 3, "Rejected transitions do not alter history");
        amount(340, Orders.getOutstandingBalance(Id), "Initial outstanding balance");
        Receipt Before = Receipts.generateReceipt(Id);
        check(OrderManager.UNPAID.equals(Before.getPaymentStatus()), "Unpaid receipt status");
        Orders.recordPayment(Id, 100, "Cash");
        check(OrderManager.PARTIALLY_PAID.equals(Orders.getPaymentStatus(Id)), "Partial payment status");
        amount(240, Orders.getOutstandingBalance(Id), "Partial payment balance");
        check(!Orders.updateOrderStatus(Id, OrderManager.RELEASED), "Partial payment release rejected");
        rejects(() -> Orders.recordPayment(Id, 241, "Cash"), "Overpayment rejected");
        rejects(() -> Orders.recordPayment(Id, 0, "Cash"), "Zero payment rejected");
        check(Orders.getPaymentsByOrderId(Id).size() == 1, "Invalid payments not recorded");
        Orders.recordPayment(Id, 240, "GCash");
        check(OrderManager.PAID.equals(Orders.getPaymentStatus(Id)), "Full payment status");
        amount(0, Orders.getOutstandingBalance(Id), "Fully paid balance");
        check(Orders.updateOrderStatus(Id, OrderManager.RELEASED), "Fully paid release allowed");
        check(!Orders.updateOrderStatus(Id, OrderManager.WASHING), "Released order cannot reverse");
        check(Orders.getStatusHistory(Id).size() == 4, "Complete status history");
        check(!Orders.deleteOrder(Id), "Paid order protected from deletion");

        // RECEIPTS, HISTORY AND REPORTS
        Receipt After = Receipts.generateReceipt(Id);
        amount(340, After.getTotalAmount(), "Receipt total");
        amount(340, After.getAmountPaid(), "Receipt payments");
        amount(0, After.getRemainingBalance(), "Receipt balance");
        check(OrderManager.RELEASED.equals(After.getOrderStatus()), "Receipt reflects release");
        check(After.getServiceDetails().size() == 2, "Receipt contains both services");
        check(After.getPaymentDetails().size() == 2, "Receipt contains both payments");
        amount(0, Before.getAmountPaid(), "Earlier receipt snapshot unchanged");
        check(History.getCustomerHistory(CustomerId).size() == 2, "Customer transaction history");
        check(History.getPaymentsByOrderId(Id).size() == 2, "Associated payment history");
        amount(340, History.getTotalCollected(), "History revenue");
        amount(120, History.getTotalOutstanding(), "History outstanding balance");
        DailySummary Summary = Daily.generateSummary(Today);
        SalesRevenueReport Report = Revenue.generateReport(Today, Today);
        check(Summary.getTotalOrders() == 2, "Daily order count");
        check(Summary.getReleasedOrders() == 1, "Daily released count");
        check(Summary.getReceivedOrders() == 1, "Daily received count");
        amount(460, Summary.getTotalOrderValue(), "Daily order value");
        amount(340, Summary.getTotalCollected(), "Daily actual collections");
        amount(120, Summary.getTotalOutstanding(), "Daily outstanding balance");
        amount(460, Report.getTotalSales(), "Sales report total");
        amount(340, Report.getActualRevenue(), "Revenue excludes unpaid order");
        amount(120, Report.getOutstandingBalance(), "Report outstanding balance");
        check(Report.getPaymentTransactions() == 2, "Report payment count");
        check(Report.getPaidOrders() == 1 && Report.getUnpaidOrders() == 1, "Report payment categories");

        // HEADLESS SWING DASHBOARD CHECKS ON THE EVENT DISPATCH THREAD
        SwingUtilities.invokeAndWait(() -> {
            DashboardPanel Dashboard = new DashboardPanel(Orders);
            Dashboard.refreshDashboard();
            JTable Table = findTable(Dashboard);
            check(Table != null && Table.getRowCount() == 2, "Dashboard shows both saved orders");
            check(Table != null && "Received".equals(Table.getValueAt(0, 3)), "Newest order appears first");
            check(Table != null && "Released".equals(Table.getValueAt(1, 3)), "Dashboard shows released status");
            check(hasLabel(Dashboard, "₱340.00"), "Dashboard displays actual daily revenue");
            Orders.recordPayment(Second.getOrderId(), 120, "Cash");
            Dashboard.refreshDashboard();
            check(hasLabel(Dashboard, "₱460.00"), "Dashboard reflects new payment after refresh");
            amount(460, Daily.generateSummary(Today).getTotalCollected(), "Daily report reflects new payment");
            amount(460, Revenue.generateReport(Today, Today).getActualRevenue(), "Revenue report reflects new payment");
            amount(0, History.getTotalOutstanding(), "History reflects settled balances");
        });
        System.out.println("TOTAL: " + Passed + " passed, " + Failed + " failed");
        if (Failed > 0) System.exit(1);
    }

    private static void check(boolean Result, String Name) {
        if (Result) Passed++; else Failed++;
        System.out.println((Result ? "PASS: " : "FAIL: ") + Name);
    }

    private static void amount(double Expected, double Actual, String Name) {
        check(Math.abs(Expected - Actual) < 0.001, Name);
    }

    private static void rejects(Runnable Action, String Name) {
        try { Action.run(); check(false, Name); }
        catch (IllegalArgumentException | IllegalStateException Expected) { check(true, Name); }
    }

    private static JTable findTable(Component Item) {
        if (Item instanceof JTable) return (JTable) Item;
        if (Item instanceof Container) {
            for (Component Child : ((Container) Item).getComponents()) {
                JTable Table = findTable(Child);
                if (Table != null) return Table;
            }
        }
        return null;
    }

    private static boolean hasLabel(Component Item, String Value) {
        if (Item instanceof JLabel && Value.equals(((JLabel) Item).getText())) return true;
        if (Item instanceof Container) {
            for (Component Child : ((Container) Item).getComponents()) {
                if (hasLabel(Child, Value)) return true;
            }
        }
        return false;
    }
}
