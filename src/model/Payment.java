package model;

import java.time.LocalDateTime;

public class Payment {

    private int paymentId;
    private int orderId;
    private double amount;
    private String paymentMethod;
    private String paymentStatus;
    private LocalDateTime paymentDate;

    public Payment(int paymentId, int orderId,
                   double amount, String paymentMethod) {

        if (amount <= 0) {
            throw new IllegalArgumentException(
                "Payment amount must be greater than zero."
            );
        }

        this.paymentId = paymentId;
        this.orderId = orderId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = "Pending";
        this.paymentDate = LocalDateTime.now();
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

    public void setPaymentStatus(String paymentStatus) {
        if (paymentStatus == null || paymentStatus.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Payment status cannot be empty."
            );
        }
        this.paymentStatus = paymentStatus;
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