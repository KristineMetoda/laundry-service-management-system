import model.Customer;
import model.LaundryService;
import model.LaundryOrder;
import model.Payment;
import manager.CustomerManager;
import manager.OrderManager;

public class BackendTest {

    public static void main(String[] args) {

        CustomerManager customerManager = new CustomerManager();
        OrderManager orderManager = new OrderManager();

        Customer customer = new Customer(
            1, "athena",
            "09123456789", "Cebu City"
        );

        customerManager.addCustomer(customer);

        LaundryService service = new LaundryService(
            1, "Wash and Dry", 30.0,
            "Regular laundry service"
        );

        LaundryOrder order = new LaundryOrder(
            101, customer, service, 5
        );

        orderManager.addOrder(order);

        Payment payment = new Payment(
            1, 101, 150.0, "Cash"
        );

        orderManager.addPayment(payment);

        System.out.println("LAUNDRY BACKEND TEST");
        System.out.println("--------------------");

        System.out.println(customer);
        System.out.println();

        System.out.println(order);
        System.out.println();

        System.out.println(payment);
        System.out.println();

        System.out.println("Total Customers: "
            + customerManager.getAllCustomers().size());

        System.out.println("Total Orders: "
            + orderManager.getAllOrders().size());

        System.out.println("Total Payments: "
            + orderManager.getAllPayments().size());

        System.out.println("\nBACKEND TEST COMPLETED!");
    }
}