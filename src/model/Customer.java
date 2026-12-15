package model;

public class Customer {

    private final int customerId;
    private String name;
    private String phoneNumber;
    private String address;

    public Customer(int customerId, String name,
                    String phoneNumber, String address) {

        if (customerId <= 0) {
            throw new IllegalArgumentException(
                "Customer ID must be positive."
            );
        }

        this.customerId = customerId;
        setName(name);
        setPhoneNumber(phoneNumber);
        setAddress(address);
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getAddress() {
        return address;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Customer name cannot be empty."
            );
        }

        this.name = name.trim();
    }

    public void setPhoneNumber(String phoneNumber) {
        if (phoneNumber == null ||
            phoneNumber.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Phone number cannot be empty."
            );
        }

        String cleaned = phoneNumber.trim();

        if (!cleaned.matches("[0-9+()\\- ]+") ||
            cleaned.replaceAll("[^0-9]", "").length() < 7) {
            throw new IllegalArgumentException(
                "Invalid phone number."
            );
        }

        this.phoneNumber = cleaned;
    }

    public void setAddress(String address) {
        if (address == null || address.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Address cannot be empty."
            );
        }

        this.address = address.trim();
    }

    @Override
    public String toString() {
        return "Customer ID: " + customerId
                + "\nName: " + name
                + "\nPhone: " + phoneNumber
                + "\nAddress: " + address;
    }
}