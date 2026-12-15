package manager;

import model.LaundryOrder;
import model.Customer;
import model.LaundryService;
import model.Payment;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrderManager {

    public static final String RECEIVED = "Received";
    public static final String WASHING = "Washing";
    public static final String READY_FOR_PICKUP = "Ready for Pickup";
    public static final String RELEASED = "Released";

    private final List<LaundryOrder> orders = new ArrayList<>();
    private final List<Payment> payments = new ArrayList<>();
    private final List<StatusHistoryEntry> statusHistory = new ArrayList<>();

    private int nextOrderId = 1;

    // Status history class
    public static class StatusHistoryEntry {

        private final int orderId;
        private final String status;
        private final LocalDateTime dateUpdated;

        public StatusHistoryEntry(int orderId, String status) {
            this.orderId = orderId;
            this.status = status;
            this.dateUpdated = LocalDateTime.now();
        }

        public int getOrderId() {
            return orderId;
        }

        public String getStatus() {
            return status;
        }

        public LocalDateTime getDateUpdated() {
            return dateUpdated;
        }

        @Override
        public String toString() {
            return "Order ID: " + orderId
                    + "\nStatus: " + status
                    + "\nDate Updated: " + dateUpdated;
        }
    }

    // Create order
    public LaundryOrder createOrder(
            Customer customer,
            LaundryService service,
            double weight) {

        while (findOrderById(nextOrderId) != null) {
            nextOrderId++;
        }

        LaundryOrder order = new LaundryOrder(
                nextOrderId, customer, service, weight);

        order.setStatus(RECEIVED);

        orders.add(order);
        recordStatus(order);

        nextOrderId++;

        return order;
    }

    // Add order
    public void addOrder(LaundryOrder order) {

        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null.");
        }

        if (findOrderById(order.getOrderId()) != null) {
            throw new IllegalArgumentException("Order already exists.");
        }

        order.setStatus(RECEIVED);
        orders.add(order);
        recordStatus(order);

        if (order.getOrderId() >= nextOrderId) {
            nextOrderId = order.getOrderId() + 1;
        }
    }

    // Get all orders
    public List<LaundryOrder> getAllOrders() {
        return new ArrayList<>(orders);
    }

    // Find order by ID
    public LaundryOrder findOrderById(int orderId) {

        for (LaundryOrder order : orders) {
            if (order.getOrderId() == orderId) {
                return order;
            }
        }

        return null;
    }

    // Find orders by customer ID
    public List<LaundryOrder> findOrdersByCustomerId(int customerId) {

        List<LaundryOrder> result = new ArrayList<>();

        for (LaundryOrder order : orders) {
            if (order.getCustomer().getCustomerId() == customerId) {
                result.add(order);
            }
        }

        return result;
    }

    // Check customer orders
    public boolean hasOrdersForCustomer(int customerId) {
        return !findOrdersByCustomerId(customerId).isEmpty();
    }

    // Supported statuses
    public List<String> getSupportedStatuses() {

        List<String> statuses = new ArrayList<>();

        statuses.add(RECEIVED);
        statuses.add(WASHING);
        statuses.add(READY_FOR_PICKUP);
        statuses.add(RELEASED);

        return statuses;
    }

    // Validate status transitions
    public boolean isValidTransition(String current, String next) {

        if (current == null || next == null) {
            return false;
        }

        switch (current) {

            case RECEIVED:
                return next.equals(WASHING);

            case WASHING:
                return next.equals(READY_FOR_PICKUP);

            case READY_FOR_PICKUP:
                return next.equals(RELEASED);

            case RELEASED:
                return false;

            default:
                return false;
        }
    }

    // Update status
    public boolean updateOrderStatus(int orderId, String newStatus) {

        LaundryOrder order = findOrderById(orderId);

        if (order == null || newStatus == null) {
            return false;
        }

        if (!getSupportedStatuses().contains(newStatus)) {
            return false;
        }

        if (!isValidTransition(order.getStatus(), newStatus)) {
            return false;
        }

        order.setStatus(newStatus);
        recordStatus(order);

        return true;
    }

    // Record status update
    private void recordStatus(LaundryOrder order) {

        statusHistory.add(
                new StatusHistoryEntry(
                        order.getOrderId(),
                        order.getStatus()
                )
        );
    }

    // Search orders by status
    public List<LaundryOrder> getOrdersByStatus(String status) {

        List<LaundryOrder> result = new ArrayList<>();

        if (status == null) {
            return result;
        }

        for (LaundryOrder order : orders) {
            if (order.getStatus().equalsIgnoreCase(status)) {
                result.add(order);
            }
        }

        return result;
    }

    // Get status history
    public List<StatusHistoryEntry> getStatusHistory(int orderId) {

        List<StatusHistoryEntry> result = new ArrayList<>();

        for (StatusHistoryEntry entry : statusHistory) {
            if (entry.getOrderId() == orderId) {
                result.add(entry);
            }
        }

        return result;
    }

    // Update expected completion date
    public boolean updateExpectedCompletionDate(
            int orderId, LocalDate date) {

        LaundryOrder order = findOrderById(orderId);

        if (order == null || date == null) {
            return false;
        }

        order.setExpectedCompletionDate(date);

        return true;
    }

    // Delete order
    public boolean deleteOrder(int orderId) {

        LaundryOrder order = findOrderById(orderId);

        if (order == null) {
            return false;
        }

        // Prevent deleting orders with payments
        for (Payment payment : payments) {
            if (payment.getOrderId() == orderId) {
                return false;
            }
        }

        orders.remove(order);

        statusHistory.removeIf(
                entry -> entry.getOrderId() == orderId
        );

        return true;
    }

    // Add payment
    public void addPayment(Payment payment) {

        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null.");
        }

        if (findOrderById(payment.getOrderId()) == null) {
            throw new IllegalArgumentException(
                    "Order does not exist."
            );
        }

        payments.add(payment);
    }

    // Get all payments
    public List<Payment> getAllPayments() {
        return new ArrayList<>(payments);
    }
}
