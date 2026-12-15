package model;

public class Customer implements java.io.Serializable {

    private final String customerId;
    private String name;
    private String contactNumber;

    public Customer(String customerId, String name, String contactNumber) {
        if (customerId == null || customerId.trim().isEmpty()) {
            throw new IllegalArgumentException("Customer ID is required.");
        }

        this.customerId = customerId.trim();
        setName(name);
        setContactNumber(contactNumber);
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name is required.");
        }

        this.name = name.trim();
    }

    public void setContactNumber(String contactNumber) {
        if (contactNumber == null || contactNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Contact number is required.");
        }

        this.contactNumber = contactNumber.trim();
    }

    @Override
    public String toString() {
        return customerId + " - " + name;
    }
}