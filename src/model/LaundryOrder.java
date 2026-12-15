package model;

public class LaundryOrder {

    private int orderId;
    private Customer customer;
    private LaundryService service;
    private double weight;
    private double totalAmount;
    private String status;

    public LaundryOrder(int orderId, Customer customer,
                        LaundryService service, double weight) {

        if (customer == null || service == null) {
            throw new IllegalArgumentException(
                "Customer and service are required."
            );
        }

        if (weight <= 0) {
            throw new IllegalArgumentException(
                "Weight must be greater than zero."
            );
        }

        this.orderId = orderId;
        this.customer = customer;
        this.service = service;
        this.weight = weight;
        this.totalAmount = weight * service.getPricePerKilo();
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Status cannot be empty."
            );
        }
        this.status = status;
    }

    @Override
    public String toString() {
        return "Order ID: " + orderId
                + "\nCustomer: " + customer.getName()
                + "\nService: " + service.getServiceName()
                + "\nWeight: " + weight + " kg"
                + "\nTotal: ₱" + totalAmount
                + "\nStatus: " + status;
    }
}