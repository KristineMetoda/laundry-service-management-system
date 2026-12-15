package manager;

import model.Customer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CustomerManager {

    private final List<Customer> customers = new ArrayList<>();
    private int nextId = 1;

    public Customer addCustomer(String name, String contactNumber) {

        String customerId = String.format("C%03d", nextId);

        Customer customer = new Customer(customerId, name, contactNumber);

        customers.add(customer);
        nextId++;

        return customer;
    }

    public Customer findCustomer(String customerId) {
        if (customerId == null || customerId.trim().isEmpty()) {
            return null;
        }

        for (Customer customer : customers) {
            if (customer.getCustomerId().equalsIgnoreCase(customerId.trim())) {
                return customer;
            }
        }

        return null;
    }

    public List<Customer> getAllCustomers() {
        return new ArrayList<>(customers);
    }

    public boolean updateCustomer(String customerId,
                                  String name,
                                  String contactNumber) {

        Customer customer = findCustomer(customerId);

        if (customer == null) {
            return false;
        }

        customer.setName(name);
        customer.setContactNumber(contactNumber);

        return true;
    }

    public boolean deleteCustomer(String customerId,
                                  OrderManager orderManager) {

        if (customerId == null || customerId.trim().isEmpty()) {
            return false;
        }

        if (orderManager == null) {
            throw new IllegalArgumentException("Order manager is required.");
        }

        if (orderManager.hasOrdersForCustomer(customerId)) {
            throw new IllegalStateException("Customer has existing laundry orders.");
        }

        Customer customer = findCustomer(customerId);

        return customer != null && customers.remove(customer);
    }

    public List<Customer> searchCustomers(String keyword) {
        List<Customer> results = new ArrayList<>();

        if (keyword == null) {
            return results;
        }

        String search = keyword.trim().toLowerCase(Locale.ROOT);

        for (Customer customer : customers) {
            if (customer.getName().toLowerCase(Locale.ROOT).contains(search)
                    || customer.getCustomerId().toLowerCase(Locale.ROOT).contains(search)
                    || customer.getContactNumber().contains(search)) {
                results.add(customer);
            }
        }

        return results;
    }

    public int getCustomerCount() {
        return customers.size();
    }
}