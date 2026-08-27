package com.assessment.library_api.domain.port.out;

import com.assessment.library_api.domain.model.Book;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BookRepositoryPort {

    Book save(Book book);

    Optional<Book> findById(UUID id);

    Optional<Book> findByIsbn(String isbn);

    List<Book> findAll();
}