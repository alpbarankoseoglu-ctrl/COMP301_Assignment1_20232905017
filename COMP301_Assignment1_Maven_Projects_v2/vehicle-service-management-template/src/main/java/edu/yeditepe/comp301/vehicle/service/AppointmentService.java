
package edu.yeditepe.comp301.vehicle.service;

import edu.yeditepe.comp301.vehicle.client.PartsInventoryClient;
import edu.yeditepe.comp301.vehicle.dto.AppointmentRequest;
import edu.yeditepe.comp301.vehicle.entity.*;
import edu.yeditepe.comp301.vehicle.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
@Transactional
public class AppointmentService {

    private final CustomerRepository customers;
    private final VehicleRepository vehicles;
    private final ServiceAppointmentRepository appointments;
    private final PartsInventoryClient inventory;

    public AppointmentService(
            CustomerRepository c,
            VehicleRepository v,
            ServiceAppointmentRepository a,
            PartsInventoryClient i) {

        customers = c;
        vehicles = v;
        appointments = a;
        inventory = i;
    }

    public ServiceAppointment createAppointment(
            AppointmentRequest r) {

        Customer customer = customers.findById(r.customerId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer not found"));

        Vehicle vehicle = vehicles.findById(r.vehicleId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Vehicle not found"));

        if (!vehicle.getCustomer().getId()
                .equals(customer.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Vehicle does not belong to customer");
        }

        ServiceAppointment appointment =
                new ServiceAppointment(
                        r.appointmentDate(),
                        "PENDING",
                        customer,
                        vehicle);

        BigDecimal total = BigDecimal.ZERO;

        Map<Long, Integer> quantities = new HashMap<>();

        for (AppointmentRequest.ItemRequest item : r.items()) {
            quantities.merge(
                    item.partId(),
                    item.quantity(),
                    Math::addExact);
        }

        for (AppointmentRequest.ItemRequest item : r.items()) {

            var part = inventory.getPart(item.partId());

            var availability = inventory.checkAvailability(
                    item.partId(),
                    quantities.get(item.partId()));

            if (part == null || availability == null) {
                throw new ResponseStatusException(
                        HttpStatus.SERVICE_UNAVAILABLE,
                        "Invalid inventory response");
            }

            if (!availability.available()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Insufficient stock for part: "
                                + item.partId());
            }

            BigDecimal unitPrice = part.unitPrice();

            BigDecimal subtotal = unitPrice.multiply(
                    BigDecimal.valueOf(item.quantity()));

            total = total.add(subtotal);

            AppointmentItem appointmentItem =
                    new AppointmentItem(
                            item.description(),
                            item.partId(),
                            item.quantity(),
                            unitPrice);

            appointment.addItem(appointmentItem);
        }

        appointment.setEstimatedTotal(total);

        return appointments.save(appointment);
    }

    @Transactional(readOnly = true)
    public ServiceAppointment getAppointment(Long id) {

        ServiceAppointment appointment =
                appointments.findById(id)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Appointment not found"));

        appointment.getItems().size();

        return appointment;
    }

    @Transactional(readOnly = true)
    public List<ServiceAppointment> byCustomer(Long id) {

        return loadItems(
                appointments.findByCustomerIdJpql(id));
    }

    @Transactional(readOnly = true)
    public List<ServiceAppointment> byVehicle(Long id) {

        return loadItems(
                appointments.findByVehicleOrdered(id));
    }

    @Transactional(readOnly = true)
    public BigDecimal totalForCustomer(Long id) {

        BigDecimal total = appointments.totalByCustomer(id);

        return total == null ? BigDecimal.ZERO : total;
    }

    @Transactional(readOnly = true)
    public List<ServiceAppointment> byStatusAndDate(
            String status, LocalDate afterDate) {

        return loadItems(
                appointments.findByStatusAndDateAfter(
                        status, afterDate));
    }

    private List<ServiceAppointment> loadItems(
            List<ServiceAppointment> results) {

        results.forEach(a -> a.getItems().size());

        return results;
    }
}
