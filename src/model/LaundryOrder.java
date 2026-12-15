package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LaundryOrder {

    private final int orderId;
    private final Customer customer;
    private final LaundryService service;
    private final double weight;
    private final double totalAmount;
    private final LocalDate orderDate;

    private LocalDate expectedCompletionDate;
    private String status;

    private final List<LaundryItem> items = new ArrayList<>();

    public LaundryOrder(int orderId, Customer customer,
                        LaundryService service, double weight) {

        if (orderId <= 0) {
            throw new IllegalArgumentException("Invalid order ID.");
        }

        if (customer == null || service == null) {
            throw new IllegalArgumentException(
                "Customer and service are required."
            );
        }

        if (!Double.isFinite(weight) || weight <= 0) {
            throw new IllegalArgumentException(
                "Weight must be greater than zero."
            );
        }

        this.orderId = orderId;
        this.customer = customer;
        this.service = service;
        this.weight = weight;

        // Preserve the original price at order creation
        this.totalAmount = weight * service.getPricePerKilo();

        this.orderDate = LocalDate.now();
        this.expectedCompletionDate = orderDate.plusDays(3);
        this.status = "Pending";
    }

    public int getOrderId() {
        return orderId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public LaundryService getService() {
        return service;
    }

    public double getWeight() {
        return weight;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public LocalDate getExpectedCompletionDate() {
        return expectedCompletionDate;
    }

    public String getStatus() {
        return status;
    }

    public void setExpectedCompletionDate(LocalDate date) {
        if (date == null || date.isBefore(orderDate)) {
            throw new IllegalArgumentException(
                "Expected completion date cannot be before order date."
            );
        }

        this.expectedCompletionDate = date;
    }

    public void setStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Status cannot be empty."
            );
        }

        this.status = status.trim();
    }

    public void addItem(LaundryItem item) {
        if (item == null) {
            throw new IllegalArgumentException(
                "Laundry item cannot be null."
            );
        }

        items.add(item);
    }

    public List<LaundryItem> getItems() {
        return new ArrayList<>(items);
    }

    @Override
    public String toString() {
        return "Order ID: " + orderId
                + "\nCustomer: " + customer.getName()
                + "\nService: " + service.getServiceName()
                + "\nOrder Date: " + orderDate
                + "\nExpected Completion: " + expectedCompletionDate
                + "\nWeight: " + weight + " kg"
                + "\nTotal: " + totalAmount
                + "\nStatus: " + status
                + "\nNumber of Items: " + items.size();
    }
}