package test;

import manager.OrderManager;
import manager.HistoryManager;

import model.Customer;
import model.LaundryService;
import model.LaundryOrder;
import model.Payment;

import view.HistoryPanel;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import java.awt.Dimension;
import java.time.LocalDate;
import java.util.List;

public class HistoryTest {

    // TEST COUNTERS
    private static int PassedTests = 0;
    private static int FailedTests = 0;

    // MAIN METHOD
    public static void main(String[] args) {

        if (args.length > 0 &&
            "gui".equalsIgnoreCase(args[0])) {

            SwingUtilities.invokeLater(
                HistoryTest::launchGUITest
            );

        } else {

            runAutomatedTests();
        }
    }

    // CREATE SAMPLE TRANSACTIONS
    private static OrderManager createTestRecords() {

        OrderManager OrderController =
            new OrderManager();

        // SAMPLE CUSTOMERS
        Customer CustomerOne = new Customer(
            1,
            "Maria Santos",
            "09123456789",
            "Sample Address, Cebu City"
        );

        Customer CustomerTwo = new Customer(
            2,
            "Juan Reyes",
            "09234567890",
            "Sample Address, Mandaue City"
        );

        Customer CustomerThree = new Customer(
            3,
            "Ana Cruz",
            "09345678901",
            "Sample Address, Lapu-Lapu City"
        );

        // SAMPLE LAUNDRY SERVICE
        LaundryService Service = new LaundryService(
            1,
            "Wash and Fold",
            50.00,
            "Standard laundry washing and folding",
            LaundryService.Category.WASHING,
            LaundryService.PricingType.PER_KILO
        );

        // CREATE SAMPLE ORDERS
        LaundryOrder OrderOne =
            OrderController.createOrder(
                CustomerOne,
                Service,
                5.0
            );

        LaundryOrder OrderTwo =
            OrderController.createOrder(
                CustomerTwo,
                Service,
                7.0
            );

        OrderController.createOrder(
            CustomerThree,
            Service,
            3.0
        );

        OrderController.createOrder(
            CustomerOne,
            Service,
            4.0
        );

        // FULLY PAID ORDER WITH MULTIPLE PAYMENTS
        OrderController.recordPayment(
            OrderOne.getOrderId(),
            100.00,
            "Cash"
        );

        OrderController.recordPayment(
            OrderOne.getOrderId(),
            150.00,
            "GCash"
        );

        // PARTIALLY PAID ORDER
        OrderController.recordPayment(
            OrderTwo.getOrderId(),
            100.00,
            "Cash"
        );

        return OrderController;
    }

