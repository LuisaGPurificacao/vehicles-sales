package com.vehiclesales.infrastructure.persistence.repository;

import com.vehiclesales.domain.model.User;
import com.vehiclesales.domain.repository.UserRepository;
import com.vehiclesales.infrastructure.persistence.entity.UserEntity;
import com.vehiclesales.infrastructure.persistence.mapper.JpaMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserRepositoryImpl implements UserRepository {

    private final JpaUserRepository jpaUserRepository;
    private final JpaMapper mapper;

    public UserRepositoryImpl(JpaUserRepository jpaUserRepository, JpaMapper mapper) {
        this.jpaUserRepository = jpaUserRepository;
        this.mapper = mapper;
    }

    @Override
    public User save(User user) {
        UserEntity entity = mapper.toEntity(user);
        UserEntity saved = jpaUserRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return jpaUserRepository.findByEmail(email).map(mapper::toDomain);
    }

    @Override
    public Optional<User> findById(Long id) {
        return jpaUserRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpaUserRepository.existsByEmail(email);
    }
}
