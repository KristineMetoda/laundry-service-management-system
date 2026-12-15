import model.*;
import manager.*;

public class OrderStatusTest {

    public static void main(String[] args) {

        OrderManager manager = new OrderManager();

        Customer customer = new Customer(
            1, "Juan Dela Cruz", "09123456789", "Lapu-Lapu City"
        );

        LaundryService service = new LaundryService(
            1,
            "Wash and Dry",
            150.0,
            "Washing and drying service",
            LaundryService.Category.WASH_AND_DRY,
            LaundryService.PricingType.PER_KILO
        );

        LaundryOrder order = manager.createOrder(customer, service, 5.0);
        int orderId = order.getOrderId();

        System.out.println("NEW ORDER STATUS:");
        System.out.println(order.getStatus());

        System.out.println("\nRECEIVED TO WASHING:");
        System.out.println(manager.updateOrderStatus(orderId, "Washing"));

        System.out.println("\nWASHING TO READY FOR PICKUP:");
        System.out.println(manager.updateOrderStatus(orderId, "Ready for Pickup"));

        System.out.println("\nREADY FOR PICKUP TO RELEASED:");
        System.out.println(manager.updateOrderStatus(orderId, "Released"));

        System.out.println("\nTEST INVALID TRANSITION:");
        System.out.println(manager.updateOrderStatus(orderId, "Washing"));

        System.out.println("\nCURRENT ORDER STATUS:");
        System.out.println(order.getStatus());

        System.out.println("\nSEARCH RELEASED ORDERS:");
        for (LaundryOrder o : manager.getOrdersByStatus("Released")) {
            System.out.println("Order ID: " + o.getOrderId()
                    + " | Status: " + o.getStatus());
        }

        System.out.println("\nORDER STATUS HISTORY:");
        for (OrderManager.StatusHistoryEntry entry :
                manager.getStatusHistory(orderId)) {
            System.out.println(entry);
            System.out.println("--------------------");
        }

        System.out.println("\nSTATUS TESTING FINISHED.");
    }
}