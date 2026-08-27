package com.assessment.library_api.interfaces.rest.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record BorrowBookRequest(

        @NotNull(message = "Book ID is required")
        UUID bookId
) {
}
