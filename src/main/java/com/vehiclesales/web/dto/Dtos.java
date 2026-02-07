package com.vehiclesales.web.dto;

import com.vehiclesales.domain.model.Sale;
import com.vehiclesales.domain.model.User;
import com.vehiclesales.domain.model.Vehicle;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Dtos {

    // Auth
    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}
    public record LoginResponse(String token) {}

    // User
    public record UserRequest(
        @NotBlank String name, 
        @NotBlank @Email String email, 
        @NotBlank String password,
        User.Role role
    ) {}
    
    public record UserResponse(Long id, String name, String email, User.Role role) {
        public static UserResponse from(User user) {
            return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
        }
    }

    // Vehicle
    public record VehicleRequest(
        @NotBlank String brand,
        @NotBlank String model,
        @NotNull @Min(1900) Integer year,
        @NotNull @Positive BigDecimal price
    ) {
        public Vehicle toDomain() {
            return Vehicle.builder()
                    .brand(brand)
                    .model(model)
                    .year(year)
                    .price(price)
                    .build();
        }
    }

    public record VehicleResponse(
        Long id, String brand, String model, Integer year, BigDecimal price, Vehicle.Status status
    ) {
        public static VehicleResponse from(Vehicle v) {
            return new VehicleResponse(v.getId(), v.getBrand(), v.getModel(), v.getYear(), v.getPrice(), v.getStatus());
        }
    }

    // Sale
    public record SaleRequest(@NotNull Long vehicleId) {}
    
    public record SaleResponse(
        Long id, Long buyerId, String buyerName, Long vehicleId, String vehicleModel, BigDecimal value, LocalDateTime date, Sale.Status status
    ) {
        public static SaleResponse from(Sale s) {
            return new SaleResponse(
                s.getId(), 
                s.getBuyer().getId(), 
                s.getBuyer().getName(), 
                s.getVehicle().getId(), 
                s.getVehicle().getModel(), 
                s.getValue(), 
                s.getDate(), 
                s.getStatus()
            );
        }
    }
}
