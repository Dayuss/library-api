package com.assessment.library_api.infrastructure.persistence.postgres.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.assessment.library_api.infrastructure.persistence.postgres.entity.BorrowingEntity;

public interface BorrowingJpaRepository
        extends JpaRepository<BorrowingEntity, UUID> {

    Optional<BorrowingEntity> findByBookIdAndReturnedAtIsNull(UUID bookId);

    Optional<BorrowingEntity> findByBorrowerIdAndBookId(UUID id, UUID bookId);

    Optional<BorrowingEntity> findByIdAndBorrowerId(UUID id, UUID borrowerId);

}