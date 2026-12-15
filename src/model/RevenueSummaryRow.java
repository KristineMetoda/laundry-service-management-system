package model;

import java.time.LocalDate;

public class RevenueSummaryRow {

    // ATTRIBUTES
    private final LocalDate ReportDate;
    private final int TotalOrders;
    private final double TotalSales;
    private final double ActualRevenue;
    private final double OutstandingBalance;
    private final int PaidOrders;
    private final int PartiallyPaidOrders;
    private final int UnpaidOrders;
    private final int PaymentTransactions;

    // CONSTRUCTOR
    public RevenueSummaryRow(
            LocalDate ReportDate,
            int TotalOrders,
            double TotalSales,
            double ActualRevenue,
            double OutstandingBalance,
            int PaidOrders,
            int PartiallyPaidOrders,
            int UnpaidOrders,
            int PaymentTransactions) {

        // VALIDATE REPORT DATE
        if (ReportDate == null) {
            throw new IllegalArgumentException(
                    "Report date cannot be null.");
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

        // INITIALIZE ATTRIBUTES
        this.ReportDate = ReportDate;
        this.TotalOrders = TotalOrders;
        this.TotalSales = roundMoney(TotalSales);
        this.ActualRevenue = roundMoney(ActualRevenue);
        this.OutstandingBalance = roundMoney(OutstandingBalance);
        this.PaidOrders = PaidOrders;
        this.PartiallyPaidOrders = PartiallyPaidOrders;
        this.UnpaidOrders = UnpaidOrders;
        this.PaymentTransactions = PaymentTransactions;
    }

    // GET REPORT DATE
    public LocalDate getReportDate() {
        return this.ReportDate;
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

    // CHECK IF DATE CONTAINS ORDERS
    public boolean hasOrders() {
        return this.TotalOrders > 0;
    }

    // CHECK IF DATE CONTAINS COMPLETED PAYMENTS
    public boolean hasPayments() {
        return this.PaymentTransactions > 0;
    }

    // CHECK IF DATE HAS NO TRANSACTION ACTIVITY
    public boolean isEmpty() {
        return !hasOrders() && !hasPayments();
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

    // ROUND FINANCIAL AMOUNT
    private double roundMoney(double Amount) {
        return Math.round(Amount * 100.00) / 100.00;
    }
}