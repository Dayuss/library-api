package com.assessment.library_api.domain.model;

import java.time.Instant;
import java.util.UUID;

import com.assessment.library_api.domain.exception.ResourceConflictException;

public class Borrowing {

    private final UUID id;
    private final UUID borrowerId;
    private final UUID bookId;
    private final Instant borrowedAt;
    private Instant returnedAt;

    public Borrowing(
            UUID id,
            UUID borrowerId,
            UUID bookId,
            Instant borrowedAt,
            Instant returnedAt
    ) {
        this.id = id;
        this.borrowerId = borrowerId;
        this.bookId = bookId;
        this.borrowedAt = borrowedAt;
        this.returnedAt = returnedAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getBorrowerId() {
        return borrowerId;
    }

    public UUID getBookId() {
        return bookId;
    }

    public Instant getBorrowedAt() {
        return borrowedAt;
    }

    public Instant getReturnedAt() {
        return returnedAt;
    }

    // check is the book borrowed not yet returned
    public boolean isActive() {
        return returnedAt == null;
    }

    public void returnBook(Instant returnedAt) {

        // validate is the book has been returned
        if (!isActive()) {
            throw ResourceConflictException.bookAlreadyReturned();
        }

        this.returnedAt = returnedAt;
    }
 

}