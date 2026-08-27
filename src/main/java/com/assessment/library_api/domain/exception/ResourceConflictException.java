package com.assessment.library_api.domain.exception;

import java.util.UUID;

public class ResourceConflictException extends RuntimeException {

    private ResourceConflictException(String message) {
        super(message);
    }

    public static ResourceConflictException book(UUID bookId) {
        return new ResourceConflictException("Book is already borrowed: " + bookId);
    }

    public static ResourceConflictException email(String email) {
        return new ResourceConflictException("Email is already registered: " + email);
    }

    public static ResourceConflictException bookAlreadyReturned() {
        return new ResourceConflictException("Book is already returned.");
    }
}