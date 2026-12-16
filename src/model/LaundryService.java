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

    public enum PricingType {
        PER_KILO,
        PER_ITEM
    }

    private int serviceId;
    private String serviceName;
    private double rate;
    private String description;
    private Category category;
    private PricingType pricingType;
    private boolean active;

    // Original constructor for compatibility
    public LaundryService(int serviceId, String serviceName,
                          double pricePerKilo, String description,
                          Category category) {

        this(serviceId, serviceName, pricePerKilo,
             description, category, PricingType.PER_KILO);
    }

    // Constructor with pricing type
    public LaundryService(int serviceId, String serviceName,
                          double rate, String description,
                          Category category, PricingType pricingType) {

        setServiceId(serviceId);
        setServiceName(serviceName);
        setRate(rate);
        setDescription(description);
        setCategory(category);
        setPricingType(pricingType);

        this.active = true;
    }

    public int getServiceId() {
        return serviceId;
    }

    public String getServiceName() {
        return serviceName;
    }

    public double getPricePerKilo() {
        return rate;
    }

    public double getRate() {
        return rate;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public PricingType getPricingType() {
        return pricingType;
    }

    public boolean isActive() {
        return active;
    }

    public void setServiceId(int serviceId) {
        if (serviceId <= 0) {
            throw new IllegalArgumentException(
                "Invalid service ID."
            );
        }
        if (this.serviceId != 0 && this.serviceId != serviceId) throw new IllegalArgumentException("Service ID cannot be changed.");
        this.serviceId = serviceId;
    }

    public void setServiceName(String serviceName) {
        if (serviceName == null || serviceName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Service name is required."
            );
        }
        this.serviceName = serviceName.trim();
    }

    public void setRate(double rate) {
        if (!Double.isFinite(rate) || rate <= 0) {
            throw new IllegalArgumentException(
                "Rate must be greater than zero."
            );
        }
        Payment.validateAmount(rate);
        this.rate = rate;
    }

    // Keeps compatibility with existing ServiceManager
    public void setPricePerKilo(double pricePerKilo) {
        setRate(pricePerKilo);
    }

    public void setDescription(String description) {
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Description is required."
            );
        }
        this.description = description.trim();
    }

    public void setCategory(Category category) {
        if (category == null) {
            throw new IllegalArgumentException(
                "Category is required."
            );
        }
        this.category = category;
    }

    public void setPricingType(PricingType pricingType) {
        if (pricingType == null) {
            throw new IllegalArgumentException(
                "Pricing type is required."
            );
        }
        this.pricingType = pricingType;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return "Service ID: " + serviceId
                + "\nService Name: " + serviceName
                + "\nCategory: " + category
                + "\nPricing Type: " + pricingType
                + "\nRate: ₱" + rate
                + "\nDescription: " + description
                + "\nStatus: " + (active ? "Active" : "Inactive");
    }
}