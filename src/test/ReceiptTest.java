package test;

import manager.OrderManager;
import manager.ReceiptManager;

import model.Customer;
import model.LaundryService;
import model.LaundryOrder;
import model.Receipt;

import view.PaymentsPanel;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import java.awt.Dimension;
import java.util.HashSet;
import java.util.Set;

public class ReceiptTest {

    // TEST COUNTERS
    private static int PassedTests = 0;
    private static int FailedTests = 0;

    // MAIN METHOD
    public static void main(String[] args) {

        // GUI TESTING MODE
        if (args.length > 0 &&
            args[0].equalsIgnoreCase("gui")) {

            SwingUtilities.invokeLater(
                ReceiptTest::launchGUITest
            );

            return;
        }

        // AUTOMATED TESTING MODE
        runAutomatedTests();
    }

    // RUN AUTOMATED TESTS
    private static void runAutomatedTests() {

        System.out.println(
            "========================================"
        );

        System.out.println(
            "    LAUNDRY CARE - RECEIPT TESTING"
        );

        System.out.println(
            "========================================"
        );

        // INITIALIZE TEST MANAGERS
        OrderManager OrderController =
            new OrderManager();

        ReceiptManager ReceiptController =
            new ReceiptManager(OrderController);

        // CREATE TEST ORDER
        LaundryOrder TestOrder =
            createTestOrder(OrderController);

        int OrderId = TestOrder.getOrderId();

        // TEST 1: UNPAID ORDER
        printSection("TEST 1 - UNPAID ORDER");

        Receipt UnpaidReceipt =
            ReceiptController.generateReceipt(OrderId);

        checkAmount(
            "Total charges",
            250.00,
            UnpaidReceipt.getTotalAmount()
        );

        checkAmount(
            "Amount paid",
            0.00,
            UnpaidReceipt.getAmountPaid()
        );

        checkAmount(
            "Remaining balance",
            250.00,
            UnpaidReceipt.getRemainingBalance()
        );

        check(
            "Payment status is Unpaid",
            "Unpaid".equalsIgnoreCase(
                UnpaidReceipt.getPaymentStatus()
            )
        );

        check(
            "No completed payment records",
            UnpaidReceipt.getPaymentDetails().isEmpty()
        );

        printReceipt(UnpaidReceipt);

        // TEST 2: PARTIAL PAYMENT
        printSection("TEST 2 - PARTIAL PAYMENT");

        OrderController.recordPayment(
            OrderId,
            100.00,
            "Cash"
        );

        Receipt PartialReceipt =
            ReceiptController.generateReceipt(OrderId);

        checkAmount(
            "Total charges",
            250.00,
            PartialReceipt.getTotalAmount()
        );

        checkAmount(
            "Amount paid",
            100.00,
            PartialReceipt.getAmountPaid()
        );

        checkAmount(
            "Remaining balance",
            150.00,
            PartialReceipt.getRemainingBalance()
        );

        check(
            "Payment status is Partially Paid",
            "Partially Paid".equalsIgnoreCase(
                PartialReceipt.getPaymentStatus()
            )
        );

        check(
            "One completed payment recorded",
            PartialReceipt.getPaymentDetails().size() == 1
        );

        printReceipt(PartialReceipt);

        // TEST 3: MULTIPLE PARTIAL PAYMENTS
        printSection(
            "TEST 3 - MULTIPLE PARTIAL PAYMENTS"
        );

        OrderController.recordPayment(
            OrderId,
            75.00,
            "GCash"
        );

        Receipt MultipleReceipt =
            ReceiptController.generateReceipt(OrderId);

        checkAmount(
            "Accumulated payments",
            175.00,
            MultipleReceipt.getAmountPaid()
        );

        checkAmount(
            "Remaining balance",
            75.00,
            MultipleReceipt.getRemainingBalance()
        );

        check(
            "Two completed payments recorded",
            MultipleReceipt.getPaymentDetails().size() == 2
        );

        check(
            "Payment status remains Partially Paid",
            "Partially Paid".equalsIgnoreCase(
                MultipleReceipt.getPaymentStatus()
            )
        );

        printReceipt(MultipleReceipt);

        // TEST 4: FULL PAYMENT
        printSection("TEST 4 - FULL PAYMENT");

        OrderController.recordPayment(
            OrderId,
            75.00,
            "Cash"
        );

        Receipt PaidReceipt =
            ReceiptController.generateReceipt(OrderId);

        checkAmount(
            "Total charges",
            250.00,
            PaidReceipt.getTotalAmount()
        );

        checkAmount(
            "Total amount paid",
            250.00,
            PaidReceipt.getAmountPaid()
        );

        checkAmount(
            "Remaining balance",
            0.00,
            PaidReceipt.getRemainingBalance()
        );

        check(
            "Payment status is Paid",
            "Paid".equalsIgnoreCase(
                PaidReceipt.getPaymentStatus()
            )
        );

        check(
            "Three completed payments recorded",
            PaidReceipt.getPaymentDetails().size() == 3
        );

        printReceipt(PaidReceipt);

        // TEST 5: INVALID ORDER
        printSection("TEST 5 - INVALID ORDER");

        boolean InvalidOrderRejected = false;

        try {

            ReceiptController.generateReceipt(999999);

        } catch (IllegalArgumentException Exception) {

            InvalidOrderRejected = true;

            System.out.println(
                "Expected error: "
                + Exception.getMessage()
            );
        }

        check(
            "Invalid order ID rejected",
            InvalidOrderRejected
        );

        // TEST 6: UNIQUE RECEIPT IDENTIFIERS
        printSection("TEST 6 - UNIQUE RECEIPT IDS");

        Set<String> ReceiptIds = new HashSet<>();

        boolean UniqueIds = true;

        for (Receipt Record :
                ReceiptController.getAllReceipts()) {

            if (!ReceiptIds.add(
                    Record.getReceiptId())) {

                UniqueIds = false;
            }
        }

        check(
            "All receipt identifiers are unique",
            UniqueIds
        );

        check(
            "Four receipts successfully generated",
            ReceiptController.getAllReceipts().size() == 4
        );

        // TEST 7: RECEIPT HISTORY
        printSection("TEST 7 - RECEIPT HISTORY");

        check(
            "Receipt can be retrieved by ID",
            ReceiptController.findReceiptById(
                PartialReceipt.getReceiptId()
            ) == PartialReceipt
        );

        check(
            "Order receipt history is complete",
            ReceiptController
                .getReceiptsByOrderId(OrderId)
                .size() == 4
        );

        check(
            "Latest receipt is correctly retrieved",
            ReceiptController.getLatestReceipt(OrderId)
                == PaidReceipt
        );

        // TEST 8: RECEIPT IMMUTABILITY
        printSection("TEST 8 - RECEIPT IMMUTABILITY");

        checkAmount(
            "Original unpaid receipt remains unchanged",
            0.00,
            UnpaidReceipt.getAmountPaid()
        );

        checkAmount(
            "Original partial receipt remains unchanged",
            100.00,
            PartialReceipt.getAmountPaid()
        );

        checkAmount(
            "Original partial balance remains unchanged",
            150.00,
            PartialReceipt.getRemainingBalance()
        );

        check(
            "Original payment status remains unchanged",
            "Partially Paid".equalsIgnoreCase(
                PartialReceipt.getPaymentStatus()
            )
        );

        // VERIFY DEFENSIVE LIST COPIES
        PartialReceipt.getPaymentDetails().clear();

        check(
            "Receipt payment details are protected",
            PartialReceipt.getPaymentDetails().size() == 1
        );

        // TEST 9: ORDER AND CUSTOMER INFORMATION
        printSection("TEST 9 - RECEIPT INFORMATION");

        check(
            "Correct order ID",
            PaidReceipt.getOrderId() == OrderId
        );

        check(
            "Correct customer name",
            PaidReceipt.getCustomerName()
                .equals("Maria Santos")
        );

        check(
            "Correct order date",
            PaidReceipt.getOrderDate()
                .equals(TestOrder.getOrderDate())
        );

        check(
            "Correct order status",
            PaidReceipt.getOrderStatus()
                .equals(TestOrder.getStatus())
        );

        check(
            "Laundry service details are included",
            !PaidReceipt.getServiceDetails().isEmpty()
        );

        check(
            "Correct laundry service name",
            PaidReceipt.getServiceDetails()
                .get(0).contains("Wash and Fold")
        );

        check(
            "Correct laundry weight",
            PaidReceipt.getServiceDetails()
                .get(0).contains("5.0 kg")
        );

        // DISPLAY FINAL TEST RESULTS
        printResults();

        if (FailedTests > 0) {

            System.exit(1);
        }
    }

