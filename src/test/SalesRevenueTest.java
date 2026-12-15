package test;

import manager.OrderManager;
import manager.SalesRevenueManager;
import manager.DailySummaryManager;

import model.Customer;
import model.LaundryService;
import model.LaundryOrder;
import model.Payment;
import model.RevenueSummaryRow;
import model.SalesRevenueReport;
import model.DailySummary;

import view.ReportsPanel;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import java.awt.Dimension;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.DayOfWeek;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

public class SalesRevenueTest {

    // TEST COUNTERS
    private static int PassedTests = 0;
    private static int FailedTests = 0;

    // TEST DATES
    private static final LocalDate Today = LocalDate.now();

    private static final LocalDate Yesterday =
            Today.minusDays(1);

    private static final LocalDate PreviousDay =
            Today.minusDays(2);

    private static final LocalDate EarlierDate =
            Today.minusDays(4);

    private static final LocalDate Tomorrow =
            Today.plusDays(1);

    // MAIN METHOD
    public static void main(String[] args) {

        // INITIALIZE TEST RECORDS
        OrderManager OrderController = createTestData();

        // LAUNCH GUI TEST IF REQUESTED
        if (args.length > 0
                && "gui".equalsIgnoreCase(args[0])) {

            launchGUITest(OrderController);
            return;
        }

        // INITIALIZE REPORTING MANAGER
        SalesRevenueManager RevenueController =
                new SalesRevenueManager(OrderController);

        System.out.println(
                "==========================================");

        System.out.println(
                "    SALES AND REVENUE REPORTING TEST");

        System.out.println(
                "==========================================");

        // EXECUTE AUTOMATED TESTS
        testCompleteReport(RevenueController);
        testSingleDateReport(RevenueController);
        testDateRangeFiltering(RevenueController);
        testPaymentStatuses(RevenueController);
        testFinancialBreakdown(RevenueController);
        testEarlierOrderPayments(RevenueController);
        testEmptyReport(RevenueController);
        testFinancialIndicators(RevenueController);
        testIndividualMethods(RevenueController);
        testQuickReportingPeriods(RevenueController);
        testCollectionProtection(RevenueController);
        testInvalidDateRanges(RevenueController);
        testDailySummaryConsistency(OrderController,
                RevenueController);

        testLiveUpdates(OrderController,
                RevenueController);

        // DISPLAY FINAL TEST RESULTS
        System.out.println();

        System.out.println(
                "==========================================");

        System.out.println("FINAL TEST RESULTS");

        System.out.println(
                "Passed Tests: " + PassedTests);

        System.out.println(
                "Failed Tests: " + FailedTests);

        System.out.println(
                "Total Tests: "
                        + (PassedTests + FailedTests));

        if (FailedTests == 0) {

            System.out.println(
                    "RESULT: ALL TESTS PASSED");

        } else {

            System.out.println(
                    "RESULT: SOME TESTS FAILED");
        }

        System.out.println(
                "==========================================");

        if (FailedTests > 0) {
            System.exit(1);
        }
    }

