package com.assessment.library_api.interfaces.rest.mapper;

import com.assessment.library_api.domain.model.Borrowing;
import com.assessment.library_api.interfaces.rest.dto.response.BorrowingResponse;

public class BorrowingDtoMapper {

    private BorrowingDtoMapper() {
    }

    public static BorrowingResponse toResponse(Borrowing borrowing) {
        return new BorrowingResponse(
                borrowing.getId(),
                borrowing.getBorrowerId(),
                borrowing.getBookId(),
                borrowing.getBorrowedAt(),
                borrowing.getReturnedAt(),
                borrowing.isActive()
        );
    }
}
