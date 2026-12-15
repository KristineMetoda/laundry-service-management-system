package model;

public class LaundryService {

    public enum Category {
        WASHING,
        DRYING,
        IRONING,
        FOLDING,
        WASH_AND_DRY,
        OTHER
    }

    private final int serviceId;
    private String serviceName;
    private double pricePerKilo;
    private String description;
    private Category category;
    private boolean active;

    public LaundryService(int serviceId, String serviceName,
                          double pricePerKilo, String description) {
        this(serviceId, serviceName, pricePerKilo,
             description, Category.OTHER);
    }

    public LaundryService(int serviceId, String serviceName,
                          double pricePerKilo, String description,
                          Category category) {

        if (serviceId <= 0) {
            throw new IllegalArgumentException("Invalid service ID.");
        }

        this.serviceId = serviceId;
        setServiceName(serviceName);
        setPricePerKilo(pricePerKilo);
        setDescription(description);
        setCategory(category);
        this.active = true;
    }

    public int getServiceId() {
        return serviceId;
    }

    public String getServiceName() {
        return serviceName;
    }

    public double getPricePerKilo() {
        return pricePerKilo;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public boolean isActive() {
        return active;
    }

    public void setServiceName(String serviceName) {
        if (serviceName == null || serviceName.trim().isEmpty()) {
            throw new IllegalArgumentException("Service name is required.");
        }
        this.serviceName = serviceName.trim();
    }

    public void setPricePerKilo(double pricePerKilo) {
        if (!Double.isFinite(pricePerKilo) || pricePerKilo < 0) {
            throw new IllegalArgumentException("Invalid service rate.");
        }
        this.pricePerKilo = pricePerKilo;
    }

    public void setDescription(String description) {
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description is required.");
        }
        this.description = description.trim();
    }

    public void setCategory(Category category) {
        if (category == null) {
            throw new IllegalArgumentException("Category is required.");
        }
        this.category = category;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return "Service ID: " + serviceId
                + "\nService Name: " + serviceName
                + "\nCategory: " + category
                + "\nRate: ₱" + pricePerKilo + " per kilo"
                + "\nDescription: " + description
                + "\nStatus: " + (active ? "Active" : "Inactive");
    }
}