    // CREATE CONTROLLED TEST RECORDS
    private static OrderManager createTestData() {

        OrderManager OrderController =
                new OrderManager();

        // CREATE SAMPLE CUSTOMERS
        Customer CustomerOne = new Customer(
                1,
                "Maria Santos",
                "09171234567",
                "Mandaue City");

        Customer CustomerTwo = new Customer(
                2,
                "Juan Reyes",
                "09181234567",
                "Lapu-Lapu City");

        Customer CustomerThree = new Customer(
                3,
                "Ana Cruz",
                "09191234567",
                "Cebu City");

        // CREATE SAMPLE LAUNDRY SERVICE
        LaundryService Service = new LaundryService(
                1,
                "Wash and Dry",
                50.00,
                "Standard laundry washing and drying service.",
                LaundryService.Category.WASH_AND_DRY,
                LaundryService.PricingType.PER_KILO);

        // CREATE SAMPLE LAUNDRY ORDERS
        LaundryOrder OrderOne = new DatedOrder(
                1,
                CustomerOne,
                Service,
                10.00,
                PreviousDay);

        LaundryOrder OrderTwo = new DatedOrder(
                2,
                CustomerTwo,
                Service,
                15.00,
                Yesterday);

        LaundryOrder OrderThree = new DatedOrder(
                3,
                CustomerThree,
                Service,
                8.00,
                Today);

        LaundryOrder OrderFour = new DatedOrder(
                4,
                CustomerOne,
                Service,
                12.00,
                EarlierDate);

        // REGISTER SAMPLE ORDERS
        OrderController.addOrder(OrderOne);
        OrderController.addOrder(OrderTwo);
        OrderController.addOrder(OrderThree);
        OrderController.addOrder(OrderFour);

        // RECORD FULL PAYMENT FOR ORDER ONE
        OrderController.addPayment(
                new DatedPayment(
                        1,
                        1,
                        500.00,
                        "Cash",
                        PreviousDay.atTime(9, 0)));

        // RECORD PAYMENT FOR AN EARLIER ORDER
        OrderController.addPayment(
                new DatedPayment(
                        2,
                        4,
                        600.00,
                        "GCash",
                        Yesterday.atTime(10, 0)));

        // RECORD PARTIAL PAYMENT FOR ORDER TWO
        OrderController.addPayment(
                new DatedPayment(
                        3,
                        2,
                        300.00,
                        "Cash",
                        Today.atTime(11, 0)));

        return OrderController;
    }

    // TEST COMPLETE REPORT
    private static void testCompleteReport(
            SalesRevenueManager RevenueController) {

        printSection("COMPLETE REPORT");

        SalesRevenueReport Report =
                RevenueController.generateReport(
                        PreviousDay,
                        Today);

        check("Correct starting date",
                PreviousDay.equals(Report.getStartDate()));

        check("Correct ending date",
                Today.equals(Report.getEndDate()));

        check("Correct total orders",
                Report.getTotalOrders() == 3);

        checkAmount("Correct total sales",
                1650.00,
                Report.getTotalSales());

        checkAmount("Correct actual revenue",
                1400.00,
                Report.getActualRevenue());

        checkAmount("Correct outstanding balance",
                850.00,
                Report.getOutstandingBalance());

        check("Correct payment transaction count",
                Report.getPaymentTransactions() == 3);

        check("Correct order record count",
                Report.getReportOrders().size() == 3);

        check("Correct payment record count",
                Report.getReportPayments().size() == 3);

        check("Report contains transaction activity",
                !Report.isEmpty());
    }

    // TEST SINGLE DATE REPORT
    private static void testSingleDateReport(
            SalesRevenueManager RevenueController) {

        printSection("SINGLE DATE REPORT");

        SalesRevenueReport Report =
                RevenueController.generateReport(
                        Today,
                        Today);

        check("Correct single-day order count",
                Report.getTotalOrders() == 1);

        checkAmount("Correct single-day sales",
                400.00,
                Report.getTotalSales());

        checkAmount("Correct single-day revenue",
                300.00,
                Report.getActualRevenue());

        checkAmount("Correct single-day outstanding balance",
                400.00,
                Report.getOutstandingBalance());

        check("Correct single-day payment count",
                Report.getPaymentTransactions() == 1);

        check("Single-day report contains one summary row",
                Report.getSummaryRows().size() == 1);
    }

    // TEST DATE RANGE FILTERING
    private static void testDateRangeFiltering(
            SalesRevenueManager RevenueController) {

        printSection("DATE RANGE FILTERING");

        List<LaundryOrder> Orders =
                RevenueController.getOrdersByDateRange(
                        PreviousDay,
                        Today);

        List<Payment> Payments =
                RevenueController.getPaymentsByDateRange(
                        PreviousDay,
                        Today);

        check("Starting date is included",
                Orders.stream().anyMatch(
                        Order -> Order.getOrderId() == 1));

        check("Ending date is included",
                Orders.stream().anyMatch(
                        Order -> Order.getOrderId() == 3));

        check("Earlier order is excluded",
                Orders.stream().noneMatch(
                        Order -> Order.getOrderId() == 4));

        check("Earlier order payment is included",
                Payments.stream().anyMatch(
                        PaymentRecord ->
                                PaymentRecord.getOrderId() == 4));

        check("Payment starting date is included",
                Payments.stream().anyMatch(
                        PaymentRecord ->
                                PaymentRecord.getPaymentId() == 1));

        check("Payment ending date is included",
                Payments.stream().anyMatch(
                        PaymentRecord ->
                                PaymentRecord.getPaymentId() == 3));

        check("Orders are sorted newest first",
                Orders.get(0).getOrderId() == 3);

        check("Payments are sorted newest first",
                Payments.get(0).getPaymentId() == 3);
    }

