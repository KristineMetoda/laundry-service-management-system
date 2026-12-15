package model;

public class LaundryService {

    private int serviceId;
    private String serviceName;
    private double pricePerKilo;
    private String description;

    public LaundryService(int serviceId, String serviceName,
                          double pricePerKilo, String description) {
        this.serviceId = serviceId;
        this.serviceName = serviceName;
        this.pricePerKilo = pricePerKilo;
        this.description = description;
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

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public void setPricePerKilo(double pricePerKilo) {
        if (pricePerKilo < 0) {
            throw new IllegalArgumentException("Price cannot be negative.");
        }
        this.pricePerKilo = pricePerKilo;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return serviceName + " - ₱" + pricePerKilo
                + " per kilo (" + description + ")";
    }
}
