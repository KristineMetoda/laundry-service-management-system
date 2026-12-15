package manager;

import model.LaundryService;
import java.util.ArrayList;
import java.util.List;

public class ServiceManager {

    private final List<LaundryService> services = new ArrayList<>();
    private int nextServiceId = 1;

    // Add new laundry service
    public LaundryService addService(
            String name,
            double rate,
            String description,
            LaundryService.Category category) {

        LaundryService service = new LaundryService(
                nextServiceId, name, rate, description, category
        );

        services.add(service);
        nextServiceId++;

        return service;
    }

    // View all services
    public List<LaundryService> getAllServices() {
        return new ArrayList<>(services);
    }

    // View active services only
    public List<LaundryService> getAvailableServices() {
        List<LaundryService> available = new ArrayList<>();

        for (LaundryService service : services) {
            if (service.isActive()) {
                available.add(service);
            }
        }

        return available;
    }

    // Search service by ID
    public LaundryService findServiceById(int serviceId) {
        for (LaundryService service : services) {
            if (service.getServiceId() == serviceId) {
                return service;
            }
        }
        return null;
    }

    // Update service
    public boolean updateService(
            int serviceId,
            String name,
            double rate,
            String description,
            LaundryService.Category category) {

        LaundryService service = findServiceById(serviceId);

        if (service == null) {
            return false;
        }

        // Validate all values before changing the service
        LaundryService validation = new LaundryService(
                serviceId, name, rate, description, category
        );

        service.setServiceName(validation.getServiceName());
        service.setPricePerKilo(validation.getPricePerKilo());
        service.setDescription(validation.getDescription());
        service.setCategory(validation.getCategory());

        return true;
    }

    // Deactivate service
    public boolean deactivateService(int serviceId) {
        LaundryService service = findServiceById(serviceId);

        if (service == null) {
            return false;
        }

        service.setActive(false);
        return true;
    }

    // Reactivate service
    public boolean activateService(int serviceId) {
        LaundryService service = findServiceById(serviceId);

        if (service == null) {
            return false;
        }

        service.setActive(true);
        return true;
    }

    // Delete service
    public boolean deleteService(int serviceId) {
        LaundryService service = findServiceById(serviceId);

        if (service == null) {
            return false;
        }

        return services.remove(service);
    }
}