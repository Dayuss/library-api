package com.assessment.library_api.interfaces.rest.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.assessment.library_api.domain.model.Borrower;
import com.assessment.library_api.domain.port.in.BorrowerUseCase;
import com.assessment.library_api.interfaces.rest.dto.request.RegisterBorrowerRequest;
import com.assessment.library_api.interfaces.rest.dto.response.BorrowerResponse;
import com.assessment.library_api.interfaces.rest.mapper.BorrowerDtoMapper;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/borrowers")
public class BorrowerController {

    private final BorrowerUseCase borrowerUseCase;

    public BorrowerController(BorrowerUseCase borrowerUseCase) {
        this.borrowerUseCase = borrowerUseCase;
    }

    @PostMapping
    public ResponseEntity<BorrowerResponse> register(
            @Valid @RequestBody RegisterBorrowerRequest request
    ) {
        Borrower borrower = borrowerUseCase.register(request.name(), request.email());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(BorrowerDtoMapper.toResponse(borrower));
    }
}
