package manager;

import model.LaundryOrder;
import model.Customer;
import model.LaundryService;
import model.Payment;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OrderManager {

    private final List<LaundryOrder> orders = new ArrayList<>();
    private final List<Payment> payments = new ArrayList<>();

    private int nextOrderId = 1;

    // Create order with automatic unique ID
    public LaundryOrder createOrder(
            Customer customer,
            LaundryService service,
            double weight) {

        while (findOrderById(nextOrderId) != null) {
            nextOrderId++;
        }

        LaundryOrder order = new LaundryOrder(
            nextOrderId,
            customer,
            service,
            weight
        );

        orders.add(order);
        nextOrderId++;

        return order;
    }

    // Add existing order
    public void addOrder(LaundryOrder order) {

        if (order == null) {
            throw new IllegalArgumentException(
                "Order cannot be null."
            );
        }

        if (findOrderById(order.getOrderId()) != null) {
            throw new IllegalArgumentException(
                "Order ID already exists."
            );
        }

        orders.add(order);

        if (order.getOrderId() >= nextOrderId) {
            nextOrderId = order.getOrderId() + 1;
        }
    }

    // View all orders
    public List<LaundryOrder> getAllOrders() {
        return new ArrayList<>(orders);
    }

    // Search order by ID
    public LaundryOrder findOrderById(int orderId) {

        for (LaundryOrder order : orders) {
            if (order.getOrderId() == orderId) {
                return order;
            }
        }

        return null;
    }

    // Search orders by customer ID
    public List<LaundryOrder> findOrdersByCustomerId(
            int customerId) {

        List<LaundryOrder> result = new ArrayList<>();

        for (LaundryOrder order : orders) {
            if (order.getCustomer().getCustomerId() == customerId) {
                result.add(order);
            }
        }

        return result;
    }

    // Check customer order references
    public boolean hasOrdersForCustomer(int customerId) {

        return !findOrdersByCustomerId(customerId).isEmpty();
    }

    // Update order status
    public boolean updateOrderStatus(
            int orderId, String status) {

        LaundryOrder order = findOrderById(orderId);

        if (order == null) {
            return false;
        }

        order.setStatus(status);
        return true;
    }

    // Update expected completion date
    public boolean updateExpectedCompletionDate(
            int orderId, LocalDate date) {

        LaundryOrder order = findOrderById(orderId);

        if (order == null) {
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

        orders.remove(order);
        return true;
    }

    // Add payment
    public void addPayment(Payment payment) {

        if (payment == null) {
            throw new IllegalArgumentException(
                "Payment cannot be null."
            );
        }

        if (findOrderById(payment.getOrderId()) == null) {
            throw new IllegalArgumentException(
                "Order does not exist."
            );
        }

        payments.add(payment);
    }

    // View all payments
    public List<Payment> getAllPayments() {
        return new ArrayList<>(payments);
    }
}
