package model;

import java.time.LocalDateTime;
import java.math.BigDecimal;

public class Payment {

    private final int paymentId;
    private final int orderId;
    private final double amount;
    private final String paymentMethod;
    private String paymentStatus;
    private manager.OrderManager Owner;
    private final LocalDateTime paymentDate;

    public Payment(int paymentId, int orderId,
                   double amount, String paymentMethod) {

        if (paymentId <= 0 || orderId <= 0) {
            throw new IllegalArgumentException(
                "Invalid payment ID or order ID."
            );
        }

        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException(
                "Payment amount must be greater than zero."
            );
        }

        validateAmount(amount);

        if (paymentMethod == null ||
            paymentMethod.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Payment method is required."
            );
        }

        this.paymentId = paymentId;
        this.orderId = orderId;
        this.amount = amount;
        this.paymentMethod = paymentMethod.trim();
        this.paymentStatus = "Pending";
        this.paymentDate = LocalDateTime.now();
    }

    // VALIDATE CURRENCY PRECISION WITHOUT SILENT ROUNDING
    public static void validateAmount(double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero.");
        }
        if (BigDecimal.valueOf(amount).stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Payment amount must have at most two decimal places.");
        }
    }

    public int getPaymentId() {
        return paymentId;
    }

    public int getOrderId() {
        return orderId;
    }

    public double getAmount() {
        return amount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public void bindManager(manager.OrderManager Manager) {
        if (Owner != null || Manager == null) throw new IllegalArgumentException("Payment already registered or invalid manager.");
        Owner = Manager;
    }

    public void setPaymentStatus(String paymentStatus) {
        if (paymentStatus == null ||
            paymentStatus.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Payment status cannot be empty."
            );
        }

        String Status = paymentStatus.trim();
        if (!Status.equals("Pending") && !Status.equals("Completed")) throw new IllegalArgumentException("Unsupported payment status.");
        if (Owner != null && Status.equals("Pending") && "Released".equals(Owner.findOrderById(orderId).getStatus())) throw new IllegalArgumentException("Released order payment cannot be reopened.");
        this.paymentStatus = Status;
    }

    @Override
    public String toString() {
        return "Payment ID: " + paymentId
                + "\nOrder ID: " + orderId
                + "\nAmount: ₱" + amount
                + "\nMethod: " + paymentMethod
                + "\nStatus: " + paymentStatus
                + "\nDate: " + paymentDate;
    }
}