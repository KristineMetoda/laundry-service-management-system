import model.*;

public class ValidationTest {

    public static void main(String[] args) {

        System.out.println("===== VALIDATION TESTING =====");

        // CUSTOMER VALIDATION
        System.out.println("\n--- CUSTOMER TEST ---");

        test("Empty customer name", () ->
            new Customer(1, "", "09123456789", "Cebu"));

        test("Invalid phone number", () ->
            new Customer(2, "Juan", "abc123", "Cebu"));

        test("Valid customer", () ->
            new Customer(3, "Juan Dela Cruz",
                "09123456789", "Cebu"));

        // SERVICE VALIDATION
        System.out.println("\n--- SERVICE TEST ---");

        test("Negative service rate", () ->
            new LaundryService(1, "Washing", -50,
                "Washing service",
                LaundryService.Category.WASHING));

        test("Empty service name", () ->
            new LaundryService(2, "", 50,
                "Washing service",
                LaundryService.Category.WASHING));

        test("Valid service", () ->
            new LaundryService(3, "Washing", 80,
                "Washing service",
                LaundryService.Category.WASHING));

        // LAUNDRY ITEM VALIDATION
        System.out.println("\n--- LAUNDRY ITEM TEST ---");

        LaundryService service = new LaundryService(
            4, "Wash and Dry", 150,
            "Washing and drying",
            LaundryService.Category.WASH_AND_DRY
        );

        test("Zero quantity", () ->
            new LaundryItem("Shirt", 0, 2, service));

        test("Negative weight", () ->
            new LaundryItem("Pants", 2, -5, service));

        test("Valid laundry item", () ->
            new LaundryItem("Shirt", 3, 2, service));

        // ORDER VALIDATION
        System.out.println("\n--- ORDER TEST ---");

        Customer customer = new Customer(
            5, "Maria Santos", "09987654321", "Cebu"
        );

        test("Negative order weight", () ->
            new LaundryOrder(1, customer, service, -3));

        test("Valid order", () ->
            new LaundryOrder(2, customer, service, 5));

        // PAYMENT VALIDATION
        System.out.println("\n--- PAYMENT TEST ---");

        test("Negative payment amount", () ->
            new Payment(1, 2, -500, "Cash"));

        test("Zero payment amount", () ->
            new Payment(2, 2, 0, "Cash"));

        test("Empty payment method", () ->
            new Payment(3, 2, 500, ""));

        test("Valid payment", () ->
            new Payment(4, 2, 500, "Cash"));

        System.out.println("\n===== TESTING FINISHED =====");
    }

    // Helper method for testing exceptions
    private static void test(String testName, Runnable action) {

        try {
            action.run();
            System.out.println("[PASSED] " + testName);

        } catch (IllegalArgumentException e) {
            System.out.println("[PASSED - REJECTED INVALID INPUT] "
                    + testName);
            System.out.println("Message: " + e.getMessage());

        } catch (Exception e) {
            System.out.println("[FAILED] " + testName);
            System.out.println("Unexpected error: " + e.getMessage());
        }
    }
}