package manager;

import model.Customer;
import java.util.ArrayList;
import java.util.List;

public class CustomerManager {

    private List<Customer> customers = new ArrayList<>();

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

    public boolean updateCustomer(int customerId,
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

    public boolean deleteCustomer(int customerId) {
        Customer customer = findCustomerById(customerId);

        if (customer == null) {
            return false;
        }

        customers.remove(customer);
        return true;
    }
}