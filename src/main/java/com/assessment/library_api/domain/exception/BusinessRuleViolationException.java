package com.assessment.library_api.domain.exception;

public class BusinessRuleViolationException extends RuntimeException {

    private BusinessRuleViolationException(String message) {
        super(message);
    }

    public static BusinessRuleViolationException existingIsbn(String isbn) {
        return new BusinessRuleViolationException(
                "ISBN already exists with different title or author: " + isbn
        );
    }
}