package com.vehiclesales.application.service;

import com.vehiclesales.domain.exception.DomainException;
import com.vehiclesales.domain.model.Vehicle;
import com.vehiclesales.domain.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class VehicleService {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(VehicleService.class);

    private final VehicleRepository vehicleRepository;

    public VehicleService(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    @Transactional
    public Vehicle create(Vehicle vehicle) {
        log.info("Creating vehicle: {} {}", vehicle.getBrand(), vehicle.getModel());
        vehicle.setStatus(Vehicle.Status.AVAILABLE);
        Vehicle saved = vehicleRepository.save(vehicle);
        log.info("Vehicle created with ID: {}", saved.getId());
        return saved;
    }

    @Transactional
    public Vehicle update(Long id, Vehicle vehicleDescriptor) {
        log.info("Updating vehicle ID: {}", id);
        Vehicle existing = vehicleRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Update failed. Vehicle not found: {}", id);
                    return new DomainException("Vehicle not found");
                });

        existing.setBrand(vehicleDescriptor.getBrand());
        existing.setModel(vehicleDescriptor.getModel());
        existing.setYear(vehicleDescriptor.getYear());
        existing.setPrice(vehicleDescriptor.getPrice());
        
        Vehicle updated = vehicleRepository.save(existing);
        log.info("Vehicle updated successfully: {}", id);
        return updated;
    }

    @Transactional
    public void delete(Long id) {
        log.info("Deleting vehicle ID: {}", id);
        if (!vehicleRepository.findById(id).isPresent()) {
            log.warn("Delete failed. Vehicle not found: {}", id);
            throw new DomainException("Vehicle not found");
        }
        vehicleRepository.deleteById(id);
        log.info("Vehicle deleted successfully: {}", id);
    }

    public Vehicle getById(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Vehicle not found: {}", id);
                    return new DomainException("Vehicle not found");
                });
    }

    public List<Vehicle> search(String brand, Integer year, BigDecimal minPrice, BigDecimal maxPrice) {
        log.debug("Searching vehicles - Brand: {}, Year: {}", brand, year);
        return vehicleRepository.search(brand, year, minPrice, maxPrice);
    }
}
