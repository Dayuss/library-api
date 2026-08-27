package com.assessment.library_api.interfaces.rest.dto.response;

import java.time.Instant;
import java.util.UUID;

public record BorrowingResponse(
        UUID id,
        UUID borrowerId,
        UUID bookId,
        Instant borrowedAt,
        Instant returnedAt,
        boolean active
) {
}
