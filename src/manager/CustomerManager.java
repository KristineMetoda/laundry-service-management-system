package manager;

import model.Customer;
import java.util.ArrayList;
import java.util.List;

public class CustomerManager {

    private final List<Customer> customers = new ArrayList<>();
    private int nextCustomerId = 1;

    public Customer createCustomer(
            String name, String phoneNumber, String address) {

        Customer customer = new Customer(
                nextCustomerId, name, phoneNumber, address);

        addCustomer(customer);
        nextCustomerId++;

        return customer;
    }

    public void addCustomer(Customer customer) {

        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer cannot be null.");
        }

        if (findCustomerById(customer.getCustomerId()) != null) {
            throw new IllegalArgumentException(
                    "Customer ID already exists.");
        }

        customers.add(customer);

        if (customer.getCustomerId() >= nextCustomerId) {
            nextCustomerId = customer.getCustomerId() + 1;
        }
    }

    public List<Customer> getAllCustomers() {
        return new ArrayList<>(customers);
    }

    public Customer findCustomerById(int customerId) {

        for (Customer customer : customers) {
            if (customer.getCustomerId() == customerId) {
                return customer;
            }
        }

        return null;
    }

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

    public List<Customer> searchCustomers(String keyword) {

        List<Customer> results = new ArrayList<>();

        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllCustomers();
        }

        String search = keyword.trim().toLowerCase();

        for (Customer customer : customers) {

            if (String.valueOf(customer.getCustomerId()).contains(search)
                    || customer.getName().toLowerCase().contains(search)
                    || customer.getPhoneNumber().toLowerCase().contains(search)
                    || customer.getAddress().toLowerCase().contains(search)) {

                results.add(customer);
            }
        }

        return results;
    }

    public boolean updateCustomer(
            int customerId,
            String name,
            String phoneNumber,
            String address) {

        Customer customer = findCustomerById(customerId);

        if (customer == null) {
            return false;
        }

        // Validate all fields before changing the original record.
        Customer validatedCustomer = new Customer(
                customerId, name, phoneNumber, address);

        customer.setName(validatedCustomer.getName());
        customer.setPhoneNumber(validatedCustomer.getPhoneNumber());
        customer.setAddress(validatedCustomer.getAddress());

        return true;
    }

    public boolean deleteCustomer(int customerId) {

        Customer customer = findCustomerById(customerId);

        if (customer == null) {
            return false;
        }

        customers.remove(customer);
        return true;
    }

    public boolean deleteCustomer(
            int customerId, OrderManager orderManager) {

        if (orderManager == null) {
            throw new IllegalArgumentException(
                    "Order manager cannot be null.");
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

    public List<Customer> clearCustomerSearch() {
        return getAllCustomers();
    }
}