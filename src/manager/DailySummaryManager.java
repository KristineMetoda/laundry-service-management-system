package manager;

import model.DailySummary;
import model.LaundryOrder;
import model.Payment;

import java.math.BigDecimal;
import java.math.RoundingMode;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class DailySummaryManager {

    // SHARED ORDER MANAGER
    private final OrderManager OrderController;

    // CONSTRUCTOR
    public DailySummaryManager(
            OrderManager OrderController) {

        if (OrderController == null) {

            throw new IllegalArgumentException(
                "Order manager cannot be null."
            );
        }

        this.OrderController = OrderController;
    }

    // GENERATE DAILY TRANSACTION SUMMARY
    public DailySummary generateSummary(
            LocalDate SelectedDate) {

        // VALIDATE SELECTED DATE
        validateDate(SelectedDate);

        // RETRIEVE DAILY TRANSACTION RECORDS
        List<LaundryOrder> DailyOrders =
            getOrdersByDate(SelectedDate);

        List<Payment> DailyPayments =
            getPaymentsByDate(SelectedDate);

        // INITIALIZE TRANSACTION TOTALS
        int TotalOrders = DailyOrders.size();

        BigDecimal TotalOrderValue = BigDecimal.ZERO;
        BigDecimal TotalCollected = BigDecimal.ZERO;
        BigDecimal TotalOutstanding = BigDecimal.ZERO;

        // INITIALIZE ORDER STATUS COUNTS
        int ReceivedOrders = 0;
        int WashingOrders = 0;
        int ReadyForPickupOrders = 0;
        int ReleasedOrders = 0;
        int OtherOrders = 0;

        // INITIALIZE PAYMENT STATUS COUNTS
        int PaidOrders = 0;
        int PartiallyPaidOrders = 0;
        int UnpaidOrders = 0;

        // INITIALIZE PAYMENT TRANSACTION COUNT
        int TotalPaymentTransactions =
            DailyPayments.size();

        // PROCESS DAILY ORDER RECORDS
        for (LaundryOrder OrderRecord : DailyOrders) {

            int OrderId = OrderRecord.getOrderId();

            // CALCULATE TOTAL ORDER VALUE
            TotalOrderValue = TotalOrderValue.add(BigDecimal.valueOf(
                OrderRecord.getTotalAmount()));

            // CALCULATE OUTSTANDING BALANCE
            TotalOutstanding = TotalOutstanding.add(BigDecimal.valueOf(
                OrderController.getOutstandingBalance(
                    OrderId
                )));

            // RETRIEVE CURRENT ORDER STATUS
            String OrderStatus =
                OrderRecord.getStatus();

            // COUNT ORDERS BY CURRENT STATUS
            if ("Received".equalsIgnoreCase(
                    OrderStatus)) {

                ReceivedOrders++;

            } else if ("Washing".equalsIgnoreCase(
                    OrderStatus)) {

                WashingOrders++;

            } else if ("Ready for Pickup".equalsIgnoreCase(
                    OrderStatus)) {

                ReadyForPickupOrders++;

            } else if ("Released".equalsIgnoreCase(
                    OrderStatus)) {

                ReleasedOrders++;

            } else {

                OtherOrders++;
            }

            // RETRIEVE CURRENT PAYMENT STATUS
            String PaymentStatus =
                OrderController.getPaymentStatus(
                    OrderId
                );

            // COUNT ORDERS BY PAYMENT STATUS
            if ("Paid".equalsIgnoreCase(
                    PaymentStatus)) {

                PaidOrders++;

            } else if ("Partially Paid".equalsIgnoreCase(
                    PaymentStatus)) {

                PartiallyPaidOrders++;

            } else if ("Unpaid".equalsIgnoreCase(
                    PaymentStatus)) {

                UnpaidOrders++;

            } else {

                throw new IllegalStateException(
                    "Invalid payment status for order #"
                    + OrderId
                );
            }
        }

        // CALCULATE ACTUAL DAILY PAYMENT COLLECTIONS
        for (Payment PaymentRecord : DailyPayments) {

            TotalCollected = TotalCollected.add(BigDecimal.valueOf(
                PaymentRecord.getAmount()));
        }

        // CREATE AND RETURN DAILY SUMMARY
        return new DailySummary(
            SelectedDate,
            TotalOrders,
            roundMoney(TotalOrderValue),
            roundMoney(TotalCollected),
            roundMoney(TotalOutstanding),
            ReceivedOrders,
            WashingOrders,
            ReadyForPickupOrders,
            ReleasedOrders,
            OtherOrders,
            PaidOrders,
            PartiallyPaidOrders,
            UnpaidOrders,
            TotalPaymentTransactions,
            DailyOrders,
            DailyPayments
        );
    }

    // GENERATE SUMMARY FOR CURRENT DATE
    public DailySummary generateTodaySummary() {

        return generateSummary(LocalDate.now());
    }

    // RETRIEVE ORDERS CREATED ON SELECTED DATE
    public List<LaundryOrder> getOrdersByDate(
            LocalDate SelectedDate) {

        validateDate(SelectedDate);

        List<LaundryOrder> DailyOrders =
            new ArrayList<>();

        // RETRIEVE ALL EXISTING ORDERS
        List<LaundryOrder> AllOrders =
            OrderController.getAllOrders();

        // FILTER ORDERS USING ORDER DATE
        for (LaundryOrder OrderRecord : AllOrders) {

            if (SelectedDate.equals(
                    OrderRecord.getOrderDate())) {

                DailyOrders.add(OrderRecord);
            }
        }

        // SORT ORDERS FROM NEWEST TO OLDEST
        DailyOrders.sort(
            Comparator.comparingInt(
                LaundryOrder::getOrderId
            ).reversed()
        );

        return DailyOrders;
    }

    // RETRIEVE COMPLETED PAYMENTS ON SELECTED DATE
    public List<Payment> getPaymentsByDate(
            LocalDate SelectedDate) {

        validateDate(SelectedDate);

        List<Payment> DailyPayments =
            new ArrayList<>();

        // RETRIEVE ALL EXISTING PAYMENTS
        List<Payment> AllPayments =
            OrderController.getAllPayments();

        // FILTER PAYMENTS USING PAYMENT DATE
        for (Payment PaymentRecord : AllPayments) {

            // IGNORE PAYMENTS WITHOUT VALID DATES
            if (PaymentRecord.getPaymentDate() == null) {

                continue;
            }

            // CHECK PAYMENT DATE
            boolean IsSelectedDate =
                SelectedDate.equals(
                    PaymentRecord.getPaymentDate()
                        .toLocalDate()
                );

            // CHECK COMPLETED PAYMENT STATUS
            boolean IsCompleted =
                "Completed".equalsIgnoreCase(
                    PaymentRecord.getPaymentStatus()
                );

            // INCLUDE COMPLETED PAYMENTS ONLY
            if (IsSelectedDate && IsCompleted) {

                DailyPayments.add(PaymentRecord);
            }
        }

        // SORT PAYMENTS FROM NEWEST TO OLDEST
        DailyPayments.sort(
            Comparator.comparing(
                Payment::getPaymentDate
            ).thenComparingInt(
                Payment::getPaymentId
            ).reversed()
        );

        return DailyPayments;
    }

    // RETRIEVE TOTAL ORDERS FOR SELECTED DATE
    public int getTotalOrders(
            LocalDate SelectedDate) {

        return getOrdersByDate(
            SelectedDate
        ).size();
    }

    // CALCULATE TOTAL VALUE OF DAILY ORDERS
    public double getTotalOrderValue(
            LocalDate SelectedDate) {

        BigDecimal TotalOrderValue = BigDecimal.ZERO;

        for (LaundryOrder OrderRecord :
                getOrdersByDate(SelectedDate)) {

            TotalOrderValue = TotalOrderValue.add(BigDecimal.valueOf(
                OrderRecord.getTotalAmount()));
        }

        return roundMoney(TotalOrderValue);
    }

    // CALCULATE ACTUAL DAILY COLLECTIONS
    public double getTotalCollected(
            LocalDate SelectedDate) {

        BigDecimal TotalCollected = BigDecimal.ZERO;

        for (Payment PaymentRecord :
                getPaymentsByDate(SelectedDate)) {

            TotalCollected = TotalCollected.add(BigDecimal.valueOf(
                PaymentRecord.getAmount()));
        }

        return roundMoney(TotalCollected);
    }

    // CALCULATE OUTSTANDING BALANCE OF DAILY ORDERS
    public double getTotalOutstanding(
            LocalDate SelectedDate) {

        BigDecimal TotalOutstanding = BigDecimal.ZERO;

        for (LaundryOrder OrderRecord :
                getOrdersByDate(SelectedDate)) {

            TotalOutstanding = TotalOutstanding.add(BigDecimal.valueOf(
                OrderController.getOutstandingBalance(
                    OrderRecord.getOrderId()
                )));
        }

        return roundMoney(TotalOutstanding);
    }

    // RETRIEVE TOTAL DAILY PAYMENT TRANSACTIONS
    public int getTotalPaymentTransactions(
            LocalDate SelectedDate) {

        return getPaymentsByDate(
            SelectedDate
        ).size();
    }

    // RETRIEVE ORDER ASSOCIATED WITH A PAYMENT
    public LaundryOrder findOrderById(int OrderId) {

        return OrderController.findOrderById(
            OrderId
        );
    }

    // RETRIEVE TOTAL PAID FOR AN ORDER
    public double getTotalPaid(int OrderId) {

        return OrderController.getTotalPaid(
            OrderId
        );
    }

    // RETRIEVE OUTSTANDING BALANCE FOR AN ORDER
    public double getOutstandingBalance(int OrderId) {

        return OrderController.getOutstandingBalance(
            OrderId
        );
    }

    // RETRIEVE CURRENT PAYMENT STATUS
    public String getPaymentStatus(int OrderId) {

        return OrderController.getPaymentStatus(
            OrderId
        );
    }

    // VALIDATE SELECTED DATE
    private void validateDate(LocalDate SelectedDate) {

        if (SelectedDate == null) {

            throw new IllegalArgumentException(
                "Please select a valid transaction date."
            );
        }
    }

    // ROUND FINANCIAL AMOUNTS TO TWO DECIMAL PLACES
    private double roundMoney(BigDecimal Amount) {

        return Amount.setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}