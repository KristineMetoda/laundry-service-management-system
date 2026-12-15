import model.Customer;
import model.LaundryService;
import model.LaundryOrder;
import model.LaundryItem;

public class LaundryItemTest {

    public static void main(String[] args) {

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

        LaundryOrder order = new LaundryOrder(
            1, customer, service, 5.0
        );

        LaundryItem item = new LaundryItem(
            "T-shirts",
            5,
            2.0,
            service
        );

        order.addItem(item);

        System.out.println("LAUNDRY ITEM RECORDED:");
        System.out.println(item);

        System.out.println("\nORDER INFORMATION:");
        System.out.println(order);

        System.out.println("\nITEMS UNDER THIS ORDER:");

        for (LaundryItem laundryItem : order.getItems()) {
            System.out.println(laundryItem);
        }

        System.out.println("\nTEST INVALID WEIGHT:");

        try {
            new LaundryItem("Pants", 2, -1.0, service);
            System.out.println("ERROR: Invalid weight accepted.");
        } catch (IllegalArgumentException e) {
            System.out.println("Negative weight rejected: true");
        }

        System.out.println("\nTEST INVALID QUANTITY:");

        try {
            new LaundryItem("Pants", 0, 2.0, service);
            System.out.println("ERROR: Invalid quantity accepted.");
        } catch (IllegalArgumentException e) {
            System.out.println("Zero quantity rejected: true");
        }
    }
}