package com.assessment.library_api.domain.exception;

import java.util.UUID;

public class ResourceNotFoundException extends RuntimeException {

    private ResourceNotFoundException(String message) {
        super(message);
    }

    public static ResourceNotFoundException borrower(UUID borrowerId) {
        return new ResourceNotFoundException("Borrower not found: " + borrowerId);
    }

    public static ResourceNotFoundException book(UUID bookId) {
        return new ResourceNotFoundException("Book not found: " + bookId);
    }

    public static ResourceNotFoundException borrowing(UUID borrowingId) {
        return new ResourceNotFoundException("Borrowing not found: " + borrowingId);
    }
}