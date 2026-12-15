package model;

public class LaundryItem {

    private String itemDescription;
    private int quantity;
    private double weight;
    private LaundryService service;

    public LaundryItem(String itemDescription, int quantity,
                       double weight, LaundryService service) {

        setItemDescription(itemDescription);
        setQuantity(quantity);
        setWeight(weight);

        if (service == null) {
            throw new IllegalArgumentException("Laundry service is required.");
        }

        this.service = service;
    }

    public String getItemDescription() {
        return itemDescription;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getWeight() {
        return weight;
    }

    public LaundryService getService() {
        return service;
    }

    public void setItemDescription(String itemDescription) {
        if (itemDescription == null || itemDescription.trim().isEmpty()) {
            throw new IllegalArgumentException("Item description is required.");
        }
        this.itemDescription = itemDescription.trim();
    }

    public void setQuantity(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        this.quantity = quantity;
    }

    public void setWeight(double weight) {
        if (!Double.isFinite(weight) || weight <= 0) {
            throw new IllegalArgumentException("Weight must be greater than zero.");
        }
        this.weight = weight;
    }

    public void setService(LaundryService service) {
        if (service == null) {
            throw new IllegalArgumentException("Laundry service is required.");
        }
        this.service = service;
    }

    @Override
    public String toString() {
        return "Item: " + itemDescription
                + "\nQuantity: " + quantity
                + "\nWeight: " + weight + " kg"
                + "\nService: " + service.getServiceName();
    }
}