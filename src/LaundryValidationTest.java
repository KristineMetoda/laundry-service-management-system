import model.*;

public class LaundryValidationTest {

    public static void main(String[] args) {

        System.out.println("===== VALIDATION TESTING =====");

        // TEST 1: Invalid weight
        System.out.println("\nTEST 1: Invalid Weight");

        try {
            LaundryItem item = new LaundryItem(
                "T-shirts",
                5,
                -2.0,
                createWashService()
            );

            System.out.println("FAILED: Invalid weight accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("PASSED: " + e.getMessage());
        }

        // TEST 2: Zero quantity
        System.out.println("\nTEST 2: Zero Quantity");

        try {
            LaundryItem item = new LaundryItem(
                "Pants",
                0,
                2.0,
                createWashService()
            );

            System.out.println("FAILED: Zero quantity accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("PASSED: " + e.getMessage());
        }

        // TEST 3: Missing service
        System.out.println("\nTEST 3: Missing Service");

        try {
            LaundryItem item = new LaundryItem(
                "Uniform",
                2,
                1.0,
                null
            );

            System.out.println("FAILED: Missing service accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("PASSED: " + e.getMessage());
        }

        // TEST 4: Invalid service rate
        System.out.println("\nTEST 4: Invalid Service Rate");

        try {
            LaundryService service = new LaundryService(
                2,
                "Ironing",
                0.0,
                "Ironing service",
                LaundryService.Category.IRONING,
                LaundryService.PricingType.PER_ITEM
            );

            System.out.println("FAILED: Invalid rate accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("PASSED: " + e.getMessage());
        }

        // TEST 5: Invalid item description
        System.out.println("\nTEST 5: Empty Description");

        try {
            LaundryItem item = new LaundryItem(
                "",
                2,
                1.0,
                createWashService()
            );

            System.out.println("FAILED: Empty description accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("PASSED: " + e.getMessage());
        }

        System.out.println("\n===== VALIDATION TESTS FINISHED =====");
    }

    private static LaundryService createWashService() {

        return new LaundryService(
            1,
            "Wash and Dry",
            150.0,
            "Washing and drying service",
            LaundryService.Category.WASH_AND_DRY,
            LaundryService.PricingType.PER_KILO
        );
    }
}