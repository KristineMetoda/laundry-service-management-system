package test;

import manager.CustomerManager;
import manager.OrderManager;
import model.Customer;
import model.LaundryOrder;
import model.LaundryService;

public class CustomerManagementTest {
    private static int passed;
    private static void check(String name, boolean condition) {
        if (!condition) throw new AssertionError(name);
        System.out.println("PASS: " + name);
        passed++;
    }
    private static boolean rejects(Runnable action) {
        try { action.run(); return false; }
        catch (IllegalArgumentException expected) { return true; }
    }
    public static void main(String[] args) {
        CustomerManager customers = new CustomerManager();
        OrderManager orders = new OrderManager();
        Customer a = customers.createCustomer("Juan", "09123456789", "Cebu");
        Customer b = customers.createCustomer("Maria", "09234567890", "Mandaue");
        check("Unique IDs", a.getCustomerId() != b.getCustomerId());
        check("Duplicate ID rejected", rejects(() -> customers.addCustomer(a)));
        check("Invalid phone rejected", rejects(() -> customers.createCustomer("Test", "abc", "Cebu")));
        check("Invalid update rejected", rejects(() -> customers.updateCustomer(a.getCustomerId(), "Changed", "abc", "Cebu")));
        check("Invalid update preserves record", a.getName().equals("Juan"));
        LaundryService service = new LaundryService(1, "Wash", 50, "Test service", LaundryService.Category.values()[0]);
        LaundryOrder order = orders.createOrder(a, service, 2);
        check("Customer with order cannot be deleted", !customers.deleteCustomer(a.getCustomerId(), orders));
        check("Protected customer retained", customers.findCustomerById(a.getCustomerId()) == a);
        check("Customer update succeeds", customers.updateCustomer(a.getCustomerId(), "Juan Updated", "09123456789", "Talisay"));
        check("Order reference preserved", order.getCustomer() == a && order.getCustomer().getName().equals("Juan Updated") && orders.hasOrdersForCustomer(a.getCustomerId()));
        check("Customer without orders can be deleted", customers.deleteCustomer(b.getCustomerId(), orders));
        check("Deleted customer absent", customers.findCustomerById(b.getCustomerId()) == null);
        check("Nonexistent customer deletion rejected", !customers.deleteCustomer(b.getCustomerId(), orders));
        Customer c = customers.createCustomer("Pedro", "09345678901", "Cebu");
        check("Deleted ID not reused", c.getCustomerId() > b.getCustomerId());
        check("Null order manager rejected", rejects(() -> customers.deleteCustomer(a.getCustomerId(), null)));
        System.out.println("TOTAL PASSED: " + passed);
    }
}