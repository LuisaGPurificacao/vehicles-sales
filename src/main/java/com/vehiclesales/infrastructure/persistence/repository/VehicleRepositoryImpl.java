package com.vehiclesales.infrastructure.persistence.repository;

import com.vehiclesales.domain.model.Vehicle;
import com.vehiclesales.domain.repository.VehicleRepository;
import com.vehiclesales.infrastructure.persistence.entity.VehicleEntity;
import com.vehiclesales.infrastructure.persistence.mapper.JpaMapper;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class VehicleRepositoryImpl implements VehicleRepository {

    private final JpaVehicleRepository jpaVehicleRepository;
    private final JpaMapper mapper;

    public VehicleRepositoryImpl(JpaVehicleRepository jpaVehicleRepository, JpaMapper mapper) {
        this.jpaVehicleRepository = jpaVehicleRepository;
        this.mapper = mapper;
    }

    @Override
    public Vehicle save(Vehicle vehicle) {
        VehicleEntity entity = mapper.toEntity(vehicle);
        VehicleEntity saved = jpaVehicleRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Vehicle> findById(Long id) {
        return jpaVehicleRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Vehicle> findAll() {
        return jpaVehicleRepository.findAll().stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Vehicle> search(String brand, Integer year, BigDecimal minPrice, BigDecimal maxPrice) {
        Specification<VehicleEntity> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (brand != null && !brand.isEmpty()) {
                predicates.add(cb.equal(cb.lower(root.get("brand")), brand.toLowerCase()));
            }
            if (year != null) {
                predicates.add(cb.equal(root.get("year"), year));
            }
            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return jpaVehicleRepository.findAll(spec).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public void deleteById(Long id) {
        jpaVehicleRepository.deleteById(id);
    }
}
