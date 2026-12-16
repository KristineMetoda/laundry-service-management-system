package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LaundryOrder {

    private final int orderId;
    private final Customer customer;
    private final LaundryService service;
    private final double weight;
    private boolean itemsLocked;
    private manager.OrderManager Owner;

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

        if (!service.isActive()) {
            throw new IllegalArgumentException(
                "Cannot create an order using an inactive service."
            );
        }

        if (!Double.isFinite(weight) || weight < 0 || (service.getPricingType() == LaundryService.PricingType.PER_KILO && weight == 0)) {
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
        return items.isEmpty() ? weight : items.stream().mapToDouble(LaundryItem::getWeight).sum();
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

    public double getTotalAmount() {

        java.math.BigDecimal total = java.math.BigDecimal.ZERO;

        if (items.isEmpty()) {

            if (savedPricingType == LaundryService.PricingType.PER_KILO) {
                total = java.math.BigDecimal.valueOf(weight).multiply(java.math.BigDecimal.valueOf(savedRate));
            }

        } else {

            for (LaundryItem item : items) {
                total = total.add(java.math.BigDecimal.valueOf(item.calculateCharge()));
            }
        }

        return LaundryItem.validateCharge(total);
    }

    public void setExpectedCompletionDate(LocalDate date) {

        if (date == null || date.isBefore(orderDate)) {
            throw new IllegalArgumentException(
                "Expected completion date cannot be before order date."
            );
        }

        if (Owner != null && !Owner.canModifyOrder(getOrderId())) throw new IllegalArgumentException("Order cannot be modified.");
        this.expectedCompletionDate = date;
    }

    public void bindManager(manager.OrderManager Manager) {
        if (Owner != null || Manager == null) throw new IllegalArgumentException("Order already managed or invalid manager.");
        Owner = Manager;
    }

    public void setStatus(String status) {
        if (Owner != null) throw new IllegalArgumentException("Use OrderManager to update status.");
        assignStatus(status);
    }

    public void setManagedStatus(manager.OrderManager Manager, String status) {
        if (Owner != Manager || Manager == null || !Manager.authorizesStatus(this, status)) throw new IllegalArgumentException("Unauthorized status change.");
        assignStatus(status);
    }

    private void assignStatus(String status) {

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

        if (itemsLocked) throw new IllegalStateException("Recorded order items cannot be changed.");
        items.add(item);
    }

    public void lockItems() {
        items.forEach(LaundryItem::lock);
        itemsLocked = true;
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
                .append("\nWeight: ").append(getWeight()).append(" kg");

        details.append("\n\nLAUNDRY ITEMS:");

        if (items.isEmpty()) {
            details.append("\nNo items recorded.");
        } else {
            for (LaundryItem item : items) {
                details.append("\n\n").append(item);
            }
        }

        details.append("\n\nTotal: ₱").append(getTotalAmount())
                .append("\nStatus: ").append(status)
                .append("\nNumber of Items: ").append(items.size());

        return details.toString();
    }
}