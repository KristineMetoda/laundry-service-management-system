import model.*;
import manager.*;

import java.time.LocalDate;

public class OrderTest {

    public static void main(String[] args) {

        // =====================================
        // 1. CREATE CUSTOMER
        // =====================================

        Customer customer = new Customer(
            1,
            "Juan Dela Cruz",
            "09123456789",
            "Lapu-Lapu City"
        );

        System.out.println("CUSTOMER CREATED:");
        System.out.println(customer);

        // =====================================
        // 2. CREATE WASH AND DRY SERVICE
        // =====================================

        LaundryService washAndDry = new LaundryService(
            1,
            "Wash and Dry",
            150.0,
            "Washing and drying service",
            LaundryService.Category.WASH_AND_DRY,
            LaundryService.PricingType.PER_KILO
        );

        // =====================================
        // 3. CREATE ORDER
        // =====================================

        OrderManager orderManager = new OrderManager();

        LaundryOrder order = orderManager.createOrder(
            customer,
            washAndDry,
            5.0
        );

        System.out.println("\nORDER CREATED:");
        System.out.println(order);

        // =====================================
        // 4. ADD PER-KILO ITEM
        // =====================================

        LaundryItem shirts = new LaundryItem(
            "T-shirts",
            5,
            2.0,
            washAndDry
        );

        order.addItem(shirts);

        System.out.println("\nPER-KILO ITEM:");
        System.out.println(shirts);

        System.out.println("\nUPDATED ORDER:");
        System.out.println(order);

        // =====================================
        // 5. CREATE PER-ITEM SERVICE
        // =====================================

        LaundryService ironing = new LaundryService(
            2,
            "Ironing",
            10.0,
            "Ironing service",
            LaundryService.Category.IRONING,
            LaundryService.PricingType.PER_ITEM
        );

        LaundryItem uniform = new LaundryItem(
            "School Uniform",
            5,
            2.0,
            ironing
        );

        order.addItem(uniform);

        System.out.println("\nPER-ITEM TEST:");
        System.out.println(uniform);

        // =====================================
        // 6. ADD ANOTHER SERVICE
        // =====================================

        LaundryService folding = new LaundryService(
            3,
            "Folding",
            5.0,
            "Folding service",
            LaundryService.Category.FOLDING,
            LaundryService.PricingType.PER_ITEM
        );

        LaundryItem pants = new LaundryItem(
            "Pants",
            3,
            1.5,
            folding
        );

        order.addItem(pants);

        System.out.println("\nMULTIPLE SERVICES TEST:");
        System.out.println(pants);

        // =====================================
        // 7. DISPLAY ALL ITEM CHARGES
        // =====================================

        System.out.println("\nALL LAUNDRY ITEMS:");

        for (LaundryItem item : order.getItems()) {
            System.out.println("\n" + item);
        }

        // =====================================
        // 8. DISPLAY COMBINED ORDER TOTAL
        // =====================================

        System.out.println("\nCOMBINED ORDER TOTAL:");
        System.out.println("Total: ₱" + order.getTotalAmount());

        // Expected:
        // T-shirts: 2 kg x 150 = 300
        // Uniform: 5 items x 10 = 50
        // Pants: 3 items x 5 = 15
        // Combined total = 365

        // =====================================
        // 9. TEST HISTORICAL RATE PRESERVATION
        // =====================================

        System.out.println("\nHISTORICAL RATE TEST:");

        double oldTotal = order.getTotalAmount();

        System.out.println("Old Total: ₱" + oldTotal);

        // Change current service rates
        washAndDry.setRate(200.0);
        ironing.setRate(15.0);
        folding.setRate(8.0);

        System.out.println("New Wash and Dry Rate: ₱"
                + washAndDry.getRate());

        System.out.println("New Ironing Rate: ₱"
                + ironing.getRate());

        System.out.println("New Folding Rate: ₱"
                + folding.getRate());

        System.out.println("Previous Order Total: ₱"
                + order.getTotalAmount());

        // Previous order should remain ₱365

        // =====================================
        // 10. SEARCH ORDER
        // =====================================

        System.out.println("\nSEARCH ORDER:");

        LaundryOrder searchedOrder =
            orderManager.findOrderById(order.getOrderId());

        if (searchedOrder != null) {
            System.out.println(searchedOrder);
        }

        // =====================================
        // 11. SEARCH BY CUSTOMER
        // =====================================

        System.out.println("\nSEARCH BY CUSTOMER:");

        for (LaundryOrder o :
                orderManager.findOrdersByCustomerId(
                    customer.getCustomerId())) {

            System.out.println(o);
        }

        // =====================================
        // 12. UPDATE ORDER STATUS
        // =====================================

        orderManager.updateOrderStatus(
            order.getOrderId(),
            "Processing"
        );

        System.out.println("\nUPDATED STATUS:");
        System.out.println(order.getStatus());

        // =====================================
        // 13. UPDATE COMPLETION DATE
        // =====================================

        orderManager.updateExpectedCompletionDate(
            order.getOrderId(),
            LocalDate.now().plusDays(5)
        );

        System.out.println("\nUPDATED COMPLETION DATE:");
        System.out.println(order.getExpectedCompletionDate());

        // =====================================
        // 14. CHECK CUSTOMER ORDER
        // =====================================

        System.out.println("\nCUSTOMER HAS ORDER:");

        System.out.println(
            orderManager.hasOrdersForCustomer(
                customer.getCustomerId()
            )
        );

        // =====================================
        // 15. CREATE AUTOMATIC PAYMENT
        // =====================================

        double paymentAmount = order.getTotalAmount();

        Payment payment = new Payment(
            1,
            order.getOrderId(),
            paymentAmount,
            "Cash"
        );

        orderManager.addPayment(payment);

        System.out.println("\nPAYMENT ADDED:");
        System.out.println(payment);

        // =====================================
        // 16. TEST DELETE ORDER WITH PAYMENT
        // =====================================

        System.out.println("\nTEST DELETE ORDER WITH PAYMENT:");

        System.out.println(
            "Order deleted: "
            + orderManager.deleteOrder(order.getOrderId())
        );

        // =====================================
        // 17. CHECK ORDER AFTER DELETE
        // =====================================

        System.out.println("\nCHECK ORDER AFTER DELETE:");

        System.out.println(
            orderManager.findOrderById(order.getOrderId())
        );

        // =====================================
        // 18. DISPLAY ALL PAYMENTS
        // =====================================

        System.out.println("\nALL PAYMENTS:");

        for (Payment p : orderManager.getAllPayments()) {
            System.out.println(p);
        }

        // =====================================
        // END
        // =====================================

        System.out.println("\n========== ALL TESTS FINISHED ==========");
    }
}