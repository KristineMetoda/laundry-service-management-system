package manager;

import model.LaundryOrder;
import model.Payment;
import java.util.ArrayList;
import java.util.List;

public class OrderManager {

    private List<LaundryOrder> orders = new ArrayList<>();
    private List<Payment> payments = new ArrayList<>();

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

    public List<LaundryOrder> getAllOrders() {
        return new ArrayList<>(orders);
    }

    public LaundryOrder findOrderById(int orderId) {
        for (LaundryOrder order : orders) {
            if (order.getOrderId() == orderId) {
                return order;
            }
        }
        return null;
    }

    public boolean updateOrderStatus(int orderId, String status) {
        LaundryOrder order = findOrderById(orderId);

        if (order == null) {
            return false;
        }

        order.setStatus(status);
        return true;
    }

    public boolean deleteOrder(int orderId) {
        LaundryOrder order = findOrderById(orderId);

        if (order == null) {
            return false;
        }

        orders.remove(order);
        return true;
    }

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

    public List<Payment> getAllPayments() {
        return new ArrayList<>(payments);
    }
}