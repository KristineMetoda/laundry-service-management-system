package manager;

import model.LaundryOrder;
import model.Payment;
import model.Customer;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class HistoryManager {

    // SHARED ORDER MANAGER
    private final OrderManager OrderController;

    // CONSTRUCTOR
    public HistoryManager(OrderManager OrderController) {

        if (OrderController == null) {
            throw new IllegalArgumentException(
                "Order manager is required."
            );
        }

        this.OrderController = OrderController;
    }

    // RETRIEVE ALL ORDER HISTORY
    public List<LaundryOrder> getAllOrders() {

        List<LaundryOrder> Orders =
            OrderController.getAllOrders();

        // DISPLAY MOST RECENT ORDERS FIRST
        Orders.sort(
            Comparator.comparing(
                LaundryOrder::getOrderDate
            ).thenComparingInt(
                LaundryOrder::getOrderId
            ).reversed()
        );

        return Orders;
    }

    // RETRIEVE ALL PAYMENT HISTORY
    public List<Payment> getAllPayments() {

        List<Payment> Payments =
            OrderController.getAllPayments();

        Payments.sort(
            Comparator.comparing(
                Payment::getPaymentDate
            ).reversed()
        );

        return Payments;
    }

    // FIND SPECIFIC ORDER
    public LaundryOrder findOrderById(int OrderId) {

        return OrderController.findOrderById(
            OrderId
        );
    }

    // RETRIEVE PAYMENTS ASSOCIATED WITH AN ORDER
    public List<Payment> getPaymentsByOrderId(
            int OrderId) {

        validateOrder(OrderId);

        List<Payment> Payments =
            OrderController.getPaymentsByOrderId(
                OrderId
            );

        Payments.sort(
            Comparator.comparing(
                Payment::getPaymentDate
            ).reversed()
        );

        return Payments;
    }

    // SEARCH ORDER HISTORY
    public List<LaundryOrder> searchOrders(
            String Keyword) {

        return filterOrders(
            Keyword,
            "All Statuses",
            null,
            null
        );
    }

    // FILTER ORDER HISTORY
    public List<LaundryOrder> filterOrders(
            String Keyword,
            String PaymentStatus,
            LocalDate StartDate,
            LocalDate EndDate) {

        // VALIDATE DATE RANGE
        if (StartDate != null &&
            EndDate != null &&
            StartDate.isAfter(EndDate)) {

            throw new IllegalArgumentException(
                "Start date cannot be after end date."
            );
        }

        String Search = Keyword == null
            ? ""
            : Keyword.trim().toLowerCase(Locale.ROOT);

        List<LaundryOrder> Results =
            new ArrayList<>();

        // CHECK EXISTING ORDER RECORDS
        for (LaundryOrder Order : getAllOrders()) {

            Customer CustomerRecord =
                Order.getCustomer();

            // MATCH CUSTOMER OR ORDER INFORMATION
            boolean MatchesKeyword =
                Search.isEmpty()

                || String.valueOf(
                    Order.getOrderId()
                ).contains(Search)

                || String.valueOf(
                    CustomerRecord.getCustomerId()
                ).contains(Search)

                || CustomerRecord.getName()
                    .toLowerCase(Locale.ROOT)
                    .contains(Search)

                || CustomerRecord.getPhoneNumber()
                    .toLowerCase(Locale.ROOT)
                    .contains(Search)

                || CustomerRecord.getAddress()
                    .toLowerCase(Locale.ROOT)
                    .contains(Search)

                || Order.getOrderDate()
                    .toString()
                    .contains(Search);

            // MATCH PAYMENT STATUS
            boolean MatchesStatus =
                PaymentStatus == null

                || PaymentStatus.trim().isEmpty()

                || "All Statuses".equalsIgnoreCase(
                    PaymentStatus
                )

                || getPaymentStatus(
                    Order.getOrderId()
                ).equalsIgnoreCase(PaymentStatus);

            // MATCH START DATE
            boolean MatchesStartDate =
                StartDate == null

                || !Order.getOrderDate()
                    .isBefore(StartDate);

            // MATCH END DATE
            boolean MatchesEndDate =
                EndDate == null

                || !Order.getOrderDate()
                    .isAfter(EndDate);

            // INCLUDE MATCHING ORDERS
            if (MatchesKeyword &&
                MatchesStatus &&
                MatchesStartDate &&
                MatchesEndDate) {

                Results.add(Order);
            }
        }

        return Results;
    }

    // RETRIEVE TOTAL ORDER CHARGES
    public double getTotalCharges(int OrderId) {

        LaundryOrder Order =
            validateOrder(OrderId);

        return Order.getTotalAmount();
    }

    // RETRIEVE TOTAL AMOUNT PAID
    public double getTotalPaid(int OrderId) {

        validateOrder(OrderId);

        return OrderController.getTotalPaid(
            OrderId
        );
    }

    // RETRIEVE OUTSTANDING BALANCE
    public double getOutstandingBalance(
            int OrderId) {

        validateOrder(OrderId);

        return OrderController.getOutstandingBalance(
            OrderId
        );
    }

    // RETRIEVE PAYMENT STATUS
    public String getPaymentStatus(int OrderId) {

        validateOrder(OrderId);

        return OrderController.getPaymentStatus(
            OrderId
        );
    }

    // COUNT ALL ORDERS
    public int getTotalOrderCount() {

        return OrderController.getAllOrders().size();
    }

    // COUNT ALL PAYMENT RECORDS
    public int getTotalPaymentCount() {

        return OrderController.getAllPayments().size();
    }

    // CALCULATE TOTAL COLLECTED PAYMENTS
    public double getTotalCollected() {

        return OrderController.getTotalCollectedRevenue();
    }

    // CALCULATE TOTAL OUTSTANDING BALANCE
    public double getTotalOutstanding() {

        double TotalOutstanding = 0;

        for (LaundryOrder Order : getAllOrders()) {

            TotalOutstanding +=
                getOutstandingBalance(
                    Order.getOrderId()
                );
        }

        return roundMoney(TotalOutstanding);
    }

    // COUNT ORDERS BY PAYMENT STATUS
    public int getOrderCountByPaymentStatus(
            String PaymentStatus) {

        int Count = 0;

        for (LaundryOrder Order : getAllOrders()) {

            String CurrentStatus =
                getPaymentStatus(
                    Order.getOrderId()
                );

            if (CurrentStatus.equalsIgnoreCase(
                    PaymentStatus)) {

                Count++;
            }
        }

        return Count;
    }

    // RETRIEVE CUSTOMER ORDER HISTORY
    public List<LaundryOrder> getCustomerHistory(
            int CustomerId) {

        List<LaundryOrder> Results =
            new ArrayList<>();

        for (LaundryOrder Order : getAllOrders()) {

            if (Order.getCustomer().getCustomerId()
                    == CustomerId) {

                Results.add(Order);
            }
        }

        return Results;
    }

    // VALIDATE EXISTING ORDER
    private LaundryOrder validateOrder(int OrderId) {

        LaundryOrder Order =
            OrderController.findOrderById(OrderId);

        if (Order == null) {

            throw new IllegalArgumentException(
                "Order does not exist."
            );
        }

        return Order;
    }

    // ROUND MONETARY VALUES
    private double roundMoney(double Amount) {

        return Math.round(Amount * 100.0) / 100.0;
    }
}