    // RUN AUTOMATED TESTS
    private static void runAutomatedTests() {

        PassedTests = 0;
        FailedTests = 0;

        OrderManager OrderController =
            createTestRecords();

        HistoryManager HistoryController =
            new HistoryManager(OrderController);

        System.out.println(
            "=========================================="
        );

        System.out.println(
            "       LAUNDRY CARE - HISTORY TEST"
        );

        System.out.println(
            "=========================================="
        );

        // TEST 1: ORDER HISTORY RETRIEVAL
        printSection("TEST 1 - ORDER HISTORY");

        List<LaundryOrder> Orders =
            HistoryController.getAllOrders();

        check(
            "Retrieve all four orders",
            Orders.size() == 4
        );

        check(
            "Correct total order count",
            HistoryController.getTotalOrderCount() == 4
        );

        check(
            "Retrieve existing order",
            HistoryController.findOrderById(1) != null
        );

        check(
            "Nonexistent order returns null",
            HistoryController.findOrderById(999) == null
        );

        check(
            "Most recent order appears first",
            !Orders.isEmpty() &&
            Orders.get(0).getOrderId() == 4
        );

        // TEST 2: PAYMENT HISTORY RETRIEVAL
        printSection("TEST 2 - PAYMENT HISTORY");

        List<Payment> Payments =
            HistoryController.getAllPayments();

        check(
            "Retrieve all three payment records",
            Payments.size() == 3
        );

        check(
            "Correct total payment count",
            HistoryController.getTotalPaymentCount() == 3
        );

        check(
            "Order 1 contains two payments",
            HistoryController
                .getPaymentsByOrderId(1).size() == 2
        );

        check(
            "Order 2 contains one payment",
            HistoryController
                .getPaymentsByOrderId(2).size() == 1
        );

        check(
            "Order 3 contains no payments",
            HistoryController
                .getPaymentsByOrderId(3).isEmpty()
        );

        check(
            "Order 4 contains no payments",
            HistoryController
                .getPaymentsByOrderId(4).isEmpty()
        );

        // TEST 3: FULLY PAID ORDER
        printSection("TEST 3 - FULLY PAID ORDER");

        checkAmount(
            "Order 1 total charges",
            250.00,
            HistoryController.getTotalCharges(1)
        );

        checkAmount(
            "Order 1 amount paid",
            250.00,
            HistoryController.getTotalPaid(1)
        );

        checkAmount(
            "Order 1 remaining balance",
            0.00,
            HistoryController.getOutstandingBalance(1)
        );

        check(
            "Order 1 payment status is Paid",
            "Paid".equalsIgnoreCase(
                HistoryController.getPaymentStatus(1)
            )
        );

        // TEST 4: PARTIALLY PAID ORDER
        printSection("TEST 4 - PARTIALLY PAID ORDER");

        checkAmount(
            "Order 2 total charges",
            350.00,
            HistoryController.getTotalCharges(2)
        );

        checkAmount(
            "Order 2 amount paid",
            100.00,
            HistoryController.getTotalPaid(2)
        );

        checkAmount(
            "Order 2 remaining balance",
            250.00,
            HistoryController.getOutstandingBalance(2)
        );

        check(
            "Order 2 payment status is Partially Paid",
            "Partially Paid".equalsIgnoreCase(
                HistoryController.getPaymentStatus(2)
            )
        );

        // TEST 5: UNPAID ORDER
        printSection("TEST 5 - UNPAID ORDER");

        checkAmount(
            "Order 3 total charges",
            150.00,
            HistoryController.getTotalCharges(3)
        );

        checkAmount(
            "Order 3 amount paid",
            0.00,
            HistoryController.getTotalPaid(3)
        );

        checkAmount(
            "Order 3 remaining balance",
            150.00,
            HistoryController.getOutstandingBalance(3)
        );

        check(
            "Order 3 payment status is Unpaid",
            "Unpaid".equalsIgnoreCase(
                HistoryController.getPaymentStatus(3)
            )
        );

        // TEST 6: SUMMARY STATISTICS
        printSection("TEST 6 - SUMMARY STATISTICS");

        checkAmount(
            "Total collected payments",
            350.00,
            HistoryController.getTotalCollected()
        );

        checkAmount(
            "Total outstanding balance",
            600.00,
            HistoryController.getTotalOutstanding()
        );

        check(
            "One fully paid order",
            HistoryController
                .getOrderCountByPaymentStatus("Paid") == 1
        );

        check(
            "One partially paid order",
            HistoryController
                .getOrderCountByPaymentStatus(
                    "Partially Paid"
                ) == 1
        );

        check(
            "Two unpaid orders",
            HistoryController
                .getOrderCountByPaymentStatus("Unpaid") == 2
        );

        // TEST 7: SEARCH FUNCTIONALITY
        printSection("TEST 7 - SEARCH FUNCTIONALITY");

        check(
            "Search Maria Santos",
            HistoryController
                .searchOrders("Maria Santos").size() == 2
        );

        check(
            "Search Juan Reyes",
            HistoryController
                .searchOrders("Juan Reyes").size() == 1
        );

        check(
            "Search is case insensitive",
            HistoryController
                .searchOrders("mArIa").size() == 2
        );

        check(
            "Search using phone number",
            HistoryController
                .searchOrders("09123456789").size() == 2
        );

        check(
            "Search using customer address",
            HistoryController
                .searchOrders("Mandaue City").size() == 1
        );

        check(
            "Nonexistent customer returns no results",
            HistoryController
                .searchOrders("Unknown Customer").isEmpty()
        );

        check(
            "Empty search returns all orders",
            HistoryController
                .searchOrders("").size() == 4
        );

        // TEST 8: PAYMENT STATUS FILTERING
        printSection("TEST 8 - PAYMENT STATUS FILTERING");

        check(
            "Filter fully paid orders",
            HistoryController.filterOrders(
                "", "Paid", null, null
            ).size() == 1
        );

        check(
            "Filter partially paid orders",
            HistoryController.filterOrders(
                "", "Partially Paid", null, null
            ).size() == 1
        );

        check(
            "Filter unpaid orders",
            HistoryController.filterOrders(
                "", "Unpaid", null, null
            ).size() == 2
        );

        check(
            "Filter all payment statuses",
            HistoryController.filterOrders(
                "", "All Statuses", null, null
            ).size() == 4
        );

        check(
            "Combine customer search and payment filter",
            HistoryController.filterOrders(
                "Maria", "Paid", null, null
            ).size() == 1
        );

        // TEST 9: DATE FILTERING
        printSection("TEST 9 - DATE FILTERING");

        LocalDate Today = LocalDate.now();

        check(
            "Filter orders created today",
            HistoryController.filterOrders(
                "", "All Statuses", Today, Today
            ).size() == 4
        );

        check(
            "Future date returns no orders",
            HistoryController.filterOrders(
                "",
                "All Statuses",
                Today.plusDays(1),
                Today.plusDays(2)
            ).isEmpty()
        );

        check(
            "Past date returns no orders",
            HistoryController.filterOrders(
                "",
                "All Statuses",
                Today.minusDays(2),
                Today.minusDays(1)
            ).isEmpty()
        );

        // TEST 10: CUSTOMER HISTORY
        printSection("TEST 10 - CUSTOMER HISTORY");

        check(
            "Customer 1 has two orders",
            HistoryController
                .getCustomerHistory(1).size() == 2
        );

        check(
            "Customer 2 has one order",
            HistoryController
                .getCustomerHistory(2).size() == 1
        );

        check(
            "Customer 3 has one order",
            HistoryController
                .getCustomerHistory(3).size() == 1
        );

        check(
            "Unknown customer has no orders",
            HistoryController
                .getCustomerHistory(999).isEmpty()
        );

        // TEST 11: PAYMENT RECORD ACCURACY
        printSection("TEST 11 - PAYMENT RECORD ACCURACY");

        List<Payment> OrderOnePayments =
            HistoryController.getPaymentsByOrderId(1);

        double RecordedTotal = 0;

        boolean CorrectOrderIds = true;
        boolean CorrectStatuses = true;
        boolean ValidDates = true;

        boolean HasCashPayment = false;
        boolean HasGCashPayment = false;

        for (Payment RecordedPayment :
                OrderOnePayments) {

            RecordedTotal +=
                RecordedPayment.getAmount();

            if (RecordedPayment.getOrderId() != 1) {

                CorrectOrderIds = false;
            }

            if (!"Completed".equalsIgnoreCase(
                    RecordedPayment.getPaymentStatus())) {

                CorrectStatuses = false;
            }

            if (RecordedPayment.getPaymentDate() == null) {

                ValidDates = false;
            }

            if ("Cash".equalsIgnoreCase(
                    RecordedPayment.getPaymentMethod())) {

                HasCashPayment = true;
            }

            if ("GCash".equalsIgnoreCase(
                    RecordedPayment.getPaymentMethod())) {

                HasGCashPayment = true;
            }
        }

        check(
            "Payments belong to the correct order",
            CorrectOrderIds
        );

        check(
            "Payment statuses are Completed",
            CorrectStatuses
        );

        check(
            "Payment dates are available",
            ValidDates
        );

        check(
            "Cash payment is preserved",
            HasCashPayment
        );

        check(
            "GCash payment is preserved",
            HasGCashPayment
        );

        checkAmount(
            "Combined payment amount",
            250.00,
            RecordedTotal
        );

        // TEST 12: INVALID INPUT HANDLING
        printSection("TEST 12 - INVALID INPUT HANDLING");

        boolean InvalidOrderRejected = false;

        try {

            HistoryController.getPaymentsByOrderId(999);

        } catch (IllegalArgumentException Exception) {

            InvalidOrderRejected = true;
        }

        check(
            "Invalid order ID is rejected",
            InvalidOrderRejected
        );

        boolean InvalidDateRejected = false;

        try {

            HistoryController.filterOrders(
                "",
                "All Statuses",
                Today.plusDays(1),
                Today
            );

        } catch (IllegalArgumentException Exception) {

            InvalidDateRejected = true;
        }

        check(
            "Invalid date range is rejected",
            InvalidDateRejected
        );

        // TEST 13: LIVE TRANSACTION CONSISTENCY
        printSection("TEST 13 - TRANSACTION CONSISTENCY");

        // COMPLETE REMAINING PAYMENT FOR ORDER 2
        OrderController.recordPayment(
            2,
            250.00,
            "GCash"
        );

        check(
            "New payment appears in history",
            HistoryController
                .getPaymentsByOrderId(2).size() == 2
        );

        check(
            "Previous payment remains recorded",
            HistoryController
                .getPaymentsByOrderId(2)
                .stream()
                .anyMatch(RecordedPayment ->
                    Math.abs(
                        RecordedPayment.getAmount() - 100.00
                    ) < 0.005
                    && "Cash".equalsIgnoreCase(
                        RecordedPayment.getPaymentMethod()
                    )
                )
        );

        checkAmount(
            "Updated amount paid",
            350.00,
            HistoryController.getTotalPaid(2)
        );

        checkAmount(
            "Updated remaining balance",
            0.00,
            HistoryController.getOutstandingBalance(2)
        );

        check(
            "Updated payment status is Paid",
            "Paid".equalsIgnoreCase(
                HistoryController.getPaymentStatus(2)
            )
        );

        checkAmount(
            "Updated total collected",
            600.00,
            HistoryController.getTotalCollected()
        );

        checkAmount(
            "Updated total outstanding",
            350.00,
            HistoryController.getTotalOutstanding()
        );

        check(
            "Original order records remain available",
            HistoryController.getTotalOrderCount() == 4
        );

        check(
            "All four payment records remain available",
            HistoryController.getTotalPaymentCount() == 4
        );

        // TEST 14: COLLECTION PROTECTION
        printSection("TEST 14 - COLLECTION PROTECTION");

        List<LaundryOrder> RetrievedOrders =
            HistoryController.getAllOrders();

        RetrievedOrders.clear();

        check(
            "Clearing retrieved list does not delete orders",
            HistoryController.getTotalOrderCount() == 4
        );

        List<Payment> RetrievedPayments =
            HistoryController.getAllPayments();

        RetrievedPayments.clear();

        check(
            "Clearing retrieved list does not delete payments",
            HistoryController.getTotalPaymentCount() == 4
        );

        // DISPLAY FINAL RESULTS
        printResults();

        if (FailedTests > 0) {

            System.exit(1);
        }
    }

