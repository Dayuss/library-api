package com.assessment.library_api.domain.port.in;

import java.util.UUID;

import com.assessment.library_api.domain.model.Borrowing;

public interface BorrowingUseCase {

    Borrowing borrow(UUID borrowerId,UUID bookId);

    Borrowing returnBook(UUID borrowerId,UUID borrowingId);
        
}