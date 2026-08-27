package com.assessment.library_api.infrastructure.persistence.postgres.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.assessment.library_api.infrastructure.persistence.postgres.entity.BookEntity;

public interface BookJpaRepository
        extends JpaRepository<BookEntity, UUID> {

    Optional<BookEntity> findByIsbn(String isbn);
}