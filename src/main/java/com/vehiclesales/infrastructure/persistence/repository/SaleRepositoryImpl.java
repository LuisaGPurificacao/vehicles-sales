package com.vehiclesales.infrastructure.persistence.repository;

import com.vehiclesales.domain.model.Sale;
import com.vehiclesales.domain.repository.SaleRepository;
import com.vehiclesales.infrastructure.persistence.entity.SaleEntity;
import com.vehiclesales.infrastructure.persistence.mapper.JpaMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class SaleRepositoryImpl implements SaleRepository {

    private final JpaSaleRepository jpaSaleRepository;
    private final JpaMapper mapper;

    public SaleRepositoryImpl(JpaSaleRepository jpaSaleRepository, JpaMapper mapper) {
        this.jpaSaleRepository = jpaSaleRepository;
        this.mapper = mapper;
    }

    @Override
    public Sale save(Sale sale) {
        SaleEntity entity = mapper.toEntity(sale);
        SaleEntity saved = jpaSaleRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public List<Sale> findAll() {
        return jpaSaleRepository.findAll().stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Sale> findById(Long id) {
        return jpaSaleRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Sale> findByBuyerId(Long buyerId) {
        return jpaSaleRepository.findByBuyerId(buyerId).stream()
                .map(mapper::toDomain)
                .toList();
    }
}
