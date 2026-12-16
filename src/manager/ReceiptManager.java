package manager;

import model.Receipt;
import model.LaundryOrder;
import model.LaundryItem;
import model.LaundryService;
import model.Payment;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class ReceiptManager {

    // RECEIPT MANAGEMENT
    private final OrderManager OrderController;
    private final List<Receipt> Receipts;

    // DATE FORMAT
    private static final DateTimeFormatter DATE_FORMAT =
        DateTimeFormatter.ofPattern("MMM dd, yyyy - hh:mm a");

    // CONSTRUCTOR
    public ReceiptManager(OrderManager OrderController) {

        if (OrderController == null) {
            throw new IllegalArgumentException(
                "Order manager is required."
            );
        }

        this.OrderController = OrderController;
        this.Receipts = new ArrayList<>();
    }

    // VERIFY SHARED ORDER MANAGER
    public boolean usesOrderManager(OrderManager OrderController) {
        return this.OrderController == OrderController;
    }

    // GENERATE RECEIPT
    public Receipt generateReceipt(int OrderId) {

        // RETRIEVE ORDER INFORMATION
        LaundryOrder Order =
            OrderController.findOrderById(OrderId);

        if (Order == null) {
            throw new IllegalArgumentException(
                "Order does not exist."
            );
        }

        // RETRIEVE SERVICE AND PAYMENT DETAILS
        List<String> ServiceDetails =
            getServiceDetails(Order);

        List<String> PaymentDetails =
            getPaymentDetails(OrderId);

        // RETRIEVE ACTUAL TRANSACTION AMOUNTS
        double TotalAmount = Order.getTotalAmount();

        double AmountPaid =
            OrderController.getTotalPaid(OrderId);

        double RemainingBalance =
            OrderController.getOutstandingBalance(OrderId);

        String PaymentStatus =
            OrderController.getPaymentStatus(OrderId);

        // CREATE RECEIPT
        Receipt NewReceipt = new Receipt(
            generateReceiptId(),
            Order.getOrderId(),
            Order.getCustomer().getName(),
            Order.getOrderDate(),
            Order.getStatus(),
            ServiceDetails,
            PaymentDetails,
            TotalAmount,
            AmountPaid,
            RemainingBalance,
            PaymentStatus
        );

        // STORE GENERATED RECEIPT
        Receipts.add(NewReceipt);

        return NewReceipt;
    }

    // GENERATE UNIQUE RECEIPT ID
    private String generateReceiptId() {

        return "R-" + UUID.randomUUID()
            .toString()
            .toUpperCase(Locale.ROOT);
    }

    // RETRIEVE LAUNDRY SERVICE DETAILS
    private List<String> getServiceDetails(
            LaundryOrder Order) {

        List<String> Details = new ArrayList<>();

        List<LaundryItem> Items = Order.getItems();

        // ORDERS WITHOUT INDIVIDUAL ITEMS
        if (Items.isEmpty()) {

            String ServiceName =
                Order.getService().getServiceName();

            double Rate = Order.getSavedRate();

            if (Order.getSavedPricingType() ==
                LaundryService.PricingType.PER_KILO) {

                Details.add(
                    ServiceName
                    + "\nWeight: "
                    + Order.getWeight() + " kg"
                    + "\nRate: "
                    + formatMoney(Rate) + " / kg"
                    + "\nCharge: "
                    + formatMoney(Order.getTotalAmount())
                );

            } else {

                Details.add(
                    ServiceName
                    + "\nRate: "
                    + formatMoney(Rate) + " / item"
                    + "\nNo individual items recorded."
                    + "\nCharge: "
                    + formatMoney(Order.getTotalAmount())
                );
            }

        } else {

            // ORDERS WITH INDIVIDUAL ITEMS
            for (LaundryItem Item : Items) {

                String ServiceName =
                    Item.getService().getServiceName();

                String QuantityDetails;
                String RateDetails;

                if (Item.getSavedPricingType() ==
                    LaundryService.PricingType.PER_KILO) {

                    QuantityDetails =
                        Item.getWeight() + " kg";

                    RateDetails =
                        formatMoney(Item.getSavedRate())
                        + " / kg";

                } else {

                    QuantityDetails =
                        Item.getQuantity() + " item(s)";

                    RateDetails =
                        formatMoney(Item.getSavedRate())
                        + " / item";
                }

                Details.add(
                    Item.getItemDescription()
                    + "\nService: " + ServiceName
                    + "\nQuantity: " + QuantityDetails
                    + "\nRate: " + RateDetails
                    + "\nCharge: "
                    + formatMoney(Item.calculateCharge())
                );
            }
        }

        return Details;
    }

    // RETRIEVE RECORDED PAYMENT DETAILS
    private List<String> getPaymentDetails(int OrderId) {

        List<String> Details = new ArrayList<>();

        List<Payment> Payments =
            OrderController.getPaymentsByOrderId(OrderId);

        for (Payment RecordedPayment : Payments) {

            // INCLUDE COMPLETED PAYMENTS ONLY
            if (!"Completed".equalsIgnoreCase(
                    RecordedPayment.getPaymentStatus())) {

                continue;
            }

            Details.add(
                "Payment ID: "
                + RecordedPayment.getPaymentId()
                + "\nDate: "
                + RecordedPayment.getPaymentDate()
                    .format(DATE_FORMAT)
                + "\nMethod: "
                + RecordedPayment.getPaymentMethod()
                + "\nAmount: "
                + formatMoney(RecordedPayment.getAmount())
                + "\nStatus: "
                + RecordedPayment.getPaymentStatus()
            );
        }

        return Details;
    }

    // VIEW ALL GENERATED RECEIPTS
    public List<Receipt> getAllReceipts() {

        return new ArrayList<>(this.Receipts);
    }

    // FIND RECEIPT BY ID
    public Receipt findReceiptById(String ReceiptId) {

        if (ReceiptId == null) {
            return null;
        }

        for (Receipt ExistingReceipt : Receipts) {

            if (ExistingReceipt.getReceiptId()
                .equalsIgnoreCase(ReceiptId.trim())) {

                return ExistingReceipt;
            }
        }

        return null;
    }

    // RETRIEVE RECEIPTS ASSOCIATED WITH AN ORDER
    public List<Receipt> getReceiptsByOrderId(int OrderId) {

        List<Receipt> Results = new ArrayList<>();

        for (Receipt ExistingReceipt : Receipts) {

            if (ExistingReceipt.getOrderId() == OrderId) {

                Results.add(ExistingReceipt);
            }
        }

        return Results;
    }

    // RETRIEVE LATEST RECEIPT
    public Receipt getLatestReceipt(int OrderId) {

        for (int i = Receipts.size() - 1; i >= 0; i--) {

            Receipt ExistingReceipt = Receipts.get(i);

            if (ExistingReceipt.getOrderId() == OrderId) {

                return ExistingReceipt;
            }
        }

        return null;
    }

    // FORMAT MONETARY VALUES
    private String formatMoney(double Amount) {

        return String.format(
            Locale.US, "\u20B1%,.2f", Amount
        );
    }
}