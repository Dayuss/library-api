package com.assessment.library_api.interfaces.rest.dto.response;

import java.util.UUID;

public record BorrowerResponse(
        UUID id,
        String name,
        String email
) {
}
