package manager;

import model.LaundryOrder;
import model.Payment;
import java.util.ArrayList;
import java.util.List;

public class OrderManager {

    private final List<LaundryOrder> orders = new ArrayList<>();
    private final List<Payment> payments = new ArrayList<>();

    // Add order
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

    // Check customer order references
    public boolean hasOrdersForCustomer(int customerId) {

        for (LaundryOrder order : orders) {

            if (order.getCustomer() != null &&
                order.getCustomer().getCustomerId() == customerId) {
                return true;
            }
        }

        return false;
    }

    // Update order status
    public boolean updateOrderStatus(int orderId, String status) {

        LaundryOrder order = findOrderById(orderId);

        if (order == null) {
            return false;
        }

        order.setStatus(status);
        return true;
    }

    // Delete order
    public boolean deleteOrder(int orderId) {

        LaundryOrder order = findOrderById(orderId);

        if (order == null) {
            return false;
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