    // CREATE FICTITIOUS TEST ORDER
    private static LaundryOrder createTestOrder(
            OrderManager OrderController) {

        Customer TestCustomer = new Customer(
            1,
            "Maria Santos",
            "09123456789",
            "Sample Address, Cebu"
        );

        LaundryService TestService =
            new LaundryService(
                1,
                "Wash and Fold",
                50.00,
                "Standard laundry washing and folding",
                LaundryService.Category.WASHING,
                LaundryService.PricingType.PER_KILO
            );

        // 5 KG X PHP 50 = PHP 250
        return OrderController.createOrder(
            TestCustomer,
            TestService,
            5.0
        );
    }

    // CHECK TEST CONDITION
    private static void check(
            String Description,
            boolean Condition) {

        if (Condition) {

            PassedTests++;

            System.out.println(
                "[PASS] " + Description
            );

        } else {

            FailedTests++;

            System.out.println(
                "[FAIL] " + Description
            );
        }
    }

    // CHECK MONETARY AMOUNTS
    private static void checkAmount(
            String Description,
            double Expected,
            double Actual) {

        boolean IsCorrect =
            Math.abs(Expected - Actual) < 0.005;

        check(
            Description
            + " | Expected: "
            + String.format("%.2f", Expected)
            + " | Actual: "
            + String.format("%.2f", Actual),
            IsCorrect
        );
    }

