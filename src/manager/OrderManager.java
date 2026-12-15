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

    // Status history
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

    // View all orders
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

    // Search orders by customer ID
    public List<LaundryOrder> findOrdersByCustomerId(int customerId) {

        List<LaundryOrder> results = new ArrayList<>();

        for (LaundryOrder order : orders) {
            if (order.getCustomer().getCustomerId() == customerId) {
                results.add(order);
            }
        }

        return results;
    }

    // Search orders by order ID, customer ID, name, or phone
    public List<LaundryOrder> searchOrders(String keyword) {

        List<LaundryOrder> results = new ArrayList<>();

        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllOrders();
        }

        String search = keyword.trim().toLowerCase();

        for (LaundryOrder order : orders) {

            Customer customer = order.getCustomer();

            if (String.valueOf(order.getOrderId()).contains(search)
                    || String.valueOf(customer.getCustomerId()).contains(search)
                    || customer.getName().toLowerCase().contains(search)
                    || customer.getPhoneNumber().toLowerCase().contains(search)) {

                results.add(order);
            }
        }

        return results;
    }

    // Check if customer has orders
    public boolean hasOrdersForCustomer(int customerId) {
        return !findOrdersByCustomerId(customerId).isEmpty();
    }

    // Get supported statuses
    public List<String> getSupportedStatuses() {

        List<String> statuses = new ArrayList<>();

        statuses.add(RECEIVED);
        statuses.add(WASHING);
        statuses.add(READY_FOR_PICKUP);
        statuses.add(RELEASED);

        return statuses;
    }

    // Validate status transition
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

    // Update order status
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

    // Record status history
    private void recordStatus(LaundryOrder order) {

        statusHistory.add(
                new StatusHistoryEntry(
                        order.getOrderId(),
                        order.getStatus()
                )
        );
    }

    // Get orders by status
    public List<LaundryOrder> getOrdersByStatus(String status) {

        List<LaundryOrder> results = new ArrayList<>();

        if (status == null || status.trim().isEmpty()) {
            return getAllOrders();
        }

        for (LaundryOrder order : orders) {
            if (order.getStatus().equalsIgnoreCase(status.trim())) {
                results.add(order);
            }
        }

        return results;
    }

    // Filter orders by date range (inclusive)
    public List<LaundryOrder> filterOrdersByDate(
            LocalDate startDate,
            LocalDate endDate) {

        List<LaundryOrder> results = new ArrayList<>();

        if (startDate != null && endDate != null
                && startDate.isAfter(endDate)) {
            return results;
        }

        for (LaundryOrder order : orders) {

            LocalDate orderDate = order.getOrderDate();

            boolean afterStart = startDate == null
                    || !orderDate.isBefore(startDate);

            boolean beforeEnd = endDate == null
                    || !orderDate.isAfter(endDate);

            if (afterStart && beforeEnd) {
                results.add(order);
            }
        }

        return results;
    }

    // Filter by status and date range together
    public List<LaundryOrder> filterOrders(
            String status,
            LocalDate startDate,
            LocalDate endDate) {

        List<LaundryOrder> results = new ArrayList<>();

        if (startDate != null && endDate != null
                && startDate.isAfter(endDate)) {
            return results;
        }

        for (LaundryOrder order : orders) {

            boolean matchesStatus = status == null
                    || status.trim().isEmpty()
                    || order.getStatus().equalsIgnoreCase(status.trim());

            LocalDate orderDate = order.getOrderDate();

            boolean matchesStart = startDate == null
                    || !orderDate.isBefore(startDate);

            boolean matchesEnd = endDate == null
                    || !orderDate.isAfter(endDate);

            if (matchesStatus && matchesStart && matchesEnd) {
                results.add(order);
            }
        }

        return results;
    }

    // Get status history
    public List<StatusHistoryEntry> getStatusHistory(int orderId) {

        List<StatusHistoryEntry> results = new ArrayList<>();

        for (StatusHistoryEntry entry : statusHistory) {
            if (entry.getOrderId() == orderId) {
                results.add(entry);
            }
        }

        return results;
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
            throw new IllegalArgumentException(
                    "Payment cannot be null.");
        }

        if (findOrderById(payment.getOrderId()) == null) {
            throw new IllegalArgumentException(
                    "Order does not exist.");
        }

        payments.add(payment);
    }

    // View all payments
    public List<Payment> getAllPayments() {
        return new ArrayList<>(payments);
    }

    // Clear order search and filters
    public List<LaundryOrder> clearOrderFilters() {
        return getAllOrders();
    }
}