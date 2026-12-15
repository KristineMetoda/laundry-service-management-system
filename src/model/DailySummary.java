package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DailySummary {

    // SUMMARY INFORMATION
    private final LocalDate SummaryDate;

    // TRANSACTION TOTALS
    private final int TotalOrders;
    private final double TotalOrderValue;
    private final double TotalCollected;
    private final double TotalOutstanding;

    // ORDER STATUS COUNTS
    private final int ReceivedOrders;
    private final int WashingOrders;
    private final int ReadyForPickupOrders;
    private final int ReleasedOrders;
    private final int OtherOrders;

    // PAYMENT STATUS COUNTS
    private final int PaidOrders;
    private final int PartiallyPaidOrders;
    private final int UnpaidOrders;

    // PAYMENT TRANSACTION COUNT
    private final int TotalPaymentTransactions;

    // DAILY TRANSACTION RECORDS
    private final List<LaundryOrder> DailyOrders;
    private final List<Payment> DailyPayments;

    // CONSTRUCTOR
    public DailySummary(
            LocalDate SummaryDate,
            int TotalOrders,
            double TotalOrderValue,
            double TotalCollected,
            double TotalOutstanding,
            int ReceivedOrders,
            int WashingOrders,
            int ReadyForPickupOrders,
            int ReleasedOrders,
            int OtherOrders,
            int PaidOrders,
            int PartiallyPaidOrders,
            int UnpaidOrders,
            int TotalPaymentTransactions,
            List<LaundryOrder> DailyOrders,
            List<Payment> DailyPayments) {

        // VALIDATE SUMMARY DATE
        if (SummaryDate == null) {

            throw new IllegalArgumentException(
                "Summary date cannot be empty."
            );
        }

        // VALIDATE TRANSACTION COUNTS
        validateCount(TotalOrders, "Total orders");

        validateCount(
            TotalPaymentTransactions,
            "Total payment transactions"
        );

        // VALIDATE FINANCIAL TOTALS
        validateAmount(
            TotalOrderValue,
            "Total order value"
        );

        validateAmount(
            TotalCollected,
            "Total collected payments"
        );

        validateAmount(
            TotalOutstanding,
            "Total outstanding balance"
        );

        // VALIDATE ORDER STATUS COUNTS
        validateCount(
            ReceivedOrders,
            "Received orders"
        );

        validateCount(
            WashingOrders,
            "Washing orders"
        );

        validateCount(
            ReadyForPickupOrders,
            "Ready for pickup orders"
        );

        validateCount(
            ReleasedOrders,
            "Released orders"
        );

        validateCount(
            OtherOrders,
            "Other orders"
        );

        // VALIDATE PAYMENT STATUS COUNTS
        validateCount(
            PaidOrders,
            "Paid orders"
        );

        validateCount(
            PartiallyPaidOrders,
            "Partially paid orders"
        );

        validateCount(
            UnpaidOrders,
            "Unpaid orders"
        );

        // VALIDATE ORDER STATUS CONSISTENCY
        int TotalOrderStatuses =
            ReceivedOrders
            + WashingOrders
            + ReadyForPickupOrders
            + ReleasedOrders
            + OtherOrders;

        if (TotalOrderStatuses != TotalOrders) {

            throw new IllegalArgumentException(
                "Order status counts must match total orders."
            );
        }

        // VALIDATE PAYMENT STATUS CONSISTENCY
        int TotalPaymentStatuses =
            PaidOrders
            + PartiallyPaidOrders
            + UnpaidOrders;

        if (TotalPaymentStatuses != TotalOrders) {

            throw new IllegalArgumentException(
                "Payment status counts must match total orders."
            );
        }

        // VALIDATE TRANSACTION COLLECTIONS
        if (DailyOrders == null ||
            DailyPayments == null) {

            throw new IllegalArgumentException(
                "Transaction collections cannot be null."
            );
        }

        if (DailyOrders.size() != TotalOrders) {

            throw new IllegalArgumentException(
                "Daily order records must match total orders."
            );
        }

        if (DailyPayments.size() !=
                TotalPaymentTransactions) {

            throw new IllegalArgumentException(
                "Daily payment records must match "
                + "total payment transactions."
            );
        }

        // VALIDATE DAILY ORDER RECORDS
        for (LaundryOrder OrderRecord : DailyOrders) {

            if (OrderRecord == null) {

                throw new IllegalArgumentException(
                    "Daily order records cannot contain null."
                );
            }

            if (!SummaryDate.equals(
                    OrderRecord.getOrderDate())) {

                throw new IllegalArgumentException(
                    "Order date must match the summary date."
                );
            }
        }

        // VALIDATE DAILY PAYMENT RECORDS
        for (Payment PaymentRecord : DailyPayments) {

            if (PaymentRecord == null) {

                throw new IllegalArgumentException(
                    "Daily payment records cannot contain null."
                );
            }

            if (PaymentRecord.getPaymentDate() == null ||
                !SummaryDate.equals(
                    PaymentRecord.getPaymentDate()
                        .toLocalDate())) {

                throw new IllegalArgumentException(
                    "Payment date must match the summary date."
                );
            }

            if (!"Completed".equalsIgnoreCase(
                    PaymentRecord.getPaymentStatus())) {

                throw new IllegalArgumentException(
                    "Daily collections must contain "
                    + "completed payments only."
                );
            }
        }

        // INITIALIZE SUMMARY INFORMATION
        this.SummaryDate = SummaryDate;

        // INITIALIZE TRANSACTION TOTALS
        this.TotalOrders = TotalOrders;
        this.TotalOrderValue = TotalOrderValue;
        this.TotalCollected = TotalCollected;
        this.TotalOutstanding = TotalOutstanding;

        // INITIALIZE ORDER STATUS COUNTS
        this.ReceivedOrders = ReceivedOrders;
        this.WashingOrders = WashingOrders;

        this.ReadyForPickupOrders =
            ReadyForPickupOrders;

        this.ReleasedOrders = ReleasedOrders;
        this.OtherOrders = OtherOrders;

        // INITIALIZE PAYMENT STATUS COUNTS
        this.PaidOrders = PaidOrders;
        this.PartiallyPaidOrders = PartiallyPaidOrders;
        this.UnpaidOrders = UnpaidOrders;

        // INITIALIZE PAYMENT TRANSACTION COUNT
        this.TotalPaymentTransactions =
            TotalPaymentTransactions;

        // CREATE DEFENSIVE COLLECTION COPIES
        this.DailyOrders =
            new ArrayList<>(DailyOrders);

        this.DailyPayments =
            new ArrayList<>(DailyPayments);
    }

    // GET SUMMARY DATE
    public LocalDate getSummaryDate() {

        return this.SummaryDate;
    }

    // GET TOTAL NUMBER OF ORDERS
    public int getTotalOrders() {

        return this.TotalOrders;
    }

    // GET TOTAL VALUE OF DAILY ORDERS
    public double getTotalOrderValue() {

        return this.TotalOrderValue;
    }

    // GET ACTUAL DAILY PAYMENT COLLECTIONS
    public double getTotalCollected() {

        return this.TotalCollected;
    }

    // GET TOTAL OUTSTANDING BALANCE
    public double getTotalOutstanding() {

        return this.TotalOutstanding;
    }

    // GET RECEIVED ORDER COUNT
    public int getReceivedOrders() {

        return this.ReceivedOrders;
    }

    // GET WASHING ORDER COUNT
    public int getWashingOrders() {

        return this.WashingOrders;
    }

    // GET READY FOR PICKUP ORDER COUNT
    public int getReadyForPickupOrders() {

        return this.ReadyForPickupOrders;
    }

    // GET RELEASED ORDER COUNT
    public int getReleasedOrders() {

        return this.ReleasedOrders;
    }

    // GET OTHER ORDER STATUS COUNT
    public int getOtherOrders() {

        return this.OtherOrders;
    }

    // GET PAID ORDER COUNT
    public int getPaidOrders() {

        return this.PaidOrders;
    }

    // GET PARTIALLY PAID ORDER COUNT
    public int getPartiallyPaidOrders() {

        return this.PartiallyPaidOrders;
    }

    // GET UNPAID ORDER COUNT
    public int getUnpaidOrders() {

        return this.UnpaidOrders;
    }

    // GET TOTAL PAYMENT TRANSACTION COUNT
    public int getTotalPaymentTransactions() {

        return this.TotalPaymentTransactions;
    }

    // GET DAILY ORDER RECORDS
    public List<LaundryOrder> getDailyOrders() {

        return new ArrayList<>(this.DailyOrders);
    }

    // GET DAILY PAYMENT RECORDS
    public List<Payment> getDailyPayments() {

        return new ArrayList<>(this.DailyPayments);
    }

    // CHECK IF DAILY ORDERS EXIST
    public boolean hasOrders() {

        return this.TotalOrders > 0;
    }

    // CHECK IF DAILY PAYMENTS EXIST
    public boolean hasPayments() {

        return this.TotalPaymentTransactions > 0;
    }

    // CHECK IF SUMMARY CONTAINS NO TRANSACTIONS
    public boolean isEmpty() {

        return !hasOrders() && !hasPayments();
    }

    // VALIDATE NONNEGATIVE COUNTS
    private void validateCount(
            int Count, String FieldName) {

        if (Count < 0) {

            throw new IllegalArgumentException(
                FieldName + " cannot be negative."
            );
        }
    }

    // VALIDATE FINANCIAL AMOUNTS
    private void validateAmount(
            double Amount, String FieldName) {

        if (!Double.isFinite(Amount) || Amount < 0) {

            throw new IllegalArgumentException(
                FieldName + " must be a valid "
                + "nonnegative amount."
            );
        }
    }
}