    // TEST PAYMENT STATUS COUNTS
    private static void testPaymentStatuses(
            SalesRevenueManager RevenueController) {

        printSection("PAYMENT STATUS COUNTS");

        SalesRevenueReport Report =
                RevenueController.generateReport(
                        PreviousDay,
                        Today);

        check("Correct paid order count",
                Report.getPaidOrders() == 1);

        check("Correct partially paid order count",
                Report.getPartiallyPaidOrders() == 1);

        check("Correct unpaid order count",
                Report.getUnpaidOrders() == 1);

        check("Payment statuses equal total orders",
                Report.getPaidOrders()
                        + Report.getPartiallyPaidOrders()
                        + Report.getUnpaidOrders()
                        == Report.getTotalOrders());
    }

    // TEST DAILY FINANCIAL BREAKDOWN
    private static void testFinancialBreakdown(
            SalesRevenueManager RevenueController) {

        printSection("DAILY FINANCIAL BREAKDOWN");

        SalesRevenueReport Report =
                RevenueController.generateReport(
                        PreviousDay,
                        Today);

        List<RevenueSummaryRow> Rows =
                Report.getSummaryRows();

        check("Correct number of daily summary rows",
                Rows.size() == 3);

        RevenueSummaryRow FirstRow = Rows.get(0);
        RevenueSummaryRow SecondRow = Rows.get(1);
        RevenueSummaryRow ThirdRow = Rows.get(2);

        // VERIFY FIRST REPORTING DATE
        check("First summary date is correct",
                PreviousDay.equals(
                        FirstRow.getReportDate()));

        checkAmount("First date sales",
                500.00,
                FirstRow.getTotalSales());

        checkAmount("First date revenue",
                500.00,
                FirstRow.getActualRevenue());

        checkAmount("First date outstanding balance",
                0.00,
                FirstRow.getOutstandingBalance());

        // VERIFY SECOND REPORTING DATE
        check("Second summary date is correct",
                Yesterday.equals(
                        SecondRow.getReportDate()));

        checkAmount("Second date sales",
                750.00,
                SecondRow.getTotalSales());

        checkAmount("Second date revenue",
                600.00,
                SecondRow.getActualRevenue());

        checkAmount("Second date outstanding balance",
                450.00,
                SecondRow.getOutstandingBalance());

        // VERIFY THIRD REPORTING DATE
        check("Third summary date is correct",
                Today.equals(
                        ThirdRow.getReportDate()));

        checkAmount("Third date sales",
                400.00,
                ThirdRow.getTotalSales());

        checkAmount("Third date revenue",
                300.00,
                ThirdRow.getActualRevenue());

        checkAmount("Third date outstanding balance",
                400.00,
                ThirdRow.getOutstandingBalance());

        // VERIFY SUMMARY TOTALS
        double TotalSales = 0.00;
        double ActualRevenue = 0.00;
        double OutstandingBalance = 0.00;

        int TotalOrders = 0;
        int PaymentTransactions = 0;

        for (RevenueSummaryRow Row : Rows) {

            TotalSales += Row.getTotalSales();
            ActualRevenue += Row.getActualRevenue();

            OutstandingBalance +=
                    Row.getOutstandingBalance();

            TotalOrders += Row.getTotalOrders();

            PaymentTransactions +=
                    Row.getPaymentTransactions();
        }

        checkAmount("Summary sales equal report sales",
                Report.getTotalSales(),
                TotalSales);

        checkAmount("Summary revenue equals report revenue",
                Report.getActualRevenue(),
                ActualRevenue);

        checkAmount("Summary balances equal report balance",
                Report.getOutstandingBalance(),
                OutstandingBalance);

        check("Summary orders equal report orders",
                TotalOrders == Report.getTotalOrders());

        check("Summary payments equal report payments",
                PaymentTransactions
                        == Report.getPaymentTransactions());
    }

