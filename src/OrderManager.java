package manager;

import model.Customer;
import model.LaundryService;
import model.LaundryOrder;
import model.Payment;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class OrderManager {

    private final List<LaundryOrder> orders = new ArrayList<>();
    private final CustomerManager customerManager;

    private int nextOrderId = 1;
    private int nextPaymentId = 1;

    public OrderManager(CustomerManager customerManager) {
        if (customerManager == null) {
            throw new IllegalArgumentException("Customer manager is required.");
        }

        this.customerManager = customerManager;
    }

    public LaundryOrder createOrder(String customerId,
                                    LaundryService service,
                                    BigDecimal quantity) {

        Customer customer = customerManager.findCustomer(customerId);

        if (customer == null) {
            throw new IllegalArgumentException("Customer is not registered.");
        }

        String orderId = String.format("O%03d", nextOrderId);

        LaundryOrder order = new LaundryOrder(
                orderId, customer, service, quantity);

        orders.add(order);
        nextOrderId++;

        return order;
    }

    public LaundryOrder findOrder(String orderId) {
        if (orderId == null || orderId.trim().isEmpty()) {
            return null;
        }

        for (LaundryOrder order : orders) {
            if (order.getOrderId().equalsIgnoreCase(orderId.trim())) {
                return order;
            }
        }

        return null;
    }

    private LaundryOrder requireOrder(String orderId) {
        LaundryOrder order = findOrder(orderId);

        if (order == null) {
            throw new IllegalArgumentException("Order not found.");
        }

        return order;
    }

    public List<LaundryOrder> getAllOrders() {
        return new ArrayList<>(orders);
    }

    public void addServiceToOrder(String orderId,
                                  LaundryService service,
                                  BigDecimal quantity) {

        requireOrder(orderId).addService(service, quantity);
    }

    public void updateOrderStatus(String orderId,
                                  LaundryOrder.OrderStatus status) {

        requireOrder(orderId).updateStatus(status);
    }

    public Payment processPayment(String orderId, BigDecimal amount) {

        LaundryOrder order = requireOrder(orderId);

        String paymentId = String.format("P%03d", nextPaymentId);

        Payment payment = new Payment(paymentId, orderId, amount);

        order.recordPayment(payment);
        nextPaymentId++;

        return payment;
    }

    public boolean hasOrdersForCustomer(String customerId) {
        if (customerId == null) {
            return false;
        }

        for (LaundryOrder order : orders) {
            if (order.getCustomer().getCustomerId()
                    .equalsIgnoreCase(customerId.trim())) {
                return true;
            }
        }

        return false;
    }

    public List<LaundryOrder> filterByStatus(
            LaundryOrder.OrderStatus status) {

        List<LaundryOrder> results = new ArrayList<>();

        if (status == null) {
            return results;
        }

        for (LaundryOrder order : orders) {
            if (order.getOrderStatus() == status) {
                results.add(order);
            }
        }

        return results;
    }

    public BigDecimal getTotalRevenue() {
        BigDecimal revenue = BigDecimal.ZERO;

        for (LaundryOrder order : orders) {
            revenue = revenue.add(order.getTotalPaid());
        }

        return revenue.setScale(2, java.math.RoundingMode.HALF_UP);
    }

    public BigDecimal getTotalOutstandingBalance() {
        BigDecimal balance = BigDecimal.ZERO;

        for (LaundryOrder order : orders) {
            balance = balance.add(order.getBalance());
        }

        return balance.setScale(2, java.math.RoundingMode.HALF_UP);
    }

    public int getOrderCount() {
        return orders.size();
    }
}