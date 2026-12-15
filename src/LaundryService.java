package model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class LaundryService {

    public enum Unit {
        PER_KILOGRAM,
        PER_ITEM
    }

    private final String serviceId;
    private String serviceName;
    private BigDecimal rate;
    private final Unit unit;

    public LaundryService(String serviceId, String serviceName,
                          BigDecimal rate, Unit unit) {

        if (serviceId == null || serviceId.trim().isEmpty()) {
            throw new IllegalArgumentException("Service ID is required.");
        }

        if (unit == null) {
            throw new IllegalArgumentException("Unit is required.");
        }

        this.serviceId = serviceId.trim();
        this.unit = unit;

        setServiceName(serviceName);
        setRate(rate);
    }

    public String getServiceId() {
        return serviceId;
    }

    public String getServiceName() {
        return serviceName;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public Unit getUnit() {
        return unit;
    }

    public void setServiceName(String serviceName) {
        if (serviceName == null || serviceName.trim().isEmpty()) {
            throw new IllegalArgumentException("Service name is required.");
        }

        this.serviceName = serviceName.trim();
    }

    public void setRate(BigDecimal rate) {
        if (rate == null || rate.signum() <= 0) {
            throw new IllegalArgumentException("Rate must be greater than zero.");
        }

        this.rate = rate.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateCharge(BigDecimal quantity) {
        if (quantity == null || quantity.signum() <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }

        if (unit == Unit.PER_ITEM &&
                quantity.stripTrailingZeros().scale() > 0) {
            throw new IllegalArgumentException("Item quantity must be a whole number.");
        }

        return rate.multiply(quantity).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String toString() {
        return serviceName + " - PHP " + rate;
    }
}