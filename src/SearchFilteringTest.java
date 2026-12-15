import manager.*;
import model.*;
import java.time.LocalDate;

public class SearchFilteringTest {

    public static void main(String[] args) {

        CustomerManager customerManager = new CustomerManager();
        ServiceManager serviceManager = new ServiceManager();
        OrderManager orderManager = new OrderManager();

        // CUSTOMER TESTING
        Customer customer1 = customerManager.createCustomer(
                "Juan Dela Cruz",
                "09123456789",
                "Lapu-Lapu City"
        );

        Customer customer2 = customerManager.createCustomer(
                "Maria Santos",
                "09987654321",
                "Cebu City"
        );

        System.out.println("===== CUSTOMER SEARCH =====");

        System.out.println("Search by name: Juan");

        for (Customer customer :
                customerManager.searchCustomers("Juan")) {
            System.out.println(customer);
        }

        System.out.println("\nSearch by phone:");

        for (Customer customer :
                customerManager.searchCustomers("09987654321")) {
            System.out.println(customer);
        }

        // SERVICE TESTING
        LaundryService service = serviceManager.addService(
                "Wash and Dry",
                150.0,
                "Washing and drying service",
                LaundryService.Category.WASH_AND_DRY
        );

        System.out.println("\n===== SERVICE SEARCH =====");

        for (LaundryService s :
                serviceManager.searchServices("Wash")) {
            System.out.println(s);
        }

        // ORDER TESTING
        LaundryOrder order1 = orderManager.createOrder(
                customer1, service, 5.0);

        LaundryOrder order2 = orderManager.createOrder(
                customer2, service, 3.0);

        System.out.println("\n===== ORDER SEARCH =====");

        for (LaundryOrder order :
                orderManager.searchOrders("Juan")) {
            System.out.println(
                    "Order ID: " + order.getOrderId()
                    + " | Customer: " + order.getCustomer().getName()
            );
        }

        // STATUS FILTERING
        orderManager.updateOrderStatus(
                order1.getOrderId(), "Washing");

        System.out.println("\n===== FILTER BY STATUS =====");

        for (LaundryOrder order :
                orderManager.getOrdersByStatus("Washing")) {
            System.out.println(
                    "Order ID: " + order.getOrderId()
                    + " | Status: " + order.getStatus()
            );
        }

        // DATE FILTERING
        System.out.println("\n===== FILTER BY DATE =====");

        LocalDate today = LocalDate.now();

        for (LaundryOrder order :
                orderManager.filterOrdersByDate(today, today)) {
            System.out.println(
                    "Order ID: " + order.getOrderId()
                    + " | Date: " + order.getOrderDate()
            );
        }

        // COMBINED FILTER
        System.out.println("\n===== COMBINED FILTER =====");

        for (LaundryOrder order :
                orderManager.filterOrders(
                        "Received", today, today)) {
            System.out.println(
                    "Order ID: " + order.getOrderId()
                    + " | Status: " + order.getStatus()
            );
        }

        // NO MATCHING RECORDS
        System.out.println("\n===== NO MATCHING RECORDS =====");

        if (customerManager.searchCustomers("Unknown").isEmpty()) {
            System.out.println("No matching customers found.");
        }

        if (serviceManager.searchServices("Unknown").isEmpty()) {
            System.out.println("No matching services found.");
        }

        if (orderManager.searchOrders("Unknown").isEmpty()) {
            System.out.println("No matching orders found.");
        }

        // CLEAR SEARCH
        System.out.println("\n===== CLEAR SEARCH =====");

        System.out.println(
                "All customers: "
                + customerManager.clearCustomerSearch().size()
        );

        System.out.println(
                "All services: "
                + serviceManager.clearServiceSearch().size()
        );

        System.out.println(
                "All orders: "
                + orderManager.clearOrderFilters().size()
        );

        System.out.println("\nSEARCH AND FILTER TESTING FINISHED.");
    }
}