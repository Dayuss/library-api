package com.assessment.library_api.infrastructure.persistence.postgres.mapper;

import com.assessment.library_api.domain.model.Book;
import com.assessment.library_api.infrastructure.persistence.postgres.entity.BookEntity;
import org.springframework.stereotype.Component;

@Component
public class BookMapper {

    public BookEntity toEntity(Book book) {
        return new BookEntity(
                book.getId(),
                book.getIsbn(),
                book.getTitle(),
                book.getAuthor()
        );
    }

    public Book toDomain(BookEntity entity) {
        return new Book(
                entity.getId(),
                entity.getIsbn(),
                entity.getTitle(),
                entity.getAuthor()
        );
    }
}