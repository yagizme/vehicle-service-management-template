package edu.yeditepe.comp301.vehicle.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@NamedQueries({
        @NamedQuery(
                name = "ServiceAppointment.findByVehicleOrdered",
                query = "select a from ServiceAppointment a where a.vehicle.id=:vehicleId order by a.appointmentDate"
        ),
        @NamedQuery(
                name = "ServiceAppointment.totalByCustomer",
                query = "select coalesce(sum(a.estimatedTotal),0) from ServiceAppointment a where a.customer.id=:customerId"
        )
})
public class ServiceAppointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    private LocalDate appointmentDate;

    @NotBlank
    private String status;

    @Column(precision = 12, scale = 2)
    private BigDecimal estimatedTotal = BigDecimal.ZERO;

    @ManyToOne(optional = false)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(optional = false)
    @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;

    @OneToMany(mappedBy = "appointment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AppointmentItem> items = new ArrayList<>();

    protected ServiceAppointment() {}

    public ServiceAppointment(LocalDate d, String s, Customer c, Vehicle v) {
        appointmentDate = d;
        status = s;
        customer = c;
        vehicle = v;
    }

    public void addItem(AppointmentItem i) {
        items.add(i);
        i.setAppointment(this);
    }

    public void setEstimatedTotal(BigDecimal t) {
        estimatedTotal = t;
    }

    public Long getId() { return id; }
    public LocalDate getAppointmentDate() { return appointmentDate; }
    public String getStatus() { return status; }
    public BigDecimal getEstimatedTotal() { return estimatedTotal; }
    public Customer getCustomer() { return customer; }
    public Vehicle getVehicle() { return vehicle; }
    public List<AppointmentItem> getItems() { return items; }
}