package model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

public class Payment implements java.io.Serializable {

    private final String paymentId;
    private final String orderId;
    private final BigDecimal amount;
    private final LocalDateTime paymentDate;

    public Payment(String paymentId, String orderId, BigDecimal amount) {

        if (paymentId == null || paymentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Payment ID is required.");
        }

        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("Order ID is required.");
        }

        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Payment must be greater than zero.");
        }

        BigDecimal normalizedAmount = amount.setScale(2, RoundingMode.HALF_UP);

        if (normalizedAmount.signum() <= 0) {
            throw new IllegalArgumentException("Payment amount is too small.");
        }

        this.paymentId = paymentId.trim();
        this.orderId = orderId.trim();
        this.amount = normalizedAmount;
        this.paymentDate = LocalDateTime.now();
    }

    public String getPaymentId() {
        return paymentId;
    }

    public String getOrderId() {
        return orderId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }
}