package manager;

import model.LaundryOrder;
import model.LaundryItem;
import model.Customer;
import model.LaundryService;
import model.Payment;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrderManager {

    public static final String RECEIVED = "Received";
    public static final String WASHING = "Washing";
    public static final String READY_FOR_PICKUP = "Ready for Pickup";
    public static final String RELEASED = "Released";

    public static final String UNPAID = "Unpaid";
    public static final String PARTIALLY_PAID = "Partially Paid";
    public static final String PAID = "Paid";

    private final List<LaundryOrder> orders = new ArrayList<>();
    private final List<Payment> payments = new ArrayList<>();
    private final List<StatusHistoryEntry> statusHistory = new ArrayList<>();

    private int nextOrderId = 1;
    private int nextPaymentId = 1;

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

        if (service != null && service.getPricingType() == LaundryService.PricingType.PER_ITEM) throw new IllegalArgumentException("Item-based orders require item quantities.");
        while (findOrderById(nextOrderId) != null) {
            nextOrderId++;
        }

        LaundryOrder order = new LaundryOrder(
                nextOrderId, customer, service, weight);

        order.setStatus(RECEIVED);

        order.getTotalAmount();
        order.bindManager(this);
        order.lockItems();
        orders.add(order);
        recordStatus(order);

        nextOrderId++;

        return order;
    }

    // Create an order from validated laundry items.
    public LaundryOrder createOrder(Customer customer, List<LaundryItem> items) {
        if (items == null || items.isEmpty()) throw new IllegalArgumentException("Add at least one laundry item.");
        double weight = 0;
        for (LaundryItem item : items) {
            if (item == null || !item.getService().isActive()) throw new IllegalArgumentException("Select an active service.");
            weight += item.getWeight();
        }
        LaundryOrder order = new LaundryOrder(nextOrderId, customer, items.get(0).getService(), weight);
        for (LaundryItem item : items) order.addItem(item);
        addOrder(order);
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

        if (order.getItems().isEmpty() && order.getSavedPricingType() == LaundryService.PricingType.PER_ITEM) throw new IllegalArgumentException("Item-based orders require items.");
        order.setStatus(RECEIVED);
        order.getTotalAmount();
        order.bindManager(this);
        order.lockItems();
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

    // Search orders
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

    public boolean hasOrdersForCustomer(int customerId) {
        return !findOrdersByCustomerId(customerId).isEmpty();
    }

    // Supported order statuses
    public List<String> getSupportedStatuses() {

        List<String> statuses = new ArrayList<>();

        statuses.add(RECEIVED);
        statuses.add(WASHING);
        statuses.add(READY_FOR_PICKUP);
        statuses.add(RELEASED);

        return statuses;
    }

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

        // Require full payment before releasing an order.
        if (RELEASED.equals(newStatus)
                && !PAID.equals(getPaymentStatus(orderId))) {
            return false;
        }

        AuthorizedOrder = order;
        AuthorizedStatus = newStatus;
        try { order.setManagedStatus(this, newStatus); } finally { AuthorizedOrder = null; AuthorizedStatus = null; }
        recordStatus(order);

        return true;
    }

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

    // Filter orders by date
    public List<LaundryOrder> filterOrdersByDate(
            LocalDate startDate, LocalDate endDate) {

        List<LaundryOrder> results = new ArrayList<>();

        if (startDate != null && endDate != null
                && startDate.isAfter(endDate)) {
            return results;
        }

        for (LaundryOrder order : orders) {

            LocalDate date = order.getOrderDate();

            boolean afterStart = startDate == null
                    || !date.isBefore(startDate);

            boolean beforeEnd = endDate == null
                    || !date.isAfter(endDate);

            if (afterStart && beforeEnd) {
                results.add(order);
            }
        }

        return results;
    }

    // Filter by status and date
    public List<LaundryOrder> filterOrders(
            String status, LocalDate startDate, LocalDate endDate) {

        List<LaundryOrder> results = new ArrayList<>();

        if (startDate != null && endDate != null
                && startDate.isAfter(endDate)) {
            return results;
        }

        for (LaundryOrder order : orders) {

            boolean matchesStatus = status == null
                    || status.trim().isEmpty()
                    || order.getStatus().equalsIgnoreCase(status.trim());

            LocalDate date = order.getOrderDate();

            boolean matchesStart = startDate == null
                    || !date.isBefore(startDate);

            boolean matchesEnd = endDate == null
                    || !date.isAfter(endDate);

            if (matchesStatus && matchesStart && matchesEnd) {
                results.add(order);
            }
        }

        return results;
    }

    private LaundryOrder AuthorizedOrder;
    private String AuthorizedStatus;
    public boolean authorizesStatus(LaundryOrder Order, String Status) {
        return AuthorizedOrder == Order && java.util.Objects.equals(AuthorizedStatus, Status);
    }
    public boolean canModifyOrder(int Id) {
        LaundryOrder Order = findOrderById(Id);
        return Order != null && RECEIVED.equals(Order.getStatus()) && getPaymentsByOrderId(Id).isEmpty();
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

        if (order == null || date == null || !canModifyOrder(orderId)) {
            return false;
        }

        order.setExpectedCompletionDate(date);
        return true;
    }

    // Delete order only if it has no payment records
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

        if (!RECEIVED.equals(order.getStatus())) return false;
        orders.remove(order);

        statusHistory.removeIf(
                entry -> entry.getOrderId() == orderId
        );

        return true;
    }

    // ==============================
    // PAYMENT PROCESSING
    // ==============================

    // Supported payment methods
    public List<String> getSupportedPaymentMethods() {

        List<String> methods = new ArrayList<>();

        methods.add("Cash");
        methods.add("GCash");
        methods.add("Bank Transfer");

        return methods;
    }

    // Record a new payment with automatic payment ID
    public synchronized Payment recordPayment(
            int orderId, double amount, String paymentMethod) {

        LaundryOrder order = findOrderById(orderId);

        if (order == null) {
            throw new IllegalArgumentException(
                    "Cannot record payment. Order does not exist.");
        }

        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero.");
        }

        if (paymentMethod == null ||
                !getSupportedPaymentMethods().stream()
                        .anyMatch(method ->
                                method.equalsIgnoreCase(paymentMethod.trim()))) {
            throw new IllegalArgumentException(
                    "Unsupported payment method.");
        }

        Payment.validateAmount(amount);
        double balance = getReservedBalance(orderId);

        if (amount > balance) {
            throw new IllegalArgumentException(
                    "Payment exceeds outstanding balance of ₱" + balance);
        }

        while (payments.stream().anyMatch(P -> P.getPaymentId() == nextPaymentId)) nextPaymentId = nextPaymentId == Integer.MAX_VALUE ? 1 : nextPaymentId + 1;
        Payment payment = new Payment(
                nextPaymentId,
                orderId,
                amount,
                paymentMethod.trim()
        );

        payment.setPaymentStatus("Completed");

        payment.bindManager(this);
        payments.add(payment);
        nextPaymentId = nextPaymentId == Integer.MAX_VALUE ? 1 : nextPaymentId + 1;

        return payment;
    }

    // Add an existing payment record
    public synchronized void addPayment(Payment payment) {

        if (payment == null) {
            throw new IllegalArgumentException(
                    "Payment cannot be null.");
        }

        LaundryOrder order = findOrderById(payment.getOrderId());

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order does not exist.");
        }

        for (Payment existing : payments) {
            if (existing.getPaymentId() == payment.getPaymentId()) {
                throw new IllegalArgumentException(
                        "Payment ID already exists.");
            }
        }

        if (!Double.isFinite(payment.getAmount())
                || payment.getAmount() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid payment amount.");
        }

        Payment.validateAmount(payment.getAmount());
        if (getSupportedPaymentMethods().stream().noneMatch(
                method -> method.equalsIgnoreCase(payment.getPaymentMethod().trim()))) {
            throw new IllegalArgumentException("Unsupported payment method.");
        }

        if (payment.getAmount() > getReservedBalance(
                payment.getOrderId())) {
            throw new IllegalArgumentException(
                    "Payment exceeds outstanding balance.");
        }

        payment.setPaymentStatus("Completed");
        payment.bindManager(this);
        payments.add(payment);

        if (payment.getPaymentId() >= nextPaymentId) {
            nextPaymentId = payment.getPaymentId() == Integer.MAX_VALUE ? 1 : payment.getPaymentId() + 1;
        }
    }

    // RESERVE ALL REGISTERED PAYMENTS EVEN WHEN PENDING
    private double getReservedBalance(int Id) {
        BigDecimal Balance = BigDecimal.valueOf(findOrderById(Id).getTotalAmount());
        for (Payment Record : payments) if (Record.getOrderId() == Id) Balance = Balance.subtract(BigDecimal.valueOf(Record.getAmount()));
        return Balance.max(BigDecimal.ZERO).doubleValue();
    }

    // Get all payment records
    public List<Payment> getAllPayments() {
        return new ArrayList<>(payments);
    }

    // Get payments for one order
    public List<Payment> getPaymentsByOrderId(int orderId) {

        List<Payment> results = new ArrayList<>();

        for (Payment payment : payments) {
            if (payment.getOrderId() == orderId) {
                results.add(payment);
            }
        }

        return results;
    }

    // Calculate total amount paid for an order
    public double getTotalPaid(int orderId) {

        BigDecimal totalPaid = BigDecimal.ZERO;

        for (Payment payment : payments) {
            if (payment.getOrderId() == orderId
                    && "Completed".equalsIgnoreCase(
                            payment.getPaymentStatus())) {
                totalPaid = totalPaid.add(BigDecimal.valueOf(payment.getAmount()));
            }
        }

        return totalPaid.doubleValue();
    }

    // Calculate remaining balance
    public double getOutstandingBalance(int orderId) {

        LaundryOrder order = findOrderById(orderId);

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order does not exist.");
        }

        return BigDecimal.valueOf(order.getTotalAmount())
                .subtract(BigDecimal.valueOf(getTotalPaid(orderId)))
                .max(BigDecimal.ZERO).doubleValue();
    }

    // Get payment status for an order
    public String getPaymentStatus(int orderId) {

        LaundryOrder order = findOrderById(orderId);

        if (order == null) {
            throw new IllegalArgumentException(
                    "Order does not exist.");
        }

        double paid = getTotalPaid(orderId);

        if (paid <= 0) {
            return UNPAID;
        }

        if (getOutstandingBalance(orderId) > 0) {
            return PARTIALLY_PAID;
        }

        return PAID;
    }

    // Calculate actual collected revenue
    public double getTotalCollectedRevenue() {

        BigDecimal revenue = BigDecimal.ZERO;

        for (Payment payment : payments) {
            if ("Completed".equalsIgnoreCase(
                    payment.getPaymentStatus())) {
                revenue = revenue.add(BigDecimal.valueOf(payment.getAmount()));
            }
        }

        return revenue.doubleValue();
    }

    // Clear order filters
    public List<LaundryOrder> clearOrderFilters() {
        return getAllOrders();
    }
}