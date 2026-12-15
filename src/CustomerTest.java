import manager.CustomerManager;
import manager.OrderManager;
import model.Customer;

public class CustomerTest {

    public static void main(String[] args) {

        CustomerManager manager = new CustomerManager();
        OrderManager orderManager = new OrderManager();

        // Register customer
        Customer customer = manager.createCustomer(
            "Juan Dela Cruz",
            "09123456789",
            "Lapu-Lapu City"
        );

        System.out.println("CUSTOMER REGISTERED:");
        System.out.println(customer);

        // View customers
        System.out.println("\nALL CUSTOMERS:");
        for (Customer c : manager.getAllCustomers()) {
            System.out.println(c);
        }

        // Search customer
        System.out.println("\nSEARCH CUSTOMER:");
        System.out.println(
            manager.searchCustomerByName("Juan Dela Cruz")
        );

        // Update customer
        manager.updateCustomer(
            customer.getCustomerId(),
            "Juan Santos",
            "09987654321",
            "Cebu City"
        );

        System.out.println("\nUPDATED CUSTOMER:");
        System.out.println(
            manager.findCustomerById(customer.getCustomerId())
        );

        // Delete customer
        boolean deleted = manager.deleteCustomer(
            customer.getCustomerId(),
            orderManager
        );

        System.out.println("\nCUSTOMER DELETED: " + deleted);
    }
}