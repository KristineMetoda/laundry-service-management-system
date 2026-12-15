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
                nextServiceId, name, rate, description, category);

        services.add(service);
        nextServiceId++;

        return service;
    }

    // Add service with pricing type
    public LaundryService addService(
            String name,
            double rate,
            String description,
            LaundryService.Category category,
            LaundryService.PricingType pricingType) {

        LaundryService service = new LaundryService(
                nextServiceId, name, rate, description,
                category, pricingType);

        services.add(service);
        nextServiceId++;

        return service;
    }

    // View all services
    public List<LaundryService> getAllServices() {
        return new ArrayList<>(services);
    }

    // View active services
    public List<LaundryService> getAvailableServices() {

        List<LaundryService> available = new ArrayList<>();

        for (LaundryService service : services) {
            if (service.isActive()) {
                available.add(service);
            }
        }

        return available;
    }

    // Search by service ID
    public LaundryService findServiceById(int serviceId) {

        for (LaundryService service : services) {
            if (service.getServiceId() == serviceId) {
                return service;
            }
        }

        return null;
    }

    // Search services by ID, name, category, or description
    public List<LaundryService> searchServices(String keyword) {

        List<LaundryService> results = new ArrayList<>();

        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllServices();
        }

        String search = keyword.trim().toLowerCase();

        for (LaundryService service : services) {

            if (String.valueOf(service.getServiceId()).contains(search)
                    || service.getServiceName().toLowerCase().contains(search)
                    || service.getCategory().name().toLowerCase().contains(search)
                    || service.getDescription().toLowerCase().contains(search)) {

                results.add(service);
            }
        }

        return results;
    }

    // Filter active or inactive services
    public List<LaundryService> filterServicesByStatus(boolean active) {

        List<LaundryService> results = new ArrayList<>();

        for (LaundryService service : services) {
            if (service.isActive() == active) {
                results.add(service);
            }
        }

        return results;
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

        return updateService(serviceId, name, rate, description, category,
                service.getPricingType());
    }

    // Update all service details after validating every field.
    public boolean updateService(int serviceId, String name, double rate,
            String description, LaundryService.Category category,
            LaundryService.PricingType pricingType) {
        LaundryService service = findServiceById(serviceId);
        if (service == null) return false;
        LaundryService validation = new LaundryService(serviceId, name, rate,
                description, category, pricingType);
        service.setServiceName(validation.getServiceName());
        service.setRate(validation.getRate());
        service.setDescription(validation.getDescription());
        service.setCategory(validation.getCategory());
        service.setPricingType(validation.getPricingType());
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

    // Activate service
    public boolean activateService(int serviceId) {

        LaundryService service = findServiceById(serviceId);

        if (service == null) {
            return false;
        }

        service.setActive(true);
        return true;
    }

    // Soft deletion preserves service references in historical orders.
    public boolean deleteService(int serviceId) {
        return deactivateService(serviceId);
    }

    // Clear search
    public List<LaundryService> clearServiceSearch() {
        return getAllServices();
    }
}