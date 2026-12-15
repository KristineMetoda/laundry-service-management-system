package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Receipt {

    // RECEIPT INFORMATION
    private final String ReceiptId;
    private final LocalDateTime ReceiptDate;

    // ORDER INFORMATION
    private final int OrderId;
    private final String CustomerName;
    private final LocalDate OrderDate;
    private final String OrderStatus;

    // SERVICE AND PAYMENT DETAILS
    private final List<String> ServiceDetails;
    private final List<String> PaymentDetails;

    // TRANSACTION INFORMATION
    private final double TotalAmount;
    private final double AmountPaid;
    private final double RemainingBalance;
    private final String PaymentStatus;

    // CONSTRUCTOR
    public Receipt(String ReceiptId,
                   int OrderId,
                   String CustomerName,
                   LocalDate OrderDate,
                   String OrderStatus,
                   List<String> ServiceDetails,
                   List<String> PaymentDetails,
                   double TotalAmount,
                   double AmountPaid,
                   double RemainingBalance,
                   String PaymentStatus) {

        // VALIDATE RECEIPT INFORMATION
        if (ReceiptId == null || ReceiptId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Receipt ID is required."
            );
        }

        if (OrderId <= 0) {
            throw new IllegalArgumentException(
                "Invalid order ID."
            );
        }

        if (CustomerName == null ||
            CustomerName.trim().isEmpty()) {

            throw new IllegalArgumentException(
                "Customer name is required."
            );
        }

        if (OrderDate == null) {
            throw new IllegalArgumentException(
                "Order date is required."
            );
        }

        if (OrderStatus == null ||
            OrderStatus.trim().isEmpty()) {

            throw new IllegalArgumentException(
                "Order status is required."
            );
        }

        if (ServiceDetails == null ||
            ServiceDetails.isEmpty()) {

            throw new IllegalArgumentException(
                "Laundry service details are required."
            );
        }

        if (PaymentDetails == null) {
            throw new IllegalArgumentException(
                "Payment details cannot be null."
            );
        }

        // VALIDATE TRANSACTION AMOUNTS
        if (!Double.isFinite(TotalAmount) ||
            !Double.isFinite(AmountPaid) ||
            !Double.isFinite(RemainingBalance) ||
            TotalAmount < 0 ||
            AmountPaid < 0 ||
            RemainingBalance < 0) {

            throw new IllegalArgumentException(
                "Invalid transaction amounts."
            );
        }

        if (AmountPaid > TotalAmount) {
            throw new IllegalArgumentException(
                "Amount paid cannot exceed total charges."
            );
        }

        if (Math.abs(
            TotalAmount - AmountPaid - RemainingBalance
        ) > 0.005) {

            throw new IllegalArgumentException(
                "Transaction balance is inconsistent."
            );
        }

        if (PaymentStatus == null ||
            PaymentStatus.trim().isEmpty()) {

            throw new IllegalArgumentException(
                "Payment status is required."
            );
        }

        // INITIALIZE RECEIPT INFORMATION
        this.ReceiptId = ReceiptId.trim();
        this.ReceiptDate = LocalDateTime.now();

        // INITIALIZE ORDER INFORMATION
        this.OrderId = OrderId;
        this.CustomerName = CustomerName.trim();
        this.OrderDate = OrderDate;
        this.OrderStatus = OrderStatus.trim();

        // PRESERVE TRANSACTION DETAILS
        this.ServiceDetails = new ArrayList<>(ServiceDetails);
        this.PaymentDetails = new ArrayList<>(PaymentDetails);

        // INITIALIZE TRANSACTION INFORMATION
        this.TotalAmount = TotalAmount;
        this.AmountPaid = AmountPaid;
        this.RemainingBalance = RemainingBalance;
        this.PaymentStatus = PaymentStatus.trim();
    }

    // RECEIPT GETTERS
    public String getReceiptId() {
        return this.ReceiptId;
    }

    public LocalDateTime getReceiptDate() {
        return this.ReceiptDate;
    }

    // ORDER GETTERS
    public int getOrderId() {
        return this.OrderId;
    }

    public String getCustomerName() {
        return this.CustomerName;
    }

    public LocalDate getOrderDate() {
        return this.OrderDate;
    }

    public String getOrderStatus() {
        return this.OrderStatus;
    }

    // SERVICE AND PAYMENT GETTERS
    public List<String> getServiceDetails() {
        return new ArrayList<>(this.ServiceDetails);
    }

    public List<String> getPaymentDetails() {
        return new ArrayList<>(this.PaymentDetails);
    }

    // TRANSACTION GETTERS
    public double getTotalAmount() {
        return this.TotalAmount;
    }

    public double getAmountPaid() {
        return this.AmountPaid;
    }

    public double getRemainingBalance() {
        return this.RemainingBalance;
    }

    public String getPaymentStatus() {
        return this.PaymentStatus;
    }
}