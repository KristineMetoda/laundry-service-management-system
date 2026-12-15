package manager;

import model.Customer;
import java.util.ArrayList;
import java.util.List;

public class CustomerManager {

    private final List<Customer> customers = new ArrayList<>();

    private int nextCustomerId = 1;

    // Register customer with automatic ID
    public Customer createCustomer(
            String name,
            String phoneNumber,
            String address) {

        Customer customer = new Customer(
            nextCustomerId,
            name,
            phoneNumber,
            address
        );

        addCustomer(customer);
        nextCustomerId++;

        return customer;
    }

    // Add customer
    public void addCustomer(Customer customer) {

        if (customer == null) {
            throw new IllegalArgumentException(
                "Customer cannot be null."
            );
        }

        if (findCustomerById(customer.getCustomerId()) != null) {
            throw new IllegalArgumentException(
                "Customer ID already exists."
            );
        }

        customers.add(customer);

        if (customer.getCustomerId() >= nextCustomerId) {
            nextCustomerId = customer.getCustomerId() + 1;
        }
    }

    // View all customers
    public List<Customer> getAllCustomers() {
        return new ArrayList<>(customers);
    }

    // Search customer by ID
    public Customer findCustomerById(int customerId) {

        for (Customer customer : customers) {
            if (customer.getCustomerId() == customerId) {
                return customer;
            }
        }

        return null;
    }

    // Search customer by name
    public Customer searchCustomerByName(String name) {

        if (name == null || name.trim().isEmpty()) {
            return null;
        }

        for (Customer customer : customers) {
            if (customer.getName().equalsIgnoreCase(name.trim())) {
                return customer;
            }
        }

        return null;
    }

    // Update customer
    public boolean updateCustomer(
            int customerId,
            String name,
            String phoneNumber,
            String address) {

        Customer customer = findCustomerById(customerId);

        if (customer == null) {
            return false;
        }

        customer.setName(name);
        customer.setPhoneNumber(phoneNumber);
        customer.setAddress(address);

        return true;
    }

    // Delete customer without order checking
    public boolean deleteCustomer(int customerId) {

        Customer customer = findCustomerById(customerId);

        if (customer == null) {
            return false;
        }

        customers.remove(customer);
        return true;
    }

    // Delete customer with order protection
    public boolean deleteCustomer(
            int customerId,
            OrderManager orderManager) {

        if (orderManager == null) {
            throw new IllegalArgumentException(
                "Order manager cannot be null."
            );
        }

        Customer customer = findCustomerById(customerId);

        if (customer == null) {
            return false;
        }

        if (orderManager.hasOrdersForCustomer(customerId)) {
            return false;
        }

        customers.remove(customer);
        return true;
    }
}