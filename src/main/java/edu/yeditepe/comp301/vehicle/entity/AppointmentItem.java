package edu.yeditepe.comp301.vehicle.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

@Entity
public class AppointmentItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String description;

    @NotNull
    private Long partId;

    @NotNull
    @Positive
    private Integer quantity;

    @NotNull
    @Column(precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "appointment_id", nullable = false)
    private ServiceAppointment appointment;

    protected AppointmentItem() {}

    public AppointmentItem(String description, Long partId, Integer quantity, BigDecimal unitPrice) {
        this.description = description;
        this.partId = partId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public void setAppointment(ServiceAppointment appointment) {
        this.appointment = appointment;
    }

    public Long getId() { return id; }
    public String getDescription() { return description; }
    public Long getPartId() { return partId; }
    public Integer getQuantity() { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public ServiceAppointment getAppointment() { return appointment; }
}