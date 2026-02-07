package com.vehiclesales.infrastructure.persistence.mapper;

import com.vehiclesales.domain.model.Sale;
import com.vehiclesales.domain.model.User;
import com.vehiclesales.domain.model.Vehicle;
import com.vehiclesales.infrastructure.persistence.entity.SaleEntity;
import com.vehiclesales.infrastructure.persistence.entity.UserEntity;
import com.vehiclesales.infrastructure.persistence.entity.VehicleEntity;
import org.springframework.stereotype.Component;

@Component
public class JpaMapper {

    public User toDomain(UserEntity entity) {
        if (entity == null) return null;
        return User.builder()
                .id(entity.getId())
                .name(entity.getName())
                .email(entity.getEmail())
                .password(entity.getPassword())
                .role(entity.getRole())
                .build();
    }

    public UserEntity toEntity(User domain) {
        if (domain == null) return null;
        return UserEntity.builder()
                .id(domain.getId())
                .name(domain.getName())
                .email(domain.getEmail())
                .password(domain.getPassword())
                .role(domain.getRole())
                .build();
    }

    public Vehicle toDomain(VehicleEntity entity) {
        if (entity == null) return null;
        return Vehicle.builder()
                .id(entity.getId())
                .brand(entity.getBrand())
                .model(entity.getModel())
                .year(entity.getYear())
                .price(entity.getPrice())
                .status(entity.getStatus())
                .build();
    }

    public VehicleEntity toEntity(Vehicle domain) {
        if (domain == null) return null;
        return VehicleEntity.builder()
                .id(domain.getId())
                .brand(domain.getBrand())
                .model(domain.getModel())
                .year(domain.getYear())
                .price(domain.getPrice())
                .status(domain.getStatus())
                .build();
    }

    public Sale toDomain(SaleEntity entity) {
        if (entity == null) return null;
        return Sale.builder()
                .id(entity.getId())
                .buyer(toDomain(entity.getBuyer()))
                .vehicle(toDomain(entity.getVehicle()))
                .value(entity.getValue())
                .date(entity.getDate())
                .status(entity.getStatus())
                .build();
    }

    public SaleEntity toEntity(Sale domain) {
        if (domain == null) return null;
        return SaleEntity.builder()
                .id(domain.getId())
                .buyer(toEntity(domain.getBuyer()))
                .vehicle(toEntity(domain.getVehicle()))
                .value(domain.getValue())
                .date(domain.getDate())
                .status(domain.getStatus())
                .build();
    }
}
