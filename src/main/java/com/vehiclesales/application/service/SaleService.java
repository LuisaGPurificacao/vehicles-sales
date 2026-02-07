package com.vehiclesales.application.service;

import com.vehiclesales.domain.exception.DomainException;
import com.vehiclesales.domain.model.Sale;
import com.vehiclesales.domain.model.User;
import com.vehiclesales.domain.model.Vehicle;
import com.vehiclesales.domain.repository.SaleRepository;
import com.vehiclesales.domain.repository.UserRepository;
import com.vehiclesales.domain.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SaleService {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SaleService.class);

    private final SaleRepository saleRepository;
    private final VehicleRepository vehicleRepository;
    private final UserRepository userRepository;

    public SaleService(SaleRepository saleRepository, VehicleRepository vehicleRepository,
            UserRepository userRepository) {
        this.saleRepository = saleRepository;
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Sale processSale(Long buyerId, Long vehicleId) {
        log.info("Processing sale. Buyer ID: {}, Vehicle ID: {}", buyerId, vehicleId);
        
        User buyer = userRepository.findById(buyerId)
                .orElseThrow(() -> new DomainException("Buyer not found"));

        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new DomainException("Vehicle not found"));

        if (!vehicle.isAvailable()) {
            log.warn("Sale failed. Vehicle {} is not available. Status: {}", vehicleId, vehicle.getStatus());
            throw new DomainException("Vehicle is not available for purchase");
        }

        vehicle.markAsSold();
        vehicleRepository.save(vehicle);

        Sale sale = Sale.builder()
                .buyer(buyer)
                .vehicle(vehicle)
                .value(vehicle.getPrice())
                .date(LocalDateTime.now())
                .status(Sale.Status.CONFIRMED)
                .build();

        Sale savedSale = saleRepository.save(sale);
        log.info("Sale processed successfully. Sale ID: {}", savedSale.getId());
        return savedSale;
    }

    public List<Sale> getHistory(Long userId, boolean isAdmin) {
        log.debug("Fetching sale history for user: {}, isAdmin: {}", userId, isAdmin);
        if (isAdmin) {
            return saleRepository.findAll();
        } else {
            return saleRepository.findByBuyerId(userId);
        }
    }

    public Sale getById(Long id) {
        return saleRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Sale not found: {}", id);
                    return new DomainException("Sale not found");
                });
    }
}
