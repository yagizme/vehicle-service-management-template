package edu.yeditepe.comp301.vehicle.service;

import edu.yeditepe.comp301.vehicle.dto.CustomerRequest;
import edu.yeditepe.comp301.vehicle.dto.VehicleRequest;
import edu.yeditepe.comp301.vehicle.entity.Customer;
import edu.yeditepe.comp301.vehicle.entity.Vehicle;
import edu.yeditepe.comp301.vehicle.repository.CustomerRepository;
import edu.yeditepe.comp301.vehicle.repository.VehicleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class VehicleService {

    private final CustomerRepository customers;
    private final VehicleRepository vehicles;

    public VehicleService(CustomerRepository c, VehicleRepository v) {
        customers = c;
        vehicles = v;
    }

    public Customer registerCustomer(CustomerRequest r) {
        return customers.save(new Customer(r.fullName(), r.email(), r.phone()));
    }

    public Vehicle registerVehicle(Long id, VehicleRequest r) {
        Customer c = customers.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + id));
        return vehicles.save(new Vehicle(r.plateNumber(), r.brand(), r.model(), r.productionYear(), c));
    }

    public List<Vehicle> getCustomerVehicles(Long id) {
        if (!customers.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + id);
        }
        return vehicles.findByCustomerId(id);
    }
}