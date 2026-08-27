package com.assessment.library_api.infrastructure.persistence.postgres.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.assessment.library_api.infrastructure.persistence.postgres.entity.BorrowerEntity;

public interface BorrowerJpaRepository
        extends JpaRepository<BorrowerEntity, UUID> {

    boolean existsByEmail(String email);
}