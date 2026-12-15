package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LaundryOrder {

    private final int orderId;
    private final Customer customer;
    private final LaundryService service;
    private final double weight;

    // Preserve original service pricing
    private final double savedRate;
    private final LaundryService.PricingType savedPricingType;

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

        this.savedRate = service.getRate();
        this.savedPricingType = service.getPricingType();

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

    public double getSavedRate() {
        return savedRate;
    }

    public LaundryService.PricingType getSavedPricingType() {
        return savedPricingType;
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

    // Calculate the complete order charge
    public double getTotalAmount() {

        double total = 0;

        if (items.isEmpty()) {

            // Backward compatibility for orders without item details
            if (savedPricingType == LaundryService.PricingType.PER_KILO) {
                total = weight * savedRate;
            }

        } else {

            // Calculate using all recorded laundry items
            for (LaundryItem item : items) {
                total += item.calculateCharge();
            }
        }

        return Math.round(total * 100.0) / 100.0;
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

        StringBuilder details = new StringBuilder();

        details.append("Order ID: ").append(orderId)
                .append("\nCustomer: ").append(customer.getName())
                .append("\nService: ").append(service.getServiceName())
                .append("\nOrder Date: ").append(orderDate)
                .append("\nExpected Completion: ")
                .append(expectedCompletionDate)
                .append("\nWeight: ").append(weight).append(" kg");

        details.append("\n\nLAUNDRY ITEMS:");

        if (items.isEmpty()) {
            details.append("\nNo items recorded.");
        } else {
            for (LaundryItem item : items) {
                details.append("\n\n")
                        .append(item.toString());
            }
        }

        details.append("\n\nTotal: ₱").append(getTotalAmount())
                .append("\nStatus: ").append(status)
                .append("\nNumber of Items: ").append(items.size());

        return details.toString();
    }
}