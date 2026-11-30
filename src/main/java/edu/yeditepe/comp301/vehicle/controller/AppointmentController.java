package edu.yeditepe.comp301.vehicle.controller;

import edu.yeditepe.comp301.vehicle.dto.AppointmentRequest;
import edu.yeditepe.comp301.vehicle.entity.ServiceAppointment;
import edu.yeditepe.comp301.vehicle.service.AppointmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api")
public class AppointmentController {

    private final AppointmentService s;

    public AppointmentController(AppointmentService s) {
        this.s = s;
    }

    @PostMapping("/appointments")
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceAppointment create(@Valid @RequestBody AppointmentRequest request) {
        return s.createAppointment(request);
    }

    @GetMapping("/appointments/{id}")
    public ServiceAppointment getById(@PathVariable Long id) {
        return s.getAppointment(id);
    }

    @GetMapping("/customers/{id}/appointments")
    public List<ServiceAppointment> customer(@PathVariable Long id) {
        return s.byCustomer(id);
    }

    @GetMapping("/vehicles/{id}/appointments")
    public List<ServiceAppointment> vehicle(@PathVariable Long id) {
        return s.byVehicle(id);
    }

    @GetMapping("/customers/{id}/appointments/total")
    public BigDecimal total(@PathVariable Long id) {
        return s.totalForCustomer(id);
    }
}