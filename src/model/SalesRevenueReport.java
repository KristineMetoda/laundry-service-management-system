package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SalesRevenueReport {

    // ATTRIBUTES
    private final LocalDate StartDate;
    private final LocalDate EndDate;

    private final int TotalOrders;
    private final double TotalSales;
    private final double ActualRevenue;
    private final double OutstandingBalance;

    private final int PaidOrders;
    private final int PartiallyPaidOrders;
    private final int UnpaidOrders;
    private final int PaymentTransactions;

    private final List<RevenueSummaryRow> SummaryRows;
    private final List<LaundryOrder> ReportOrders;
    private final List<Payment> ReportPayments;

    // CONSTRUCTOR
    public SalesRevenueReport(
            LocalDate StartDate,
            LocalDate EndDate,
            int TotalOrders,
            double TotalSales,
            double ActualRevenue,
            double OutstandingBalance,
            int PaidOrders,
            int PartiallyPaidOrders,
            int UnpaidOrders,
            int PaymentTransactions,
            List<RevenueSummaryRow> SummaryRows,
            List<LaundryOrder> ReportOrders,
            List<Payment> ReportPayments) {

        // VALIDATE DATE RANGE
        if (StartDate == null || EndDate == null) {
            throw new IllegalArgumentException(
                    "Start date and end date are required.");
        }

        if (StartDate.isAfter(EndDate)) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date.");
        }

        // VALIDATE TRANSACTION COUNTS
        validateCount(TotalOrders, "Total orders");
        validateCount(PaidOrders, "Paid orders");
        validateCount(PartiallyPaidOrders, "Partially paid orders");
        validateCount(UnpaidOrders, "Unpaid orders");
        validateCount(PaymentTransactions, "Payment transactions");

        // VALIDATE FINANCIAL AMOUNTS
        validateAmount(TotalSales, "Total sales");
        validateAmount(ActualRevenue, "Actual revenue");
        validateAmount(OutstandingBalance, "Outstanding balance");

        // VALIDATE PAYMENT STATUS COUNTS
        if (PaidOrders + PartiallyPaidOrders + UnpaidOrders
                != TotalOrders) {

            throw new IllegalArgumentException(
                    "Payment status counts must equal total orders.");
        }

        // VALIDATE COLLECTIONS
        if (SummaryRows == null
                || ReportOrders == null
                || ReportPayments == null) {

            throw new IllegalArgumentException(
                    "Report collections cannot be null.");
        }

        if (ReportOrders.size() != TotalOrders) {
            throw new IllegalArgumentException(
                    "Order records must match the total order count.");
        }

        if (ReportPayments.size() != PaymentTransactions) {
            throw new IllegalArgumentException(
                    "Payment records must match the payment count.");
        }

        // VALIDATE REPORT ORDERS
        Set<Integer> OrderIds = new HashSet<>();

        for (LaundryOrder Order : ReportOrders) {

            if (Order == null
                    || !isWithinDateRange(
                            Order.getOrderDate(),
                            StartDate,
                            EndDate)) {

                throw new IllegalArgumentException(
                        "Order record is outside the reporting period.");
            }

            if (!OrderIds.add(Order.getOrderId())) {
                throw new IllegalArgumentException(
                        "Duplicate order record detected.");
            }
        }

        // VALIDATE REPORT PAYMENTS
        Set<Integer> PaymentIds = new HashSet<>();

        for (Payment PaymentRecord : ReportPayments) {

            if (PaymentRecord == null
                    || PaymentRecord.getPaymentDate() == null) {

                throw new IllegalArgumentException(
                        "Invalid payment record.");
            }

            if (!isWithinDateRange(
                    PaymentRecord.getPaymentDate().toLocalDate(),
                    StartDate,
                    EndDate)) {

                throw new IllegalArgumentException(
                        "Payment record is outside the reporting period.");
            }

            if (!"Completed".equalsIgnoreCase(
                    PaymentRecord.getPaymentStatus())) {

                throw new IllegalArgumentException(
                        "Only completed payments can be included.");
            }

            if (!PaymentIds.add(PaymentRecord.getPaymentId())) {
                throw new IllegalArgumentException(
                        "Duplicate payment record detected.");
            }
        }

        // VALIDATE SUMMARY ROWS
        Set<LocalDate> SummaryDates = new HashSet<>();

        int RowTotalOrders = 0;
        int RowPaidOrders = 0;
        int RowPartiallyPaidOrders = 0;
        int RowUnpaidOrders = 0;
        int RowPaymentTransactions = 0;

        double RowTotalSales = 0.00;
        double RowActualRevenue = 0.00;
        double RowOutstandingBalance = 0.00;

        for (RevenueSummaryRow Row : SummaryRows) {

            if (Row == null
                    || !isWithinDateRange(
                            Row.getReportDate(),
                            StartDate,
                            EndDate)) {

                throw new IllegalArgumentException(
                        "Summary row is outside the reporting period.");
            }

            if (!SummaryDates.add(Row.getReportDate())) {
                throw new IllegalArgumentException(
                        "Duplicate summary date detected.");
            }

            RowTotalOrders += Row.getTotalOrders();
            RowPaidOrders += Row.getPaidOrders();
            RowPartiallyPaidOrders += Row.getPartiallyPaidOrders();
            RowUnpaidOrders += Row.getUnpaidOrders();

            RowPaymentTransactions += Row.getPaymentTransactions();

            RowTotalSales += Row.getTotalSales();
            RowActualRevenue += Row.getActualRevenue();
            RowOutstandingBalance += Row.getOutstandingBalance();
        }

        // VALIDATE SUMMARY TOTALS
        if (RowTotalOrders != TotalOrders
                || RowPaidOrders != PaidOrders
                || RowPartiallyPaidOrders != PartiallyPaidOrders
                || RowUnpaidOrders != UnpaidOrders
                || RowPaymentTransactions != PaymentTransactions) {

            throw new IllegalArgumentException(
                    "Summary row counts must match report totals.");
        }

        if (!amountsMatch(RowTotalSales, TotalSales)
                || !amountsMatch(RowActualRevenue, ActualRevenue)
                || !amountsMatch(
                        RowOutstandingBalance,
                        OutstandingBalance)) {

            throw new IllegalArgumentException(
                    "Summary financial amounts must match report totals.");
        }

        // VALIDATE TRANSACTION AMOUNTS
        double RecordedSales = 0.00;
        double RecordedRevenue = 0.00;

        for (LaundryOrder Order : ReportOrders) {
            RecordedSales += Order.getTotalAmount();
        }

        for (Payment PaymentRecord : ReportPayments) {
            RecordedRevenue += PaymentRecord.getAmount();
        }

        if (!amountsMatch(RecordedSales, TotalSales)
                || !amountsMatch(RecordedRevenue, ActualRevenue)) {

            throw new IllegalArgumentException(
                    "Transaction amounts must match report totals.");
        }

        // INITIALIZE ATTRIBUTES
        this.StartDate = StartDate;
        this.EndDate = EndDate;

        this.TotalOrders = TotalOrders;
        this.TotalSales = roundMoney(TotalSales);
        this.ActualRevenue = roundMoney(ActualRevenue);
        this.OutstandingBalance = roundMoney(OutstandingBalance);

        this.PaidOrders = PaidOrders;
        this.PartiallyPaidOrders = PartiallyPaidOrders;
        this.UnpaidOrders = UnpaidOrders;
        this.PaymentTransactions = PaymentTransactions;

        // CREATE DEFENSIVE COLLECTION COPIES
        this.SummaryRows = new ArrayList<>(SummaryRows);
        this.ReportOrders = new ArrayList<>(ReportOrders);
        this.ReportPayments = new ArrayList<>(ReportPayments);
    }

    // GET START DATE
    public LocalDate getStartDate() {
        return this.StartDate;
    }

    // GET END DATE
    public LocalDate getEndDate() {
        return this.EndDate;
    }

    // GET TOTAL ORDERS
    public int getTotalOrders() {
        return this.TotalOrders;
    }

    // GET TOTAL SALES
    public double getTotalSales() {
        return this.TotalSales;
    }

    // GET ACTUAL REVENUE
    public double getActualRevenue() {
        return this.ActualRevenue;
    }

    // GET OUTSTANDING BALANCE
    public double getOutstandingBalance() {
        return this.OutstandingBalance;
    }

    // GET PAID ORDERS
    public int getPaidOrders() {
        return this.PaidOrders;
    }

    // GET PARTIALLY PAID ORDERS
    public int getPartiallyPaidOrders() {
        return this.PartiallyPaidOrders;
    }

    // GET UNPAID ORDERS
    public int getUnpaidOrders() {
        return this.UnpaidOrders;
    }

    // GET PAYMENT TRANSACTIONS
    public int getPaymentTransactions() {
        return this.PaymentTransactions;
    }

    // GET SUMMARY ROWS
    public List<RevenueSummaryRow> getSummaryRows() {
        return new ArrayList<>(this.SummaryRows);
    }

    // GET REPORT ORDERS
    public List<LaundryOrder> getReportOrders() {
        return new ArrayList<>(this.ReportOrders);
    }

    // GET REPORT PAYMENTS
    public List<Payment> getReportPayments() {
        return new ArrayList<>(this.ReportPayments);
    }

    // GET AVERAGE ORDER VALUE
    public double getAverageOrderValue() {

        if (this.TotalOrders == 0) {
            return 0.00;
        }

        return roundMoney(this.TotalSales / this.TotalOrders);
    }

    // GET AVERAGE PAYMENT AMOUNT
    public double getAveragePaymentAmount() {

        if (this.PaymentTransactions == 0) {
            return 0.00;
        }

        return roundMoney(
                this.ActualRevenue / this.PaymentTransactions);
    }

    // CHECK IF REPORT CONTAINS ORDERS
    public boolean hasOrders() {
        return this.TotalOrders > 0;
    }

    // CHECK IF REPORT CONTAINS PAYMENTS
    public boolean hasPayments() {
        return this.PaymentTransactions > 0;
    }

    // CHECK IF REPORT HAS NO TRANSACTION ACTIVITY
    public boolean isEmpty() {
        return !hasOrders() && !hasPayments();
    }

    // VALIDATE DATE RANGE
    private boolean isWithinDateRange(
            LocalDate Date,
            LocalDate StartDate,
            LocalDate EndDate) {

        return Date != null
                && !Date.isBefore(StartDate)
                && !Date.isAfter(EndDate);
    }

    // VALIDATE TRANSACTION COUNT
    private void validateCount(int Count, String FieldName) {

        if (Count < 0) {
            throw new IllegalArgumentException(
                    FieldName + " cannot be negative.");
        }
    }

    // VALIDATE FINANCIAL AMOUNT
    private void validateAmount(double Amount, String FieldName) {

        if (!Double.isFinite(Amount) || Amount < 0) {
            throw new IllegalArgumentException(
                    FieldName + " must be a valid non-negative amount.");
        }
    }

    // COMPARE FINANCIAL AMOUNTS
    private boolean amountsMatch(
            double FirstAmount,
            double SecondAmount) {

        return Math.abs(
                roundMoney(FirstAmount)
                - roundMoney(SecondAmount)) < 0.001;
    }

    // ROUND FINANCIAL AMOUNT
    private double roundMoney(double Amount) {
        return Math.round(Amount * 100.00) / 100.00;
    }
}