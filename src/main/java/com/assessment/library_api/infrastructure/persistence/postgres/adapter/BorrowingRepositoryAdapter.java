package com.assessment.library_api.infrastructure.persistence.postgres.adapter;

import java.util.Optional;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import com.assessment.library_api.domain.exception.ResourceConflictException;
import com.assessment.library_api.domain.model.Borrowing;
import com.assessment.library_api.domain.port.out.BorrowingRepositoryPort;
import com.assessment.library_api.infrastructure.persistence.postgres.entity.BorrowingEntity;
import com.assessment.library_api.infrastructure.persistence.postgres.mapper.BorrowingMapper;
import com.assessment.library_api.infrastructure.persistence.postgres.repository.BorrowingJpaRepository;

@Component
public class BorrowingRepositoryAdapter implements BorrowingRepositoryPort {

    private final BorrowingJpaRepository repository;
    private final BorrowingMapper mapper;

    public BorrowingRepositoryAdapter(
            BorrowingJpaRepository repository,
            BorrowingMapper mapper
    ) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Borrowing save(Borrowing borrowing) {

        try {
            BorrowingEntity entity =
                    mapper.toEntity(borrowing);

            return mapper.toDomain(
                    repository.save(entity)
            );
        } catch (DataIntegrityViolationException exception) {

            // to catch the unique index on db, who rejected for duplicate borrowing
            throw ResourceConflictException.book(
                    borrowing.getBookId()
            );
        }
    }

    @Override
    public Optional<Borrowing> findById(UUID id) {
        return repository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Borrowing> findActiveByBookId(UUID bookId) {
        return repository
                .findByBookIdAndReturnedAtIsNull(bookId)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Borrowing> findActiveByBorrowerIdAndBookId(UUID borrowerId, UUID bookId) {
        return repository
                .findByBorrowerIdAndBookId(borrowerId, bookId)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Borrowing> findByIdAndBorrowerId(UUID borrowingId, UUID borrowerId) {
        return repository
                .findByIdAndBorrowerId(borrowingId, borrowerId)
                .map(mapper::toDomain);
    }
}