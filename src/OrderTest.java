import manager.OrderManager;
import model.Customer;
import model.LaundryService;
import model.LaundryOrder;
import model.LaundryItem;
import model.Payment;

public class OrderTest {

    public static void main(String[] args) {

        OrderManager manager = new OrderManager();

        Customer customer = new Customer(
            1,
            "Juan Dela Cruz",
            "09123456789",
            "Lapu-Lapu City"
        );

        LaundryService service = new LaundryService(
            1,
            "Wash and Dry",
            150.00,
            "Washing and drying per kilo",
            LaundryService.Category.WASH_AND_DRY
        );

        // CREATE ORDER
        LaundryOrder order = manager.createOrder(
            customer, service, 5.0
        );

        System.out.println("ORDER CREATED:");
        System.out.println(order);

        // ADD LAUNDRY ITEM
        LaundryItem item = new LaundryItem(
            "T-shirts", 5, 2.0, service
        );

        order.addItem(item);

        System.out.println("\nLAUNDRY ITEMS:");
        for (LaundryItem laundryItem : order.getItems()) {
            System.out.println(laundryItem);
        }

        // VIEW ALL ORDERS
        System.out.println("\nALL ORDERS:");
        for (LaundryOrder o : manager.getAllOrders()) {
            System.out.println(o);
        }

        // SEARCH ORDER
        System.out.println("\nSEARCH ORDER:");
        System.out.println(manager.findOrderById(1));

        // SEARCH CUSTOMER
        System.out.println("\nSEARCH BY CUSTOMER:");
        for (LaundryOrder o : manager.findOrdersByCustomerId(1)) {
            System.out.println(o);
        }

        // UPDATE STATUS
        manager.updateOrderStatus(1, "Processing");

        System.out.println("\nUPDATED STATUS:");
        System.out.println(order.getStatus());

        // UPDATE COMPLETION DATE
        manager.updateExpectedCompletionDate(
            1, order.getOrderDate().plusDays(5)
        );

        System.out.println("\nUPDATED COMPLETION DATE:");
        System.out.println(order.getExpectedCompletionDate());

        // CHECK CUSTOMER ORDER
        System.out.println("\nCUSTOMER HAS ORDER:");
        System.out.println(manager.hasOrdersForCustomer(1));

        // ADD PAYMENT
        Payment payment = new Payment(
            1, 1, 750.00, "Cash"
        );

        manager.addPayment(payment);

        System.out.println("\nPAYMENT ADDED:");
        System.out.println(payment);

        // TEST ORDER DELETION WITH PAYMENT
        System.out.println("\nTEST DELETE ORDER WITH PAYMENT:");

        boolean deleted = manager.deleteOrder(1);

        System.out.println("Order deleted: " + deleted);

        // CHECK ORDER
        System.out.println("\nCHECK ORDER AFTER DELETE ATTEMPT:");
        System.out.println(manager.findOrderById(1));

        // VIEW PAYMENTS
        System.out.println("\nALL PAYMENTS:");
        for (Payment p : manager.getAllPayments()) {
            System.out.println(p);
        }
    }
}