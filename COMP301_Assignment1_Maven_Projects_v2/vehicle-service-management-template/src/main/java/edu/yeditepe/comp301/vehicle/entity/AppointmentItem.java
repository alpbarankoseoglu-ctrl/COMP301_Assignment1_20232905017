package edu.yeditepe.comp301.vehicle.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.math.*;

@Entity
public class AppointmentItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank
    private String description;

    @NotNull
    @Positive
    private Long partId;

    @NotNull
    @Positive
    private Integer quantity;
    @Column(precision = 12, scale = 2)
    private BigDecimal unitPrice;
    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "appointment_id")
    private ServiceAppointment appointment;
    protected AppointmentItem() {
    }
    public AppointmentItem(String d, Long p, Integer q, BigDecimal u) {
        description = d;
        partId = p;
        quantity = q;
        unitPrice = u;
    }
    void setAppointment(ServiceAppointment a) {
        appointment = a;
    }
    public Long getId() {
        return id;
    }
    public String getDescription() {
        return description;
    }
    public Long getPartId() {
        return partId;
    }
    public Integer getQuantity() {
        return quantity;
    }
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }
}