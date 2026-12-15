package test;

import manager.OrderManager;
import manager.DailySummaryManager;

import model.Customer;
import model.LaundryService;
import model.LaundryOrder;
import model.Payment;
import model.DailySummary;

import view.DailySummaryPanel;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class DailySummaryTest {

    // TEST COUNTERS
    private static int PassedTests = 0;
    private static int FailedTests = 0;

    // TEST TRANSACTION DATES
    private static final LocalDate Today =
        LocalDate.now();

    private static final LocalDate Yesterday =
        Today.minusDays(1);

    private static final LocalDate Tomorrow =
        Today.plusDays(1);

    // MAIN METHOD
    public static void main(String[] args) {

        // INITIALIZE TEST DATA
        OrderManager OrderController =
            createTestData();

        DailySummaryManager SummaryController =
            new DailySummaryManager(OrderController);

        // RUN GUI TEST IF REQUESTED
        if (args.length > 0 &&
            "gui".equalsIgnoreCase(args[0])) {

            launchGUI(OrderController);
            return;
        }

        System.out.println(
            "========================================"
        );

        System.out.println(
            "DAILY TRANSACTION SUMMARY TEST"
        );

        System.out.println(
            "========================================"
        );

        // EXECUTE AUTOMATED TESTS
        testTodaySummary(SummaryController);

        testYesterdaySummary(SummaryController);

        testEmptySummary(SummaryController);

        testOrderStatuses(SummaryController);

        testPaymentStatuses(SummaryController);

        testDateFiltering(SummaryController);

        testPaymentRecords(SummaryController);

        testCollectionProtection(SummaryController);

        testInvalidDate(SummaryController);

        testLiveUpdates(
            OrderController,
            SummaryController
        );

        // DISPLAY FINAL TEST RESULTS
        System.out.println();

        System.out.println(
            "========================================"
        );

        System.out.println("TEST RESULTS");

        System.out.println(
            "Passed: " + PassedTests
        );

        System.out.println(
            "Failed: " + FailedTests
        );

        System.out.println(
            "Total: " + (PassedTests + FailedTests)
        );

        System.out.println(
            "========================================"
        );

        if (FailedTests == 0) {

            System.out.println(
                "ALL TESTS PASSED SUCCESSFULLY!"
            );

        } else {

            System.out.println(
                "SOME TESTS FAILED."
            );

            System.exit(1);
        }
    }

    // CREATE CONTROLLED TEST TRANSACTIONS
    private static OrderManager createTestData() {

        OrderManager OrderController =
            new OrderManager();

        // CREATE SAMPLE CUSTOMERS
        Customer CustomerOne = new Customer(
            1,
            "Maria Santos",
            "09171234567",
            "Mandaue City"
        );

        Customer CustomerTwo = new Customer(
            2,
            "Juan Reyes",
            "09181234567",
            "Lapu-Lapu City"
        );

        Customer CustomerThree = new Customer(
            3,
            "Ana Cruz",
            "09191234567",
            "Cebu City"
        );

        // CREATE SAMPLE LAUNDRY SERVICE
        LaundryService Service = new LaundryService(
            1,
            "Wash and Dry",
            50.00,
            "Regular laundry washing and drying.",
            LaundryService.Category.WASH_AND_DRY,
            LaundryService.PricingType.PER_KILO
        );

        // CREATE TODAY'S ORDERS
        LaundryOrder OrderOne = new DatedOrder(
            1,
            CustomerOne,
            Service,
            5.00,
            Today
        );

        LaundryOrder OrderTwo = new DatedOrder(
            2,
            CustomerTwo,
            Service,
            7.00,
            Today
        );

        LaundryOrder OrderThree = new DatedOrder(
            3,
            CustomerThree,
            Service,
            3.00,
            Today
        );

        // CREATE PREVIOUS-DAY ORDER
        LaundryOrder OrderFour = new DatedOrder(
            4,
            CustomerOne,
            Service,
            10.00,
            Yesterday
        );

        // REGISTER SAMPLE ORDERS
        OrderController.addOrder(OrderOne);
        OrderController.addOrder(OrderTwo);
        OrderController.addOrder(OrderThree);
        OrderController.addOrder(OrderFour);

        // RECORD TODAY'S PAYMENTS
        OrderController.addPayment(
            new DatedPayment(
                1,
                1,
                250.00,
                "Cash",
                Today.atTime(9, 0)
            )
        );

        OrderController.addPayment(
            new DatedPayment(
                2,
                2,
                100.00,
                "GCash",
                Today.atTime(10, 0)
            )
        );

        // RECORD PAYMENT FOR PREVIOUS-DAY ORDER
        OrderController.addPayment(
            new DatedPayment(
                3,
                4,
                200.00,
                "Cash",
                Today.atTime(11, 0)
            )
        );

        // UPDATE ORDER ONE TO RELEASED
        OrderController.updateOrderStatus(
            1, "Washing"
        );

        OrderController.updateOrderStatus(
            1, "Ready for Pickup"
        );

        OrderController.updateOrderStatus(
            1, "Released"
        );

        // UPDATE ORDER TWO TO WASHING
        OrderController.updateOrderStatus(
            2, "Washing"
        );

        // UPDATE ORDER FOUR TO READY FOR PICKUP
        OrderController.updateOrderStatus(
            4, "Washing"
        );

        OrderController.updateOrderStatus(
            4, "Ready for Pickup"
        );

        return OrderController;
    }

    // TEST TODAY'S TRANSACTION SUMMARY
    private static void testTodaySummary(
            DailySummaryManager SummaryController) {

        printSection("TODAY'S SUMMARY");

        DailySummary Summary =
            SummaryController.generateSummary(Today);

        check(
            "Correct summary date",
            Today.equals(Summary.getSummaryDate())
        );

        check(
            "Three orders created today",
            Summary.getTotalOrders() == 3
        );

        checkAmount(
            "Total order value",
            750.00,
            Summary.getTotalOrderValue()
        );

        checkAmount(
            "Actual payment collections",
            550.00,
            Summary.getTotalCollected()
        );

        checkAmount(
            "Current outstanding balance",
            400.00,
            Summary.getTotalOutstanding()
        );

        check(
            "Three completed payment transactions",
            Summary.getTotalPaymentTransactions() == 3
        );

        check(
            "Summary contains orders",
            Summary.hasOrders()
        );

        check(
            "Summary contains payments",
            Summary.hasPayments()
        );

        check(
            "Summary is not empty",
            !Summary.isEmpty()
        );
    }

    // TEST PREVIOUS-DAY TRANSACTION SUMMARY
    private static void testYesterdaySummary(
            DailySummaryManager SummaryController) {

        printSection("YESTERDAY'S SUMMARY");

        DailySummary Summary =
            SummaryController.generateSummary(
                Yesterday
            );

        check(
            "Correct previous transaction date",
            Yesterday.equals(
                Summary.getSummaryDate()
            )
        );

        check(
            "One previous-day order",
            Summary.getTotalOrders() == 1
        );

        checkAmount(
            "Previous-day order value",
            500.00,
            Summary.getTotalOrderValue()
        );

        checkAmount(
            "No payments collected yesterday",
            0.00,
            Summary.getTotalCollected()
        );

        checkAmount(
            "Current balance of previous-day order",
            300.00,
            Summary.getTotalOutstanding()
        );

        check(
            "No previous-day payment transactions",
            Summary.getTotalPaymentTransactions() == 0
        );

        check(
            "Previous-day order exists",
            Summary.hasOrders()
        );

        check(
            "Previous-day payment list is empty",
            !Summary.hasPayments()
        );
    }

    // TEST DATE WITHOUT TRANSACTIONS
    private static void testEmptySummary(
            DailySummaryManager SummaryController) {

        printSection("EMPTY TRANSACTION DATE");

        DailySummary Summary =
            SummaryController.generateSummary(
                Tomorrow
            );

        check(
            "No orders",
            Summary.getTotalOrders() == 0
        );

        checkAmount(
            "Zero order value",
            0.00,
            Summary.getTotalOrderValue()
        );

        checkAmount(
            "Zero payment collections",
            0.00,
            Summary.getTotalCollected()
        );

        checkAmount(
            "Zero outstanding balance",
            0.00,
            Summary.getTotalOutstanding()
        );

        check(
            "No payment transactions",
            Summary.getTotalPaymentTransactions() == 0
        );

        check(
            "Empty order collection",
            Summary.getDailyOrders().isEmpty()
        );

        check(
            "Empty payment collection",
            Summary.getDailyPayments().isEmpty()
        );

        check(
            "Summary correctly identified as empty",
            Summary.isEmpty()
        );
    }

    // TEST ORDER STATUS BREAKDOWN
    private static void testOrderStatuses(
            DailySummaryManager SummaryController) {

        printSection("ORDER STATUS BREAKDOWN");

        DailySummary Summary =
            SummaryController.generateSummary(Today);

        check(
            "One received order",
            Summary.getReceivedOrders() == 1
        );

        check(
            "One washing order",
            Summary.getWashingOrders() == 1
        );

        check(
            "No ready-for-pickup orders today",
            Summary.getReadyForPickupOrders() == 0
        );

        check(
            "One released order",
            Summary.getReleasedOrders() == 1
        );

        check(
            "No other order statuses",
            Summary.getOtherOrders() == 0
        );

        int TotalStatuses =
            Summary.getReceivedOrders()
            + Summary.getWashingOrders()
            + Summary.getReadyForPickupOrders()
            + Summary.getReleasedOrders()
            + Summary.getOtherOrders();

        check(
            "Order status counts are consistent",
            TotalStatuses == Summary.getTotalOrders()
        );

        DailySummary PreviousSummary =
            SummaryController.generateSummary(
                Yesterday
            );

        check(
            "One previous-day ready-for-pickup order",
            PreviousSummary
                .getReadyForPickupOrders() == 1
        );
    }

    // TEST PAYMENT STATUS BREAKDOWN
    private static void testPaymentStatuses(
            DailySummaryManager SummaryController) {

        printSection("PAYMENT STATUS BREAKDOWN");

        DailySummary Summary =
            SummaryController.generateSummary(Today);

        check(
            "One fully paid order",
            Summary.getPaidOrders() == 1
        );

        check(
            "One partially paid order",
            Summary.getPartiallyPaidOrders() == 1
        );

        check(
            "One unpaid order",
            Summary.getUnpaidOrders() == 1
        );

        int TotalStatuses =
            Summary.getPaidOrders()
            + Summary.getPartiallyPaidOrders()
            + Summary.getUnpaidOrders();

        check(
            "Payment status counts are consistent",
            TotalStatuses == Summary.getTotalOrders()
        );

        DailySummary PreviousSummary =
            SummaryController.generateSummary(
                Yesterday
            );

        check(
            "Previous-day order is partially paid",
            PreviousSummary
                .getPartiallyPaidOrders() == 1
        );
    }

    // TEST DATE FILTERING
    private static void testDateFiltering(
            DailySummaryManager SummaryController) {

        printSection("DATE FILTERING");

        check(
            "Today's order filter",
            SummaryController
                .getOrdersByDate(Today).size() == 3
        );

        check(
            "Yesterday's order filter",
            SummaryController
                .getOrdersByDate(Yesterday).size() == 1
        );

        check(
            "Today's payment filter",
            SummaryController
                .getPaymentsByDate(Today).size() == 3
        );

        check(
            "Yesterday's payment filter",
            SummaryController
                .getPaymentsByDate(Yesterday).isEmpty()
        );

        checkAmount(
            "Independent order value calculation",
            750.00,
            SummaryController.getTotalOrderValue(Today)
        );

        checkAmount(
            "Independent collection calculation",
            550.00,
            SummaryController.getTotalCollected(Today)
        );

        checkAmount(
            "Independent outstanding calculation",
            400.00,
            SummaryController.getTotalOutstanding(Today)
        );

        check(
            "Current date summary generation",
            Today.equals(
                SummaryController
                    .generateTodaySummary()
                    .getSummaryDate()
            )
        );
    }

    // TEST DAILY PAYMENT RECORDS
    private static void testPaymentRecords(
            DailySummaryManager SummaryController) {

        printSection("PAYMENT RECORD ACCURACY");

        DailySummary Summary =
            SummaryController.generateSummary(Today);

        boolean PreviousOrderPaymentFound = false;
        boolean AllDatesMatch = true;
        boolean AllPaymentsCompleted = true;

        double TotalPayments = 0.00;

        for (Payment PaymentRecord :
                Summary.getDailyPayments()) {

            if (PaymentRecord.getOrderId() == 4) {

                PreviousOrderPaymentFound = true;
            }

            if (!Today.equals(
                    PaymentRecord.getPaymentDate()
                        .toLocalDate())) {

                AllDatesMatch = false;
            }

            if (!"Completed".equalsIgnoreCase(
                    PaymentRecord.getPaymentStatus())) {

                AllPaymentsCompleted = false;
            }

            TotalPayments += PaymentRecord.getAmount();
        }

        check(
            "Payment for previous-day order included",
            PreviousOrderPaymentFound
        );

        check(
            "All payment dates match selected date",
            AllDatesMatch
        );

        check(
            "Only completed payments are included",
            AllPaymentsCompleted
        );

        checkAmount(
            "Payment records match collected total",
            Summary.getTotalCollected(),
            TotalPayments
        );

        check(
            "Payments sorted newest first",
            Summary.getDailyPayments()
                .get(0).getPaymentId() == 3
        );

        check(
            "Associated order can be retrieved",
            SummaryController.findOrderById(4) != null
        );
    }

    // TEST DEFENSIVE COLLECTION COPIES
    private static void testCollectionProtection(
            DailySummaryManager SummaryController) {

        printSection("COLLECTION PROTECTION");

        DailySummary Summary =
            SummaryController.generateSummary(Today);

        Summary.getDailyOrders().clear();
        Summary.getDailyPayments().clear();

        check(
            "Original order collection protected",
            Summary.getDailyOrders().size() == 3
        );

        check(
            "Original payment collection protected",
            Summary.getDailyPayments().size() == 3
        );

        check(
            "Backend order records remain unchanged",
            SummaryController.getTotalOrders(Today) == 3
        );

        check(
            "Backend payment records remain unchanged",
            SummaryController
                .getTotalPaymentTransactions(Today) == 3
        );
    }

    // TEST INVALID DATE INPUT
    private static void testInvalidDate(
            DailySummaryManager SummaryController) {

        printSection("INPUT VALIDATION");

        boolean InvalidDateRejected = false;

        try {

            SummaryController.generateSummary(null);

        } catch (IllegalArgumentException Exception) {

            InvalidDateRejected = true;
        }

        check(
            "Null summary date rejected",
            InvalidDateRejected
        );

        boolean InvalidManagerRejected = false;

        try {

            new DailySummaryManager(null);

        } catch (IllegalArgumentException Exception) {

            InvalidManagerRejected = true;
        }

        check(
            "Null order manager rejected",
            InvalidManagerRejected
        );
    }

    // TEST LIVE TRANSACTION UPDATES
    private static void testLiveUpdates(
            OrderManager OrderController,
            DailySummaryManager SummaryController) {

        printSection("LIVE TRANSACTION UPDATES");

        // SAVE ORIGINAL SUMMARY
        DailySummary OriginalSummary =
            SummaryController.generateSummary(Today);

        // COMPLETE PAYMENT FOR ORDER TWO
        OrderController.addPayment(
            new DatedPayment(
                4,
                2,
                250.00,
                "GCash",
                Today.atTime(13, 0)
            )
        );

        // GENERATE UPDATED SUMMARY
        DailySummary UpdatedSummary =
            SummaryController.generateSummary(Today);

        checkAmount(
            "Updated payment collections",
            800.00,
            UpdatedSummary.getTotalCollected()
        );

        checkAmount(
            "Updated outstanding balance",
            150.00,
            UpdatedSummary.getTotalOutstanding()
        );

        checkAmount(
            "Original order value remains unchanged",
            750.00,
            UpdatedSummary.getTotalOrderValue()
        );

        check(
            "Two orders are now fully paid",
            UpdatedSummary.getPaidOrders() == 2
        );

        check(
            "No partially paid orders remain today",
            UpdatedSummary.getPartiallyPaidOrders() == 0
        );

        check(
            "Four completed payment transactions",
            UpdatedSummary
                .getTotalPaymentTransactions() == 4
        );

        checkAmount(
            "Original calculated summary preserved",
            550.00,
            OriginalSummary.getTotalCollected()
        );

        // TEST NONCOMPLETED PAYMENT EXCLUSION
        Payment UpdatedPayment =
            OrderController.getAllPayments()
                .stream()
                .filter(Record ->
                    Record.getPaymentId() == 4)
                .findFirst()
                .orElseThrow();

        UpdatedPayment.setPaymentStatus("Pending");

        DailySummary PendingSummary =
            SummaryController.generateSummary(Today);

        checkAmount(
            "Pending payment excluded from collections",
            550.00,
            PendingSummary.getTotalCollected()
        );

        check(
            "Pending payment excluded from count",
            PendingSummary
                .getTotalPaymentTransactions() == 3
        );

        // RESTORE COMPLETED PAYMENT
        UpdatedPayment.setPaymentStatus("Completed");

        // TEST ORDER STATUS UPDATE
        OrderController.updateOrderStatus(
            2, "Ready for Pickup"
        );

        DailySummary StatusSummary =
            SummaryController.generateSummary(Today);

        check(
            "Updated order status reflected",
            StatusSummary.getReadyForPickupOrders() == 1
        );

        check(
            "Previous washing count updated",
            StatusSummary.getWashingOrders() == 0
        );

        // RECORD PAYMENT ON A DATE WITHOUT NEW ORDERS
        OrderController.addPayment(
            new DatedPayment(
                5,
                3,
                50.00,
                "Cash",
                Tomorrow.atTime(9, 0)
            )
        );

        DailySummary PaymentOnlySummary =
            SummaryController.generateSummary(Tomorrow);

        check(
            "Payment-only date has no new orders",
            PaymentOnlySummary.getTotalOrders() == 0
        );

        checkAmount(
            "Payment-only date has actual collections",
            50.00,
            PaymentOnlySummary.getTotalCollected()
        );

        check(
            "Payment-only summary is not empty",
            !PaymentOnlySummary.isEmpty()
        );

        checkAmount(
            "Later payment excluded from today's collections",
            800.00,
            SummaryController.getTotalCollected(Today)
        );
    }

    // LAUNCH SEPARATE GUI TEST
    private static void launchGUI(
            OrderManager OrderController) {

        SwingUtilities.invokeLater(() -> {

            JFrame Frame = new JFrame(
                "Daily Transaction Summary - GUI Test"
            );

            Frame.setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
            );

            Frame.setSize(1100, 800);
            Frame.setLocationRelativeTo(null);

            Frame.add(
                new DailySummaryPanel(OrderController)
            );

            Frame.setVisible(true);
        });
    }

    // DISPLAY TEST SECTION
    private static void printSection(String Title) {

        System.out.println();
        System.out.println("--- " + Title + " ---");
    }

    // CHECK TEST CONDITION
    private static void check(
            String TestName,
            boolean Condition) {

        if (Condition) {

            PassedTests++;

            System.out.println(
                "[PASS] " + TestName
            );

        } else {

            FailedTests++;

            System.out.println(
                "[FAIL] " + TestName
            );
        }
    }

    // CHECK FINANCIAL AMOUNT
    private static void checkAmount(
            String TestName,
            double Expected,
            double Actual) {

        boolean IsCorrect =
            Math.abs(Expected - Actual) < 0.001;

        check(
            TestName
            + " | Expected: " + Expected
            + " | Actual: " + Actual,
            IsCorrect
        );
    }

    // TEST-SPECIFIC ORDER WITH CONTROLLED DATE
    private static class DatedOrder
            extends LaundryOrder {

        private final LocalDate TestDate;

        public DatedOrder(
                int OrderId,
                Customer CustomerRecord,
                LaundryService Service,
                double Weight,
                LocalDate TestDate) {

            super(
                OrderId,
                CustomerRecord,
                Service,
                Weight
            );

            this.TestDate = TestDate;
        }

        @Override
        public LocalDate getOrderDate() {

            return this.TestDate;
        }
    }

    // TEST-SPECIFIC PAYMENT WITH CONTROLLED DATE
    private static class DatedPayment
            extends Payment {

        private final LocalDateTime TestDate;

        public DatedPayment(
                int PaymentId,
                int OrderId,
                double Amount,
                String PaymentMethod,
                LocalDateTime TestDate) {

            super(
                PaymentId,
                OrderId,
                Amount,
                PaymentMethod
            );

            this.TestDate = TestDate;
        }

        @Override
        public LocalDateTime getPaymentDate() {

            return this.TestDate;
        }
    }
}