    // CHECK BOOLEAN TEST RESULT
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

    // CHECK MONETARY VALUES
    private static void checkAmount(
            String Description,
            double Expected,
            double Actual) {

        boolean IsCorrect =
            Math.abs(Expected - Actual) < 0.005;

        check(
            Description
            + " | Expected: " + Expected
            + " | Actual: " + Actual,
            IsCorrect
        );
    }

    // DISPLAY TEST SECTION
    private static void printSection(String Title) {

        System.out.println();

        System.out.println(
            "------------------------------------------"
        );

        System.out.println(Title);

        System.out.println(
            "------------------------------------------"
        );
    }

    // DISPLAY FINAL TEST RESULTS
    private static void printResults() {

        int TotalTests =
            PassedTests + FailedTests;

        System.out.println();

        System.out.println(
            "=========================================="
        );

        System.out.println(
            "             TEST RESULTS"
        );

        System.out.println(
            "=========================================="
        );

        System.out.println(
            "Total Tests  : " + TotalTests
        );

        System.out.println(
            "Passed Tests : " + PassedTests
        );

        System.out.println(
            "Failed Tests : " + FailedTests
        );

        System.out.println(
            "=========================================="
        );

        if (FailedTests == 0) {

            System.out.println(
                "ALL HISTORY TESTS PASSED."
            );

        } else {

            System.out.println(
                "SOME HISTORY TESTS FAILED."
            );
        }
    }

    // LAUNCH SEPARATE GUI TESTING ENVIRONMENT
    private static void launchGUITest() {

        OrderManager OrderController =
            createTestRecords();

        JFrame Frame = new JFrame(
            "Laundry Care - History Testing"
        );

        Frame.setDefaultCloseOperation(
            JFrame.EXIT_ON_CLOSE
        );

        Frame.setSize(1200, 800);

        Frame.setMinimumSize(
            new Dimension(950, 650)
        );

        Frame.setLocationRelativeTo(null);

        Frame.setContentPane(
            new HistoryPanel(OrderController)
        );

        Frame.setVisible(true);

        System.out.println(
            "History GUI testing environment launched."
        );

        System.out.println(
            "Order 1: Maria Santos - Paid"
        );

        System.out.println(
            "Order 2: Juan Reyes - Partially Paid"
        );

        System.out.println(
            "Order 3: Ana Cruz - Unpaid"
        );

        System.out.println(
            "Order 4: Maria Santos - Unpaid"
        );
    }
}