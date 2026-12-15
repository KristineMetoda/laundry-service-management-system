import manager.OrderManager;
import model.Customer;
import model.LaundryService;
import model.LaundryOrder;
import model.Payment;

public class PaymentTest {

    public static void main(String[] args) {

        OrderManager manager = new OrderManager();

        Customer customer = new Customer(
                1, "Juan Dela Cruz",
                "09123456789", "Cebu City"
        );

        LaundryService service = new LaundryService(
                1, "Wash and Dry", 150,
                "Washing and drying",
                LaundryService.Category.WASH_AND_DRY
        );

        LaundryOrder order = manager.createOrder(
                customer, service, 5
        );

        System.out.println("===== PAYMENT TEST =====");

        System.out.println("Order ID: " + order.getOrderId());
        System.out.println("Order Total: ₱" + order.getTotalAmount());
        System.out.println("Initial Status: "
                + manager.getPaymentStatus(order.getOrderId()));
        System.out.println("Initial Balance: ₱"
                + manager.getOutstandingBalance(order.getOrderId()));

        // First payment
        Payment firstPayment = manager.recordPayment(
                order.getOrderId(), 300, "Cash"
        );

        System.out.println("\nFIRST PAYMENT:");
        System.out.println(firstPayment);

        System.out.println("Total Paid: ₱"
                + manager.getTotalPaid(order.getOrderId()));
        System.out.println("Remaining Balance: ₱"
                + manager.getOutstandingBalance(order.getOrderId()));
        System.out.println("Payment Status: "
                + manager.getPaymentStatus(order.getOrderId()));

        // Second payment
        manager.recordPayment(
                order.getOrderId(), 450, "GCash"
        );

        System.out.println("\nSECOND PAYMENT:");

        System.out.println("Total Paid: ₱"
                + manager.getTotalPaid(order.getOrderId()));
        System.out.println("Remaining Balance: ₱"
                + manager.getOutstandingBalance(order.getOrderId()));
        System.out.println("Payment Status: "
                + manager.getPaymentStatus(order.getOrderId()));

        // Test overpayment
        System.out.println("\nOVERPAYMENT TEST:");

        try {
            manager.recordPayment(
                    order.getOrderId(), 100, "Cash"
            );

            System.out.println("FAILED: Overpayment was accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("PASSED: " + e.getMessage());
        }

        // Revenue
        System.out.println("\nTOTAL COLLECTED REVENUE: ₱"
                + manager.getTotalCollectedRevenue());

        System.out.println("\n===== PAYMENT TEST FINISHED =====");
    }
}