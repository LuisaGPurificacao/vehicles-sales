package com.vehiclesales.infrastructure.bootstrap;

import com.vehiclesales.domain.model.Sale;
import com.vehiclesales.domain.model.User;
import com.vehiclesales.domain.model.Vehicle;
import com.vehiclesales.domain.repository.SaleRepository;
import com.vehiclesales.domain.repository.UserRepository;
import com.vehiclesales.domain.repository.VehicleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
@Profile("dev")
public class BootstrapData implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(BootstrapData.class);

    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final SaleRepository saleRepository;
    private final PasswordEncoder passwordEncoder;

    public BootstrapData(UserRepository userRepository, VehicleRepository vehicleRepository,
            SaleRepository saleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.vehicleRepository = vehicleRepository;
        this.saleRepository = saleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.findByEmail("admin@example.com").isPresent()) {
            log.info("Bootstrap data already loaded.");
            return;
        }

        log.info("Loading bootstrap data...");

        User admin = User.builder()
                .name("Admin User")
                .email("admin@example.com")
                .password(passwordEncoder.encode("admin123"))
                .role(User.Role.ADMIN)
                .build();

        User buyer = User.builder()
                .name("Buyer User")
                .email("buyer@example.com")
                .password(passwordEncoder.encode("buyer123"))
                .role(User.Role.USER)
                .build();

        userRepository.save(admin);
        buyer = userRepository.save(buyer);

        List<Vehicle> vehicles = List.of(
                createVehicle("Toyota", "Corolla", 2022, new BigDecimal("120000"), Vehicle.Status.AVAILABLE),
                createVehicle("Honda", "Civic", 2021, new BigDecimal("115000"), Vehicle.Status.AVAILABLE),
                createVehicle("Ford", "Mustang", 2020, new BigDecimal("250000"), Vehicle.Status.AVAILABLE),
                createVehicle("Chevrolet", "Onix", 2023, new BigDecimal("85000"), Vehicle.Status.AVAILABLE),
                createVehicle("BMW", "320i", 2019, new BigDecimal("180000"), Vehicle.Status.AVAILABLE),
                createVehicle("Audi", "A4", 2022, new BigDecimal("200000"), Vehicle.Status.SOLD),
                createVehicle("Mercedes", "C180", 2021, new BigDecimal("190000"), Vehicle.Status.SOLD),
                createVehicle("Volkswagen", "Golf", 2020, new BigDecimal("95000"), Vehicle.Status.AVAILABLE),
                createVehicle("Jeep", "Compass", 2022, new BigDecimal("140000"), Vehicle.Status.AVAILABLE),
                createVehicle("Fiat", "Toro", 2023, new BigDecimal("130000"), Vehicle.Status.AVAILABLE));

        for (Vehicle v : vehicles) {
            vehicleRepository.save(v);
        }

        List<Vehicle> soldVehicles = vehicleRepository.findAll().stream()
                .filter(v -> v.getStatus() == Vehicle.Status.SOLD)
                .toList();

        if (soldVehicles.size() >= 2) {
            createSale(buyer, soldVehicles.get(0));
            createSale(buyer, soldVehicles.get(1));
        }

        log.info("Bootstrap data loaded successfully.");
    }

    private Vehicle createVehicle(String brand, String model, int year, BigDecimal price, Vehicle.Status status) {
        return Vehicle.builder()
                .brand(brand)
                .model(model)
                .year(year)
                .price(price)
                .status(status)
                .build();
    }

    private void createSale(User buyer, Vehicle vehicle) {
        Sale sale = Sale.builder()
                .buyer(buyer)
                .vehicle(vehicle)
                .value(vehicle.getPrice())
                .date(LocalDateTime.now().minusDays(1))
                .status(Sale.Status.CONFIRMED)
                .build();
        saleRepository.save(sale);
    }
}
