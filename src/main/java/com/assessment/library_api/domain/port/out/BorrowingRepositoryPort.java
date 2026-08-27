package com.assessment.library_api.domain.port.out;

import java.util.Optional;
import java.util.UUID;

import com.assessment.library_api.domain.model.Borrowing;

public interface BorrowingRepositoryPort {

    Borrowing save(Borrowing borrowing);

    Optional<Borrowing> findById(UUID id);

    Optional<Borrowing> findActiveByBookId(UUID bookId);

    Optional<Borrowing> findActiveByBorrowerIdAndBookId(UUID borrowerId,UUID bookId);

    Optional<Borrowing> findByIdAndBorrowerId(UUID borrowingId,UUID borrowerId);

    
}