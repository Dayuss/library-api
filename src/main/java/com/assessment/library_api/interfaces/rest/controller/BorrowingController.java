package com.assessment.library_api.interfaces.rest.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.assessment.library_api.domain.model.Borrowing;
import com.assessment.library_api.domain.port.in.BorrowingUseCase;
import com.assessment.library_api.interfaces.rest.dto.request.BorrowBookRequest;
import com.assessment.library_api.interfaces.rest.dto.response.BorrowingResponse;
import com.assessment.library_api.interfaces.rest.mapper.BorrowingDtoMapper;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/borrowers/{borrowerId}/borrowings")
public class BorrowingController {

    private final BorrowingUseCase borrowingUseCase;

    public BorrowingController(BorrowingUseCase borrowingUseCase) {
        this.borrowingUseCase = borrowingUseCase;
    }

    @PostMapping
    public ResponseEntity<BorrowingResponse> borrow(
            @PathVariable UUID borrowerId,
            @Valid @RequestBody BorrowBookRequest request
    ) {
        Borrowing borrowing = borrowingUseCase.borrow(borrowerId, request.bookId());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(BorrowingDtoMapper.toResponse(borrowing));
    }

    @PostMapping("/{borrowingId}/return")
    public ResponseEntity<BorrowingResponse> returnBook(
            @PathVariable UUID borrowerId,
            @PathVariable UUID borrowingId
    ) {
        Borrowing borrowing = borrowingUseCase.returnBook(borrowerId, borrowingId);

        return ResponseEntity.ok(BorrowingDtoMapper.toResponse(borrowing));
    }
}
