package com.assessment.library_api.application.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.assessment.library_api.domain.exception.ResourceConflictException;
import com.assessment.library_api.domain.exception.ResourceNotFoundException;
import com.assessment.library_api.domain.model.Borrowing;
import com.assessment.library_api.domain.port.in.BorrowingUseCase;
import com.assessment.library_api.domain.port.out.BookRepositoryPort;
import com.assessment.library_api.domain.port.out.BorrowerRepositoryPort;
import com.assessment.library_api.domain.port.out.BorrowingRepositoryPort;

@Service
public class BorrowingService implements BorrowingUseCase {
    BorrowingRepositoryPort borrowingRepository;
    BorrowerRepositoryPort borrowerRepository;
    BookRepositoryPort bookRepository;

    public BorrowingService(
            BorrowingRepositoryPort borrowingRepository,
            BorrowerRepositoryPort borrowerRepository,
            BookRepositoryPort bookRepository) {
        this.borrowingRepository = borrowingRepository;
        this.borrowerRepository = borrowerRepository;
        this.bookRepository = bookRepository;
    }

    @Override
    public Borrowing borrow(UUID borrowerId, UUID bookId) {

        // check exist borrower
        borrowerRepository.findById(borrowerId)
                .orElseThrow(() -> ResourceNotFoundException.book(bookId));

        // check exist book
        bookRepository.findById(bookId)
                .orElseThrow(() -> ResourceNotFoundException.book(bookId));

        // check borrowed book
        if (borrowingRepository.findActiveByBookId(bookId).isPresent()) {
            throw ResourceConflictException.book(bookId);
        }

        Borrowing borrowing = new Borrowing(
                UUID.randomUUID(),
                borrowerId,
                bookId,
                Instant.now(),
                null);

        return borrowingRepository.save(borrowing);
    }

    @Override
    public Borrowing returnBook(UUID borrowerId, UUID borrowingId) {

        // validate borrowing & borrower ID found on DB
        Borrowing borrowing = borrowingRepository
                .findByIdAndBorrowerId(borrowingId, borrowerId)
                .orElseThrow(() -> ResourceNotFoundException.borrowing(borrowingId));

        // set returnedAt
        borrowing.returnBook(Instant.now());

        return borrowingRepository.save(borrowing);
    }

}
