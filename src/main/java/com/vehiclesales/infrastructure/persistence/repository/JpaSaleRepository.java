package com.vehiclesales.infrastructure.persistence.repository;

import com.vehiclesales.infrastructure.persistence.entity.SaleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JpaSaleRepository extends JpaRepository<SaleEntity, Long> {
    List<SaleEntity> findByBuyerId(Long buyerId);
}
