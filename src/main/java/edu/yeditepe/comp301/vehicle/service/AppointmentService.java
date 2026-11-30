package edu.yeditepe.comp301.vehicle.service;

import edu.yeditepe.comp301.vehicle.client.PartsInventoryClient;
import edu.yeditepe.comp301.vehicle.dto.AppointmentRequest;
import edu.yeditepe.comp301.vehicle.entity.AppointmentItem;
import edu.yeditepe.comp301.vehicle.entity.Customer;
import edu.yeditepe.comp301.vehicle.entity.ServiceAppointment;
import edu.yeditepe.comp301.vehicle.entity.Vehicle;
import edu.yeditepe.comp301.vehicle.repository.CustomerRepository;
import edu.yeditepe.comp301.vehicle.repository.ServiceAppointmentRepository;
import edu.yeditepe.comp301.vehicle.repository.VehicleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AppointmentService {

    private final CustomerRepository customers;
    private final VehicleRepository vehicles;
    private final ServiceAppointmentRepository appointments;
    private final PartsInventoryClient inventory;

    public AppointmentService(CustomerRepository c, VehicleRepository v, ServiceAppointmentRepository a, PartsInventoryClient i) {
        customers = c;
        vehicles = v;
        appointments = a;
        inventory = i;
    }

    @Transactional
    public ServiceAppointment createAppointment(AppointmentRequest request) {
        Customer customer = customers.findById(request.customerId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + request.customerId()));

        Vehicle vehicle = vehicles.findById(request.vehicleId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehicle not found: " + request.vehicleId()));

        if (!vehicle.getCustomer().getId().equals(customer.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selected vehicle does not belong to the specified customer");
        }

        ServiceAppointment appointment = new ServiceAppointment(
                request.appointmentDate(),
                "SCHEDULED",
                customer,
                vehicle
        );

        BigDecimal total = BigDecimal.ZERO;

        for (AppointmentRequest.ItemRequest itemReq : request.items()) {
            PartsInventoryClient.PartResponse part = inventory.getPart(itemReq.partId());
            PartsInventoryClient.AvailabilityResponse availability = inventory.checkAvailability(itemReq.partId(), itemReq.quantity());

            if (availability == null || !availability.available()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Insufficient stock for partId: " + itemReq.partId());
            }

            BigDecimal unitPrice = part.unitPrice();
            BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(itemReq.quantity()));
            total = total.add(subtotal);

            AppointmentItem item = new AppointmentItem(
                    itemReq.description(),
                    itemReq.partId(),
                    itemReq.quantity(),
                    unitPrice
            );
            appointment.addItem(item);
        }

        appointment.setEstimatedTotal(total);
        return appointments.save(appointment);
    }

    public ServiceAppointment getAppointment(Long id) {
        return appointments.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found: " + id));
    }

    public List<ServiceAppointment> byCustomer(Long id) {
        if (!customers.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + id);
        }
        return appointments.findByCustomerIdJpql(id);
    }

    public List<ServiceAppointment> byVehicle(Long id) {
        if (!vehicles.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Vehicle not found: " + id);
        }
        return appointments.findByVehicleOrdered(id);
    }

    public BigDecimal totalForCustomer(Long id) {
        if (!customers.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: " + id);
        }
        return appointments.totalByCustomer(id);
    }
}