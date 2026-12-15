
package test;

import manager.*;
import model.*;

public class ServiceManagementTest {

    private static int Passed;

    private static void check(boolean Result, String Name) {
        if (!Result) throw new AssertionError(Name);
        Passed++;
        System.out.println("PASS: " + Name);
    }

    private static boolean rejects(Runnable Action) {
        try {
            Action.run();
            return false;
        } catch (IllegalArgumentException Error) {
            return true;
        }
    }

    public static void main(String[] args) {

        ServiceManager Services = new ServiceManager();

        LaundryService A = Services.addService(
            "Wash", 30, "Wash clothes",
            LaundryService.Category.WASHING
        );

        LaundryService B = Services.addService(
            "Iron", 10, "Iron clothes",
            LaundryService.Category.IRONING,
            LaundryService.PricingType.PER_ITEM
        );

        check(A.getServiceId() != B.getServiceId(),
            "Unique IDs");

        check(Services.getAllServices().size() == 2,
            "View services");

        check(Services.searchServices("iron").contains(B),
            "Search");

        for (double Rate : new double[]{
            0, -1, Double.NaN, Double.POSITIVE_INFINITY
        }) {
            check(rejects(() -> Services.addService(
                "Bad", Rate, "Test",
                LaundryService.Category.OTHER
            )), "Reject rate " + Rate);
        }

        check(rejects(() -> Services.addService(
            "", 1, "Test",
            LaundryService.Category.OTHER
        )), "Reject empty name");

        Customer C = new Customer(
            1, "Test Customer", "09123456789", "Cebu"
        );

        OrderManager Orders = new OrderManager();

        LaundryOrder Old = Orders.createOrder(C, A, 5);

        LaundryItem Item = new LaundryItem(
            "Shirt", 3, 1, B
        );

        check(Services.updateService(
            A.getServiceId(), "Wash", 40, "Updated",
            LaundryService.Category.WASHING
        ), "Update rate");

        check(Old.getTotalAmount() == 150,
            "Old order charge retained");

        check(Orders.createOrder(C, A, 5).getTotalAmount() == 200,
            "New order uses new rate");

        check(Services.updateService(
            B.getServiceId(), "Iron", 20, "Updated",
            LaundryService.Category.IRONING,
            LaundryService.PricingType.PER_KILO
        ), "Update pricing type");

        check(Item.calculateCharge() == 30,
            "Old item charge retained");

        check(new LaundryItem("Shirt", 3, 1, B).calculateCharge() == 20,
            "New item uses updated pricing");

        check(rejects(() -> Services.updateService(
            A.getServiceId(), "Changed", -1, "Updated",
            LaundryService.Category.OTHER
        )), "Reject invalid update");

        check(A.getServiceName().equals("Wash") && A.getRate() == 40,
            "Invalid update leaves record unchanged");

        check(Services.deleteService(A.getServiceId())
            && Services.findServiceById(A.getServiceId()) == A,
            "Soft deletion retains record");

        check(!Services.getAvailableServices().contains(A),
            "Inactive service excluded");

        check(rejects(() -> Orders.createOrder(C, A, 5)),
            "Inactive order rejected");

        check(rejects(() -> new LaundryItem("Shirt", 1, 1, A)),
            "Inactive item rejected");

        check(Old.getTotalAmount() == 150,
            "Historical charge after deactivation");

        check(Services.activateService(A.getServiceId())
            && Services.getAvailableServices().contains(A),
            "Reactivate service");

        System.out.println(Passed + " tests passed.");
    }
}
