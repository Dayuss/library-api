package com.assessment.library_api.interfaces.rest.dto.response;

import java.util.UUID;

public record BookResponse(
        UUID id,
        String isbn,
        String title,
        String author
) {
}
