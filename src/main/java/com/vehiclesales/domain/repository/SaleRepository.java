package com.vehiclesales.domain.repository;

import com.vehiclesales.domain.model.Sale;
import java.util.List;
import java.util.Optional;

public interface SaleRepository {
    Sale save(Sale sale);
    List<Sale> findAll();
    Optional<Sale> findById(Long id);
    List<Sale> findByBuyerId(Long buyerId);
}
