package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LaundryOrder implements java.io.Serializable {
    
    public enum OrderStatus {
        RECEIVED,
        WASHING,
        READY_FOR_PICKUP,
        RELEASED
    }

    public enum PaymentStatus {
        PAID,
        PARTIALLY_PAID,
        UNPAID
    }

    public static class OrderItem {

        private final String serviceId;
        private final String serviceName;
        private final BigDecimal quantity;
        private final BigDecimal rate;
        private final LaundryService.Unit unit;
        private final BigDecimal charge;

        public OrderItem(LaundryService service, BigDecimal quantity) {
            if (service == null) {
                throw new IllegalArgumentException("Service is required.");
            }

            this.charge = service.calculateCharge(quantity);
            this.serviceId = service.getServiceId();
            this.serviceName = service.getServiceName();
            this.quantity = quantity;
            this.rate = service.getRate();
            this.unit = service.getUnit();
        }

        public String getServiceId() {
            return serviceId;
        }

        public String getServiceName() {
            return serviceName;
        }

        public BigDecimal getQuantity() {
            return quantity;
        }

        public BigDecimal getRate() {
            return rate;
        }

        public LaundryService.Unit getUnit() {
            return unit;
        }

        public BigDecimal getCharge() {
            return charge;
        }
    }

    private final String orderId;
    private final Customer customer;
    private final List<OrderItem> items;
    private final List<Payment> payments;
    private final LocalDateTime orderDate;
    private OrderStatus orderStatus;

    public LaundryOrder(String orderId, Customer customer,
                        LaundryService service, BigDecimal quantity) {

        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalArgumentException("Order ID is required.");
        }

        if (customer == null) {
            throw new IllegalArgumentException("Customer is required.");
        }

        this.orderId = orderId.trim();
        this.customer = customer;
        this.items = new ArrayList<>();
        this.payments = new ArrayList<>();
        this.orderDate = LocalDateTime.now();
        this.orderStatus = OrderStatus.RECEIVED;

        addService(service, quantity);
    }

    public void addService(LaundryService service, BigDecimal quantity) {
        if (orderStatus != OrderStatus.RECEIVED || !payments.isEmpty()) {
            throw new IllegalStateException("Order can no longer be modified.");
        }

        items.add(new OrderItem(service, quantity));
    }

    public BigDecimal getTotalCharge() {
        BigDecimal total = BigDecimal.ZERO;

        for (OrderItem item : items) {
            total = total.add(item.getCharge());
        }

        return total.setScale(2, java.math.RoundingMode.HALF_UP);
    }

    public BigDecimal getTotalPaid() {
        BigDecimal total = BigDecimal.ZERO;

        for (Payment payment : payments) {
            total = total.add(payment.getAmount());
        }

        return total.setScale(2, java.math.RoundingMode.HALF_UP);
    }

    public BigDecimal getBalance() {
        return getTotalCharge().subtract(getTotalPaid());
    }

    public PaymentStatus getPaymentStatus() {
        if (getTotalPaid().signum() == 0) {
            return PaymentStatus.UNPAID;
        }

        if (getBalance().signum() > 0) {
            return PaymentStatus.PARTIALLY_PAID;
        }

        return PaymentStatus.PAID;
    }

    public void recordPayment(Payment payment) {
        if (payment == null || !orderId.equals(payment.getOrderId())) {
            throw new IllegalArgumentException("Invalid payment.");
        }

        for (Payment existing : payments) {
            if (existing.getPaymentId().equals(payment.getPaymentId())) {
                throw new IllegalArgumentException("Duplicate payment ID.");
            }
        }

        if (payment.getAmount().compareTo(getBalance()) > 0) {
            throw new IllegalArgumentException("Payment exceeds remaining balance.");
        }

        payments.add(payment);
    }

    public void updateStatus(OrderStatus newStatus) {
        if (newStatus == null ||
                newStatus.ordinal() != orderStatus.ordinal() + 1) {
            throw new IllegalArgumentException("Invalid order status transition.");
        }

        if (newStatus == OrderStatus.RELEASED &&
                getPaymentStatus() != PaymentStatus.PAID) {
            throw new IllegalStateException("Order must be fully paid before release.");
        }

        orderStatus = newStatus;
    }

    public String getOrderId() {
        return orderId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public OrderStatus getOrderStatus() {
        return orderStatus;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public List<Payment> getPayments() {
        return Collections.unmodifiableList(payments);
    }
}