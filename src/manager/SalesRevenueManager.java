package manager;

import model.LaundryOrder;
import model.Payment;
import model.RevenueSummaryRow;
import model.SalesRevenueReport;

import java.math.BigDecimal;
import java.math.RoundingMode;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SalesRevenueManager {

    // ATTRIBUTES
    private final OrderManager OrderController;

    // CONSTRUCTOR
    public SalesRevenueManager(OrderManager OrderController) {

        if (OrderController == null) {
            throw new IllegalArgumentException(
                    "Order manager cannot be null.");
        }

        this.OrderController = OrderController;
    }

    // GENERATE SALES AND REVENUE REPORT
    public SalesRevenueReport generateReport(
            LocalDate StartDate,
            LocalDate EndDate) {

        validateDateRange(StartDate, EndDate);

        // RETRIEVE TRANSACTION RECORDS
        List<LaundryOrder> ReportOrders =
                getOrdersByDateRange(StartDate, EndDate);

        List<Payment> ReportPayments =
                getPaymentsByDateRange(StartDate, EndDate);

        List<RevenueSummaryRow> SummaryRows =
                generateSummaryRows(
                        StartDate,
                        EndDate,
                        ReportOrders,
                        ReportPayments);

        // INITIALIZE REPORT TOTALS
        int TotalOrders = 0;
        int PaidOrders = 0;
        int PartiallyPaidOrders = 0;
        int UnpaidOrders = 0;
        int PaymentTransactions = 0;

        BigDecimal TotalSales = BigDecimal.ZERO;
        BigDecimal ActualRevenue = BigDecimal.ZERO;
        BigDecimal OutstandingBalance = BigDecimal.ZERO;

        // CALCULATE OVERALL REPORT TOTALS
        for (RevenueSummaryRow Row : SummaryRows) {

            TotalOrders += Row.getTotalOrders();

            TotalSales = TotalSales.add(BigDecimal.valueOf(
                Row.getTotalSales()));
            ActualRevenue = ActualRevenue.add(BigDecimal.valueOf(
                Row.getActualRevenue()));
            OutstandingBalance = OutstandingBalance.add(BigDecimal.valueOf(
                Row.getOutstandingBalance()));

            PaidOrders += Row.getPaidOrders();
            PartiallyPaidOrders += Row.getPartiallyPaidOrders();
            UnpaidOrders += Row.getUnpaidOrders();

            PaymentTransactions += Row.getPaymentTransactions();
        }

        // CREATE SALES AND REVENUE REPORT
        return new SalesRevenueReport(
                StartDate,
                EndDate,
                TotalOrders,
                roundMoney(TotalSales),
                roundMoney(ActualRevenue),
                roundMoney(OutstandingBalance),
                PaidOrders,
                PartiallyPaidOrders,
                UnpaidOrders,
                PaymentTransactions,
                SummaryRows,
                ReportOrders,
                ReportPayments);
    }

    // GENERATE DAILY FINANCIAL BREAKDOWN
    private List<RevenueSummaryRow> generateSummaryRows(
            LocalDate StartDate,
            LocalDate EndDate,
            List<LaundryOrder> ReportOrders,
            List<Payment> ReportPayments) {

        List<RevenueSummaryRow> SummaryRows = new ArrayList<>();

        LocalDate CurrentDate = StartDate;

        // PROCESS EACH DATE WITHIN THE REPORTING PERIOD
        while (!CurrentDate.isAfter(EndDate)) {

            int TotalOrders = 0;
            int PaidOrders = 0;
            int PartiallyPaidOrders = 0;
            int UnpaidOrders = 0;
            int PaymentTransactions = 0;

            BigDecimal TotalSales = BigDecimal.ZERO;
            BigDecimal ActualRevenue = BigDecimal.ZERO;
            BigDecimal OutstandingBalance = BigDecimal.ZERO;

            // PROCESS ORDERS CREATED ON THE CURRENT DATE
            for (LaundryOrder Order : ReportOrders) {

                if (!CurrentDate.equals(Order.getOrderDate())) {
                    continue;
                }

                int OrderId = Order.getOrderId();

                TotalOrders++;

                TotalSales = TotalSales.add(BigDecimal.valueOf(
                Order.getTotalAmount()));

                OutstandingBalance = OutstandingBalance.add(BigDecimal.valueOf(
                OrderController.getOutstandingBalance(OrderId)));

                String PaymentStatus =
                        OrderController.getPaymentStatus(OrderId);

                // CATEGORIZE PAYMENT STATUS
                if ("Paid".equalsIgnoreCase(PaymentStatus)) {

                    PaidOrders++;

                } else if ("Partially Paid".equalsIgnoreCase(
                        PaymentStatus)) {

                    PartiallyPaidOrders++;

                } else if ("Unpaid".equalsIgnoreCase(PaymentStatus)) {

                    UnpaidOrders++;

                } else {

                    throw new IllegalStateException(
                            "Invalid payment status for Order "
                                    + OrderId + ".");
                }
            }

            // PROCESS COMPLETED PAYMENTS ON THE CURRENT DATE
            for (Payment PaymentRecord : ReportPayments) {

                LocalDate PaymentDate =
                        PaymentRecord.getPaymentDate().toLocalDate();

                if (!CurrentDate.equals(PaymentDate)) {
                    continue;
                }

                ActualRevenue = ActualRevenue.add(BigDecimal.valueOf(
                PaymentRecord.getAmount()));

                PaymentTransactions++;
            }

            // CREATE DAILY SUMMARY ROW
            RevenueSummaryRow SummaryRow =
                    new RevenueSummaryRow(
                            CurrentDate,
                            TotalOrders,
                            roundMoney(TotalSales),
                            roundMoney(ActualRevenue),
                            roundMoney(OutstandingBalance),
                            PaidOrders,
                            PartiallyPaidOrders,
                            UnpaidOrders,
                            PaymentTransactions);

            SummaryRows.add(SummaryRow);

            // PREVENT DATE OVERFLOW AT THE END OF THE RANGE
            if (CurrentDate.equals(EndDate)) {
                break;
            }

            CurrentDate = CurrentDate.plusDays(1);
        }

        return SummaryRows;
    }

    // RETRIEVE ORDERS WITHIN THE SELECTED DATE RANGE
    public List<LaundryOrder> getOrdersByDateRange(
            LocalDate StartDate,
            LocalDate EndDate) {

        validateDateRange(StartDate, EndDate);

        List<LaundryOrder> FilteredOrders = new ArrayList<>();

        for (LaundryOrder Order : OrderController.getAllOrders()) {

            LocalDate OrderDate = Order.getOrderDate();

            if (isWithinDateRange(
                    OrderDate,
                    StartDate,
                    EndDate)) {

                FilteredOrders.add(Order);
            }
        }

        // SORT ORDERS BY DATE AND ORDER ID
        FilteredOrders.sort(
                Comparator.comparing(LaundryOrder::getOrderDate)
                        .thenComparingInt(LaundryOrder::getOrderId)
                        .reversed());

        return FilteredOrders;
    }

    // RETRIEVE COMPLETED PAYMENTS WITHIN THE DATE RANGE
    public List<Payment> getPaymentsByDateRange(
            LocalDate StartDate,
            LocalDate EndDate) {

        validateDateRange(StartDate, EndDate);

        List<Payment> FilteredPayments = new ArrayList<>();

        for (Payment PaymentRecord :
                OrderController.getAllPayments()) {

            // EXCLUDE INCOMPLETE PAYMENTS
            if (!"Completed".equalsIgnoreCase(
                    PaymentRecord.getPaymentStatus())) {

                continue;
            }

            // EXCLUDE INVALID PAYMENT DATES
            if (PaymentRecord.getPaymentDate() == null) {
                continue;
            }

            LocalDate PaymentDate =
                    PaymentRecord.getPaymentDate().toLocalDate();

            if (isWithinDateRange(
                    PaymentDate,
                    StartDate,
                    EndDate)) {

                FilteredPayments.add(PaymentRecord);
            }
        }

        // SORT PAYMENTS BY DATE AND PAYMENT ID
        FilteredPayments.sort(
                Comparator.comparing(Payment::getPaymentDate)
                        .thenComparingInt(Payment::getPaymentId)
                        .reversed());

        return FilteredPayments;
    }

    // GENERATE TODAY'S REPORT
    public SalesRevenueReport generateTodayReport() {

        LocalDate Today = LocalDate.now();

        return generateReport(Today, Today);
    }

    // GENERATE CURRENT WEEK REPORT
    public SalesRevenueReport generateWeeklyReport() {

        LocalDate Today = LocalDate.now();

        LocalDate StartDate = Today.with(
                TemporalAdjusters.previousOrSame(
                        DayOfWeek.MONDAY));

        return generateReport(StartDate, Today);
    }

    // GENERATE CURRENT MONTH REPORT
    public SalesRevenueReport generateMonthlyReport() {

        LocalDate Today = LocalDate.now();

        LocalDate StartDate = Today.withDayOfMonth(1);

        return generateReport(StartDate, Today);
    }

    // GENERATE CURRENT YEAR REPORT
    public SalesRevenueReport generateYearlyReport() {

        LocalDate Today = LocalDate.now();

        LocalDate StartDate = Today.withDayOfYear(1);

        return generateReport(StartDate, Today);
    }

    // GET TOTAL ORDERS WITHIN THE SELECTED PERIOD
    public int getTotalOrders(
            LocalDate StartDate,
            LocalDate EndDate) {

        return getOrdersByDateRange(
                StartDate,
                EndDate).size();
    }

    // GET TOTAL SALES WITHIN THE SELECTED PERIOD
    public double getTotalSales(
            LocalDate StartDate,
            LocalDate EndDate) {

        BigDecimal TotalSales = BigDecimal.ZERO;

        for (LaundryOrder Order :
                getOrdersByDateRange(StartDate, EndDate)) {

            TotalSales = TotalSales.add(BigDecimal.valueOf(
                Order.getTotalAmount()));
        }

        return roundMoney(TotalSales);
    }

    // GET ACTUAL REVENUE WITHIN THE SELECTED PERIOD
    public double getActualRevenue(
            LocalDate StartDate,
            LocalDate EndDate) {

        BigDecimal ActualRevenue = BigDecimal.ZERO;

        for (Payment PaymentRecord :
                getPaymentsByDateRange(StartDate, EndDate)) {

            ActualRevenue = ActualRevenue.add(BigDecimal.valueOf(
                PaymentRecord.getAmount()));
        }

        return roundMoney(ActualRevenue);
    }

    // GET OUTSTANDING BALANCE WITHIN THE SELECTED PERIOD
    public double getOutstandingBalance(
            LocalDate StartDate,
            LocalDate EndDate) {

        BigDecimal OutstandingBalance = BigDecimal.ZERO;

        for (LaundryOrder Order :
                getOrdersByDateRange(StartDate, EndDate)) {

            OutstandingBalance = OutstandingBalance.add(BigDecimal.valueOf(
                OrderController.getOutstandingBalance(
                            Order.getOrderId())));
        }

        return roundMoney(OutstandingBalance);
    }

    // GET COMPLETED PAYMENT TRANSACTION COUNT
    public int getPaymentTransactions(
            LocalDate StartDate,
            LocalDate EndDate) {

        return getPaymentsByDateRange(
                StartDate,
                EndDate).size();
    }

    // FIND ASSOCIATED LAUNDRY ORDER
    public LaundryOrder findOrderById(int OrderId) {

        return OrderController.findOrderById(OrderId);
    }

    // GET TOTAL PAID FOR AN ORDER
    public double getTotalPaid(int OrderId) {

        return OrderController.getTotalPaid(OrderId);
    }

    // GET OUTSTANDING BALANCE FOR AN ORDER
    public double getOutstandingBalance(int OrderId) {

        return OrderController.getOutstandingBalance(OrderId);
    }

    // GET PAYMENT STATUS FOR AN ORDER
    public String getPaymentStatus(int OrderId) {

        return OrderController.getPaymentStatus(OrderId);
    }

    // VALIDATE SELECTED DATE RANGE
    private void validateDateRange(
            LocalDate StartDate,
            LocalDate EndDate) {

        if (StartDate == null || EndDate == null) {

            throw new IllegalArgumentException(
                    "Please select a valid start date and end date.");
        }

        if (StartDate.isAfter(EndDate)) {

            throw new IllegalArgumentException(
                    "Start date cannot be after end date.");
        }
    }

    // CHECK IF DATE BELONGS TO THE SELECTED PERIOD
    private boolean isWithinDateRange(
            LocalDate Date,
            LocalDate StartDate,
            LocalDate EndDate) {

        return Date != null
                && !Date.isBefore(StartDate)
                && !Date.isAfter(EndDate);
    }

    // ROUND FINANCIAL AMOUNT
    private double roundMoney(BigDecimal Amount) {

        return Amount.setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}