    // TEST PAYMENTS FROM EARLIER ORDERS
    private static void testEarlierOrderPayments(
            SalesRevenueManager RevenueController) {

        printSection("EARLIER ORDER PAYMENTS");

        SalesRevenueReport Report =
                RevenueController.generateReport(
                        EarlierDate,
                        EarlierDate);

        check("Earlier order is retrieved",
                Report.getTotalOrders() == 1);

        checkAmount("Earlier order sales",
                600.00,
                Report.getTotalSales());

        checkAmount("Later payment excluded from earlier revenue",
                0.00,
                Report.getActualRevenue());

        checkAmount("Current balance reflects later payment",
                0.00,
                Report.getOutstandingBalance());

        check("Earlier order is currently paid",
                Report.getPaidOrders() == 1);

        SalesRevenueReport FullReport =
                RevenueController.generateReport(
                        EarlierDate,
                        Today);

        check("Expanded period contains all orders",
                FullReport.getTotalOrders() == 4);

        checkAmount("Expanded period total sales",
                2250.00,
                FullReport.getTotalSales());

        checkAmount("Payments are not double-counted",
                1400.00,
                FullReport.getActualRevenue());

        check("Expanded period contains all five dates",
                FullReport.getSummaryRows().size() == 5);

        check("Inactive date contains an empty summary row",
                FullReport.getSummaryRows().get(1).isEmpty());
    }

    // TEST EMPTY REPORT
    private static void testEmptyReport(
            SalesRevenueManager RevenueController) {

        printSection("EMPTY REPORT");

        SalesRevenueReport Report =
                RevenueController.generateReport(
                        Tomorrow,
                        Tomorrow);

        check("Empty report has zero orders",
                Report.getTotalOrders() == 0);

        checkAmount("Empty report has zero sales",
                0.00,
                Report.getTotalSales());

        checkAmount("Empty report has zero revenue",
                0.00,
                Report.getActualRevenue());

        checkAmount("Empty report has zero balance",
                0.00,
                Report.getOutstandingBalance());

        check("Empty report has zero payments",
                Report.getPaymentTransactions() == 0);

        check("Empty report is correctly identified",
                Report.isEmpty());

        check("Empty report contains one date row",
                Report.getSummaryRows().size() == 1);

        check("Empty date row has no activity",
                Report.getSummaryRows().get(0).isEmpty());

        checkAmount("Empty report average order value",
                0.00,
                Report.getAverageOrderValue());

        checkAmount("Empty report average payment amount",
                0.00,
                Report.getAveragePaymentAmount());
    }

    // TEST ADDITIONAL FINANCIAL INDICATORS
    private static void testFinancialIndicators(
            SalesRevenueManager RevenueController) {

        printSection("FINANCIAL INDICATORS");

        SalesRevenueReport Report =
                RevenueController.generateReport(
                        PreviousDay,
                        Today);

        checkAmount("Correct average order value",
                550.00,
                Report.getAverageOrderValue());

        checkAmount("Correct average payment amount",
                466.67,
                Report.getAveragePaymentAmount());

        check("Report correctly identifies existing orders",
                Report.hasOrders());

        check("Report correctly identifies existing payments",
                Report.hasPayments());
    }

