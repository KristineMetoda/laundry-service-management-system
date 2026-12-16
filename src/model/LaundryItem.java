package model;

public class LaundryItem {

    private boolean locked;
    private String itemDescription;
    private int quantity;
    private double weight;
    private LaundryService service;

    // Saved pricing information
    private double savedRate;
    private LaundryService.PricingType savedPricingType;

    public LaundryItem(String itemDescription, int quantity,
                       double weight, LaundryService service) {

        setService(service);
        setItemDescription(itemDescription);
        setQuantity(quantity);
        setWeight(weight);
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

    public double getSavedRate() {
        return savedRate;
    }

    public LaundryService.PricingType getSavedPricingType() {
        return savedPricingType;
    }

    public void setItemDescription(String itemDescription) {
        if (locked) throw new IllegalStateException("Recorded item cannot be changed.");
        if (itemDescription == null || itemDescription.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Item description is required."
            );
        }

        this.itemDescription = itemDescription.trim();
    }

    public void setQuantity(int quantity) {
        if (locked) throw new IllegalStateException("Recorded item cannot be changed.");
        if (quantity < 0 || (savedPricingType == LaundryService.PricingType.PER_ITEM && quantity == 0)) {
            throw new IllegalArgumentException(
                "Quantity must be greater than zero."
            );
        }

        this.quantity = quantity;
    }

    public void setWeight(double weight) {
        if (locked) throw new IllegalStateException("Recorded item cannot be changed.");
        if (!Double.isFinite(weight) || weight < 0 || (savedPricingType == LaundryService.PricingType.PER_KILO && weight == 0)) {
            throw new IllegalArgumentException(
                "Weight must be greater than zero."
            );
        }

        this.weight = weight;
    }

    public void setService(LaundryService service) {
        if (locked) throw new IllegalStateException("Recorded item cannot be changed.");
        if (service == null) {
            throw new IllegalArgumentException(
                "Laundry service is required."
            );
        }

        if (!service.isActive()) {
            throw new IllegalArgumentException(
                "Cannot use an inactive laundry service."
            );
        }

        if (this.service != null && ((service.getPricingType() == LaundryService.PricingType.PER_KILO && weight <= 0) || (service.getPricingType() == LaundryService.PricingType.PER_ITEM && quantity <= 0))) {
            throw new IllegalArgumentException("Required measurement is missing.");
        }
        this.service = service;

        // Preserve the rate when the item is created or its service changes.
        this.savedRate = service.getRate();
        this.savedPricingType = service.getPricingType();
    }

    public void lock() { locked = true; }

    // Automatically calculate this item's charge.
    public double calculateCharge() {

        return validateCharge(java.math.BigDecimal.valueOf(savedRate).multiply(java.math.BigDecimal.valueOf(savedPricingType == LaundryService.PricingType.PER_KILO ? weight : quantity)));
    }

    // KEEP CHARGES WITHIN A CENT-PRECISE DOUBLE RANGE
    static double validateCharge(java.math.BigDecimal Charge) {
        Charge = Charge.setScale(2, java.math.RoundingMode.HALF_UP);
        if (Charge.signum() <= 0 || Charge.compareTo(new java.math.BigDecimal("1000000000000.00")) > 0)
            throw new IllegalArgumentException("Charge must be positive and at most 1 trillion pesos.");
        return Charge.doubleValue();
    }

    @Override
    public String toString() {
        return "Item: " + itemDescription
                + "\nQuantity: " + quantity
                + "\nWeight: " + weight + " kg"
                + "\nService: " + service.getServiceName()
                + "\nPricing Type: " + savedPricingType
                + "\nSaved Rate: ₱" + savedRate
                + "\nItem Charge: ₱" + calculateCharge();
    }
}