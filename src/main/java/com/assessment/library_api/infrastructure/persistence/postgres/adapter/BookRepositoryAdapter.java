package com.assessment.library_api.infrastructure.persistence.postgres.adapter;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.assessment.library_api.domain.model.Book;
import com.assessment.library_api.domain.port.out.BookRepositoryPort;
import com.assessment.library_api.infrastructure.persistence.postgres.entity.BookEntity;
import com.assessment.library_api.infrastructure.persistence.postgres.mapper.BookMapper;
import com.assessment.library_api.infrastructure.persistence.postgres.repository.BookJpaRepository;

@Component
public class BookRepositoryAdapter
        implements BookRepositoryPort {

    private final BookJpaRepository repository;
    private final BookMapper mapper;

    public BookRepositoryAdapter(
            BookJpaRepository repository,
            BookMapper mapper
    ) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Book save(Book book) {
        BookEntity entity = mapper.toEntity(book);

        return mapper.toDomain(
                repository.save(entity)
        );
    }

    @Override
    public Optional<Book> findById(UUID id) {
        return repository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        return repository.findByIsbn(isbn)
                .map(mapper::toDomain);
    }

    @Override
    public List<Book> findAll() {
        return repository.findAll()
                .stream()
                .map(mapper::toDomain)
                .toList();
    }
}