    // TEST INDIVIDUAL MANAGER METHODS
    private static void testIndividualMethods(
            SalesRevenueManager RevenueController) {

        printSection("INDIVIDUAL MANAGER METHODS");

        check("Correct total orders method",
                RevenueController.getTotalOrders(
                        PreviousDay,
                        Today) == 3);

        checkAmount("Correct total sales method",
                1650.00,
                RevenueController.getTotalSales(
                        PreviousDay,
                        Today));

        checkAmount("Correct actual revenue method",
                1400.00,
                RevenueController.getActualRevenue(
                        PreviousDay,
                        Today));

        checkAmount("Correct outstanding balance method",
                850.00,
                RevenueController.getOutstandingBalance(
                        PreviousDay,
                        Today));

        check("Correct payment transaction method",
                RevenueController.getPaymentTransactions(
                        PreviousDay,
                        Today) == 3);

        check("Existing order can be retrieved",
                RevenueController.findOrderById(1) != null);

        check("Nonexistent order returns null",
                RevenueController.findOrderById(999) == null);

        checkAmount("Correct individual order payment",
                300.00,
                RevenueController.getTotalPaid(2));

        checkAmount("Correct individual order balance",
                450.00,
                RevenueController.getOutstandingBalance(2));

        check("Correct individual order payment status",
                "Partially Paid".equalsIgnoreCase(
                        RevenueController.getPaymentStatus(2)));
    }

    // TEST QUICK REPORTING PERIODS
    private static void testQuickReportingPeriods(
            SalesRevenueManager RevenueController) {

        printSection("QUICK REPORTING PERIODS");

        SalesRevenueReport TodayReport =
                RevenueController.generateTodayReport();

        SalesRevenueReport WeekReport =
                RevenueController.generateWeeklyReport();

        SalesRevenueReport MonthReport =
                RevenueController.generateMonthlyReport();

        SalesRevenueReport YearReport =
                RevenueController.generateYearlyReport();

        LocalDate WeekStart = Today.with(
                TemporalAdjusters.previousOrSame(
                        DayOfWeek.MONDAY));

        check("Today report starts today",
                Today.equals(TodayReport.getStartDate()));

        check("Today report ends today",
                Today.equals(TodayReport.getEndDate()));

        check("Weekly report starts on Monday",
                WeekStart.equals(WeekReport.getStartDate()));

        check("Weekly report ends today",
                Today.equals(WeekReport.getEndDate()));

        check("Monthly report starts on first day",
                Today.withDayOfMonth(1).equals(
                        MonthReport.getStartDate()));

        check("Monthly report ends today",
                Today.equals(MonthReport.getEndDate()));

        check("Yearly report starts on January 1",
                Today.withDayOfYear(1).equals(
                        YearReport.getStartDate()));

        check("Yearly report ends today",
                Today.equals(YearReport.getEndDate()));
    }

    // TEST DEFENSIVE COLLECTION COPIES
    private static void testCollectionProtection(
            SalesRevenueManager RevenueController) {

        printSection("COLLECTION PROTECTION");

        SalesRevenueReport Report =
                RevenueController.generateReport(
                        PreviousDay,
                        Today);

        List<LaundryOrder> Orders =
                Report.getReportOrders();

        List<Payment> Payments =
                Report.getReportPayments();

        List<RevenueSummaryRow> Rows =
                Report.getSummaryRows();

        Orders.clear();
        Payments.clear();
        Rows.clear();

        check("Original report orders remain protected",
                Report.getReportOrders().size() == 3);

        check("Original report payments remain protected",
                Report.getReportPayments().size() == 3);

        check("Original summary rows remain protected",
                Report.getSummaryRows().size() == 3);

        check("Backend records remain unaffected",
                RevenueController.getTotalOrders(
                        PreviousDay,
                        Today) == 3);
    }

    // TEST INVALID DATE RANGES
    private static void testInvalidDateRanges(
            SalesRevenueManager RevenueController) {

        printSection("INVALID DATE RANGES");

        expectIllegalArgument(
                "Reversed date range is rejected",
                () -> RevenueController.generateReport(
                        Today,
                        PreviousDay));

        expectIllegalArgument(
                "Null starting date is rejected",
                () -> RevenueController.generateReport(
                        null,
                        Today));

        expectIllegalArgument(
                "Null ending date is rejected",
                () -> RevenueController.generateReport(
                        PreviousDay,
                        null));

        expectIllegalArgument(
                "Null order manager is rejected",
                () -> new SalesRevenueManager(null));
    }

