package com.assessment.library_api.interfaces.rest.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.assessment.library_api.domain.model.Book;
import com.assessment.library_api.domain.port.in.BookUseCase;
import com.assessment.library_api.interfaces.rest.dto.request.RegisterBookRequest;
import com.assessment.library_api.interfaces.rest.dto.response.BookResponse;
import com.assessment.library_api.interfaces.rest.mapper.BookDtoMapper;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookUseCase bookUseCase;

    public BookController(BookUseCase bookUseCase) {
        this.bookUseCase = bookUseCase;
    }

    @PostMapping
    public ResponseEntity<BookResponse> register(
            @Valid @RequestBody RegisterBookRequest request
    ) {
        Book book = bookUseCase.register(request.isbn(), request.title(), request.author());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(BookDtoMapper.toResponse(book));
    }

    @GetMapping
    public ResponseEntity<List<BookResponse>> getAll() {
        List<Book> books = bookUseCase.getAll();

        return ResponseEntity.ok(BookDtoMapper.toResponseList(books));
    }
}
