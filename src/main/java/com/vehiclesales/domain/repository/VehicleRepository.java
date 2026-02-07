package com.vehiclesales.domain.repository;

import com.vehiclesales.domain.model.Vehicle;
import java.util.List;
import java.util.Optional;

public interface VehicleRepository {
    Vehicle save(Vehicle vehicle);
    Optional<Vehicle> findById(Long id);
    List<Vehicle> findAll();
    List<Vehicle> search(String brand, Integer year, java.math.BigDecimal minPrice, java.math.BigDecimal maxPrice);
    void deleteById(Long id);
}