    // TEST CONSISTENCY WITH ISSUE 20
    private static void testDailySummaryConsistency(
            OrderManager OrderController,
            SalesRevenueManager RevenueController) {

        printSection("DAILY SUMMARY CONSISTENCY");

        DailySummaryManager DailyController =
                new DailySummaryManager(OrderController);

        DailySummary DailyReport =
                DailyController.generateSummary(Today);

        SalesRevenueReport RevenueReport =
                RevenueController.generateReport(
                        Today,
                        Today);

        check("Both reports have equal order counts",
                DailyReport.getTotalOrders()
                        == RevenueReport.getTotalOrders());

        checkAmount("Both reports have equal order values",
                DailyReport.getTotalOrderValue(),
                RevenueReport.getTotalSales());

        checkAmount("Both reports have equal collections",
                DailyReport.getTotalCollected(),
                RevenueReport.getActualRevenue());

        checkAmount("Both reports have equal balances",
                DailyReport.getTotalOutstanding(),
                RevenueReport.getOutstandingBalance());

        check("Both reports have equal paid counts",
                DailyReport.getPaidOrders()
                        == RevenueReport.getPaidOrders());

        check("Both reports have equal partial payment counts",
                DailyReport.getPartiallyPaidOrders()
                        == RevenueReport.getPartiallyPaidOrders());

        check("Both reports have equal unpaid counts",
                DailyReport.getUnpaidOrders()
                        == RevenueReport.getUnpaidOrders());

        check("Both reports have equal payment counts",
                DailyReport.getTotalPaymentTransactions()
                        == RevenueReport.getPaymentTransactions());
    }

    // TEST LIVE TRANSACTION UPDATES
    private static void testLiveUpdates(
            OrderManager OrderController,
            SalesRevenueManager RevenueController) {

        printSection("LIVE TRANSACTION UPDATES");

        SalesRevenueReport OriginalReport =
                RevenueController.generateReport(
                        PreviousDay,
                        Today);

        // COMPLETE REMAINING PAYMENT FOR ORDER TWO
        Payment AdditionalPayment =
                new DatedPayment(
                        4,
                        2,
                        450.00,
                        "GCash",
                        Today.atTime(13, 0));

        OrderController.addPayment(AdditionalPayment);

        SalesRevenueReport UpdatedReport =
                RevenueController.generateReport(
                        PreviousDay,
                        Today);

        checkAmount("Revenue increases after new payment",
                1850.00,
                UpdatedReport.getActualRevenue());

        checkAmount("Order sales remain unchanged",
                1650.00,
                UpdatedReport.getTotalSales());

        checkAmount("Outstanding balance decreases",
                400.00,
                UpdatedReport.getOutstandingBalance());

        check("Paid order count increases",
                UpdatedReport.getPaidOrders() == 2);

        check("Partially paid order count decreases",
                UpdatedReport.getPartiallyPaidOrders() == 0);

        check("Payment transaction count increases",
                UpdatedReport.getPaymentTransactions() == 4);

        check("Revenue may exceed total sales",
                UpdatedReport.getActualRevenue()
                        > UpdatedReport.getTotalSales());

        checkAmount("Original report total remains unchanged",
                1400.00,
                OriginalReport.getActualRevenue());

        // SIMULATE AN INCOMPLETE PAYMENT
        AdditionalPayment.setPaymentStatus("Pending");

        SalesRevenueReport PendingReport =
                RevenueController.generateReport(
                        PreviousDay,
                        Today);

        checkAmount("Pending payment excluded from revenue",
                1400.00,
                PendingReport.getActualRevenue());

        check("Pending payment excluded from transaction count",
                PendingReport.getPaymentTransactions() == 3);

        checkAmount("Pending payment excluded from paid balance",
                850.00,
                PendingReport.getOutstandingBalance());

        // RESTORE COMPLETED PAYMENT STATUS
        AdditionalPayment.setPaymentStatus("Completed");

        // CREATE PAYMENT ON A DATE WITHOUT NEW ORDERS
        OrderController.addPayment(
                new DatedPayment(
                        5,
                        3,
                        100.00,
                        "Cash",
                        Tomorrow.atTime(9, 0)));

        SalesRevenueReport PaymentOnlyReport =
                RevenueController.generateReport(
                        Tomorrow,
                        Tomorrow);

        check("Payment-only report has zero orders",
                PaymentOnlyReport.getTotalOrders() == 0);

        checkAmount("Payment-only report has zero sales",
                0.00,
                PaymentOnlyReport.getTotalSales());

        checkAmount("Payment-only report has actual revenue",
                100.00,
                PaymentOnlyReport.getActualRevenue());

        check("Payment-only report contains one payment",
                PaymentOnlyReport.getPaymentTransactions() == 1);

        check("Payment-only report is not empty",
                !PaymentOnlyReport.isEmpty());

        check("Payment-only summary row is not empty",
                !PaymentOnlyReport.getSummaryRows()
                        .get(0).isEmpty());

        SalesRevenueReport FinalReport =
                RevenueController.generateReport(
                        PreviousDay,
                        Today);

        checkAmount("Future payment excluded from current revenue",
                1850.00,
                FinalReport.getActualRevenue());

        checkAmount("Current balance reflects later payment",
                300.00,
                FinalReport.getOutstandingBalance());
    }

