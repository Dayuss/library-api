package com.assessment.library_api.domain.port.out;

import java.util.Optional;
import java.util.UUID;

import com.assessment.library_api.domain.model.Borrower;

public interface BorrowerRepositoryPort {

    Borrower save(Borrower borrower);

    Optional<Borrower> findById(UUID id);

    boolean existsByEmail(String email);
}