    // DISPLAY SECTION HEADER
    private static void printSection(
            String SectionTitle) {

        System.out.println();
        System.out.println(
            "----------------------------------------"
        );

        System.out.println(SectionTitle);

        System.out.println(
            "----------------------------------------"
        );
    }

    // DISPLAY GENERATED RECEIPT
    private static void printReceipt(
            Receipt ReceiptRecord) {

        System.out.println();
        System.out.println("LAUNDRY CARE");
        System.out.println("CUSTOMER RECEIPT");

        System.out.println(
            "Receipt ID: "
            + ReceiptRecord.getReceiptId()
        );

        System.out.println(
            "Order ID: "
            + ReceiptRecord.getOrderId()
        );

        System.out.println(
            "Customer: "
            + ReceiptRecord.getCustomerName()
        );

        System.out.println(
            "Order Date: "
            + ReceiptRecord.getOrderDate()
        );

        System.out.println(
            "Order Status: "
            + ReceiptRecord.getOrderStatus()
        );

        System.out.println("\nLAUNDRY SERVICES");

        for (String Details :
                ReceiptRecord.getServiceDetails()) {

            System.out.println(Details);
            System.out.println();
        }

        System.out.println("PAYMENT DETAILS");

        if (ReceiptRecord.getPaymentDetails().isEmpty()) {

            System.out.println(
                "No completed payments recorded."
            );

        } else {

            for (String Details :
                    ReceiptRecord.getPaymentDetails()) {

                System.out.println(Details);
                System.out.println();
            }
        }

        System.out.printf(
            "Total Charges: PHP %.2f%n",
            ReceiptRecord.getTotalAmount()
        );

        System.out.printf(
            "Amount Paid: PHP %.2f%n",
            ReceiptRecord.getAmountPaid()
        );

        System.out.printf(
            "Remaining Balance: PHP %.2f%n",
            ReceiptRecord.getRemainingBalance()
        );

        System.out.println(
            "Payment Status: "
            + ReceiptRecord.getPaymentStatus()
        );
    }

    // DISPLAY FINAL TEST RESULTS
    private static void printResults() {

        System.out.println();
        System.out.println(
            "========================================"
        );

        System.out.println("           TEST RESULTS");

        System.out.println(
            "========================================"
        );

        System.out.println(
            "Total Tests : "
            + (PassedTests + FailedTests)
        );

        System.out.println(
            "Passed      : " + PassedTests
        );

        System.out.println(
            "Failed      : " + FailedTests
        );

        System.out.println(
            "Result      : "
            + (FailedTests == 0
                ? "ALL TESTS PASSED"
                : "TESTING FAILED")
        );

        System.out.println(
            "========================================"
        );
    }

    // LAUNCH INTERACTIVE GUI TEST
    private static void launchGUITest() {

        OrderManager OrderController =
            new OrderManager();

        // CREATE THREE SEPARATE TEST ORDERS
        LaundryOrder UnpaidOrder =
            createTestOrder(OrderController);

        LaundryOrder PartialOrder =
            createTestOrder(OrderController);

        LaundryOrder PaidOrder =
            createTestOrder(OrderController);

        // PARTIALLY PAID ORDER
        OrderController.recordPayment(
            PartialOrder.getOrderId(),
            100.00,
            "Cash"
        );

        // FULLY PAID ORDER
        OrderController.recordPayment(
            PaidOrder.getOrderId(),
            250.00,
            "GCash"
        );

        // DISPLAY AVAILABLE TEST RECORDS
        System.out.println(
            "AVAILABLE GUI TEST ORDERS"
        );

        System.out.println(
            "Order " + UnpaidOrder.getOrderId()
            + " - Unpaid"
        );

        System.out.println(
            "Order " + PartialOrder.getOrderId()
            + " - Partially Paid"
        );

        System.out.println(
            "Order " + PaidOrder.getOrderId()
            + " - Paid"
        );

        // CREATE TEST WINDOW
        JFrame TestFrame = new JFrame(
            "Laundry Care - Receipt Testing"
        );

        TestFrame.setDefaultCloseOperation(
            JFrame.EXIT_ON_CLOSE
        );

        TestFrame.setSize(1050, 750);

        TestFrame.setMinimumSize(
            new Dimension(850, 650)
        );

        TestFrame.setContentPane(
            new PaymentsPanel(OrderController)
        );

        TestFrame.setLocationRelativeTo(null);
        TestFrame.setVisible(true);
    }
}