    // DISPLAY TEST SECTION
    private static void printSection(String Title) {

        System.out.println();
        System.out.println("--- " + Title + " ---");
    }

    // VERIFY TEST CONDITION
    private static void check(
            String TestName,
            boolean Condition) {

        if (Condition) {

            PassedTests++;

            System.out.println(
                    "[PASS] " + TestName);

        } else {

            FailedTests++;

            System.out.println(
                    "[FAIL] " + TestName);
        }
    }

    // VERIFY FINANCIAL AMOUNT
    private static void checkAmount(
            String TestName,
            double ExpectedAmount,
            double ActualAmount) {

        boolean IsCorrect =
                Math.abs(
                        ExpectedAmount - ActualAmount)
                        < 0.001;

        check(
                TestName
                        + " | Expected: "
                        + ExpectedAmount
                        + " | Actual: "
                        + ActualAmount,
                IsCorrect);
    }

    // VERIFY EXPECTED EXCEPTION
    private static void expectIllegalArgument(
            String TestName,
            Runnable TestAction) {

        try {

            TestAction.run();

            check(TestName, false);

        } catch (IllegalArgumentException Exception) {

            check(TestName, true);
        }
    }

    // LAUNCH SEPARATE GUI TEST
    private static void launchGUITest(
            OrderManager OrderController) {

        SwingUtilities.invokeLater(() -> {

            JFrame TestFrame = new JFrame(
                    "Laundry Care - Reports GUI Test");

            TestFrame.setSize(1100, 800);

            TestFrame.setMinimumSize(
                    new Dimension(850, 600));

            TestFrame.setDefaultCloseOperation(
                    JFrame.EXIT_ON_CLOSE);

            TestFrame.setLocationRelativeTo(null);

            // INITIALIZE COMBINED REPORTING INTERFACE
            ReportsPanel ReportsScreen =
                    new ReportsPanel(OrderController);

            // DISPLAY SALES AND REVENUE TAB
            ReportsScreen.showSalesRevenue();

            // SET CONTROLLED TEST DATE RANGE
            ReportsScreen.getSalesRevenuePanel()
                    .setDateRange(
                            PreviousDay,
                            Today);

            ReportsScreen.getSalesRevenuePanel()
                    .refreshReport();

            TestFrame.add(ReportsScreen);

            TestFrame.setVisible(true);
        });
    }

    // TEST-SPECIFIC ORDER WITH CONTROLLED DATE
    private static class DatedOrder extends LaundryOrder {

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
                    Weight);

            this.TestDate = TestDate;
        }

        @Override
        public LocalDate getOrderDate() {

            return this.TestDate;
        }
    }

    // TEST-SPECIFIC PAYMENT WITH CONTROLLED DATE
    private static class DatedPayment extends Payment {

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
                    PaymentMethod);

            this.TestDate = TestDate;
        }

        @Override
        public LocalDateTime getPaymentDate() {

            return this.TestDate;
        }
    }
}