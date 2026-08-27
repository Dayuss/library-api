package com.assessment.library_api.infrastructure.persistence.postgres.adapter;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.assessment.library_api.domain.model.Borrower;
import com.assessment.library_api.domain.port.out.BorrowerRepositoryPort;
import com.assessment.library_api.infrastructure.persistence.postgres.entity.BorrowerEntity;
import com.assessment.library_api.infrastructure.persistence.postgres.mapper.BorrowerMapper;
import com.assessment.library_api.infrastructure.persistence.postgres.repository.BorrowerJpaRepository;

@Component
public class BorrowerRepositoryAdapter
        implements BorrowerRepositoryPort {

    private final BorrowerJpaRepository repository;
    private final BorrowerMapper mapper;

    public BorrowerRepositoryAdapter(
            BorrowerJpaRepository repository,
            BorrowerMapper mapper
    ) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Borrower save(Borrower borrower) {
        BorrowerEntity entity = mapper.toEntity(borrower);

        return mapper.toDomain(
                repository.save(entity)
        );
    }

    @Override
    public Optional<Borrower> findById(UUID id) {
        return repository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public boolean existsByEmail(String email) {
        return repository.existsByEmail(email);
    }
}