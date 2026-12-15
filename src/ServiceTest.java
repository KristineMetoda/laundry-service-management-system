import manager.ServiceManager;
import model.LaundryService;

public class ServiceTest {

    public static void main(String[] args) {

        ServiceManager manager = new ServiceManager();

        // 1. ADD SERVICE
        LaundryService service = manager.addService(
            "Wash and Dry",
            150.00,
            "Washing and drying per kilo",
            LaundryService.Category.WASH_AND_DRY
        );

        System.out.println("SERVICE ADDED:");
        System.out.println(service);

        // 2. VIEW ALL SERVICES
        System.out.println("\nALL SERVICES:");

        for (LaundryService s : manager.getAllServices()) {
            System.out.println(s);
        }

        // 3. SEARCH SERVICE
        System.out.println("\nSEARCH SERVICE:");
        System.out.println(manager.findServiceById(1));

        // 4. UPDATE SERVICE
        boolean updated = manager.updateService(
            1,
            "Wash and Dry Premium",
            180.00,
            "Premium washing and drying per kilo",
            LaundryService.Category.WASH_AND_DRY
        );

        System.out.println("\nSERVICE UPDATED: " + updated);

        System.out.println("\nUPDATED SERVICE:");
        System.out.println(manager.findServiceById(1));

        // 5. DEACTIVATE SERVICE
        boolean deactivated = manager.deactivateService(1);

        System.out.println("\nSERVICE DEACTIVATED: " + deactivated);

        System.out.println("\nAVAILABLE SERVICES:");

        for (LaundryService s : manager.getAvailableServices()) {
            System.out.println(s);
        }

        // 6. TEST NEGATIVE RATE
        System.out.println("\nTEST NEGATIVE RATE:");

        try {
            manager.addService(
                "Invalid Service",
                -50.00,
                "Invalid rate test",
                LaundryService.Category.OTHER
            );

            System.out.println("ERROR: Negative rate was accepted.");

        } catch (IllegalArgumentException e) {
            System.out.println("Negative rate rejected: true");
        }

        // 7. REACTIVATE SERVICE
        boolean activated = manager.activateService(1);

        System.out.println("\nSERVICE REACTIVATED: " + activated);

        // 8. DELETE SERVICE
        boolean deleted = manager.deleteService(1);

        System.out.println("\nSERVICE DELETED: " + deleted);

        // 9. VERIFY DELETION
        System.out.println("\nSEARCH AFTER DELETION:");
        System.out.println(manager.findServiceById(1));
    }
}