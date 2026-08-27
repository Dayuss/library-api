package com.assessment.library_api.interfaces.rest.mapper;

import com.assessment.library_api.domain.model.Borrower;
import com.assessment.library_api.interfaces.rest.dto.response.BorrowerResponse;

public class BorrowerDtoMapper {

    private BorrowerDtoMapper() {
    }

    public static BorrowerResponse toResponse(Borrower borrower) {
        return new BorrowerResponse(
                borrower.getId(),
                borrower.getName(),
                borrower.getEmail()
        );
    }
}
